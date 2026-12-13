package com.github.computer114514.seed;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import com.baomidou.mybatisplus.core.handlers.MybatisEnumTypeHandler;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.github.computer114514.base.service.entity.TruckEntity;
import com.github.computer114514.base.service.mapper.TruckMapper;
import com.github.computer114514.courier.service.entity.CourierEntity;
import com.github.computer114514.courier.service.mapper.CourierMapper;
import com.github.computer114514.courier.service.mapper.CourierTaskMapper;
import com.github.computer114514.driver.service.entity.DriverEntity;
import com.github.computer114514.driver.service.mapper.DriverMapper;
import com.github.computer114514.driver.service.mapper.TransportTaskMapper;
import com.github.computer114514.oms.service.mapper.OrderMapper;
import com.github.computer114514.transport.service.mapper.TaskWaybillMapper;
import com.github.computer114514.transport.service.mapper.WayBillMapper;
import com.github.computer114514.user.service.entity.UserEntity;
import com.github.computer114514.user.service.mapper.UserMapper;
import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.bson.Document;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.yaml.snakeyaml.Yaml;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 种子数据基础设施：手动构建 MySQL(MyBatis-Plus) / Neo4j / MongoDB 连接，并盘点现有基础数据。
 * 不启动 Spring Cloud 全家桶，全部直连存储。
 */
public class SeedInfra implements AutoCloseable {

    public static final String MYSQL_URL =
            "jdbc:mysql://localhost:3306/my-express-user?useUnicode=true&serverTimezone=Asia/Shanghai&useSSL=false&characterEncoding=utf8";
    public static final String MYSQL_USER = "root";
    public static final String MYSQL_PWD = "root";
    public static final String NEO4J_URI = "bolt://localhost:7687";
    public static final String NEO4J_USER = "neo4j";
    public static final String NEO4J_PWD = "xiaohuile886";
    public static final String NACOS_BASE = "http://127.0.0.1:8848";
    public static final String ROUTE_COLLECTION = "my_express_route";

    private HikariDataSource dataSource;
    private SqlSessionFactory sqlSessionFactory;
    private Driver neo4jDriver;
    private MongoClient mongoClient;
    private MongoDatabase mongoDb;

    // ---------- 盘点结果 ----------
    public final List<UserEntity> users = new ArrayList<>();
    public final List<CourierEntity> couriers = new ArrayList<>();
    public final List<DriverEntity> drivers = new ArrayList<>();
    public final List<TruckEntity> trucks = new ArrayList<>();
    /** 机构节点：bid -> 节点 */
    public final Map<Long, OrganNode> organs = new HashMap<>();
    /** 运输线路：无向机构对 */
    public final Set<String> linePairs = new LinkedHashSet<>();
    public final Map<Long, List<Long>> adjacency = new HashMap<>();

    public static class OrganNode {
        public long bid;
        public String name;
        public String label;
        public double latitude;
        public double longitude;

        @Override
        public String toString() {
            return label + "(" + bid + ") " + name;
        }
    }

    public void init() throws Exception {
        initMySql();
        initNeo4j();
        initMongo();
        inventory();
    }

    private void initMySql() throws Exception {
        HikariConfig hc = new HikariConfig();
        hc.setJdbcUrl(MYSQL_URL);
        hc.setUsername(MYSQL_USER);
        hc.setPassword(MYSQL_PWD);
        hc.setMaximumPoolSize(4);
        dataSource = new HikariDataSource(hc);

        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setUseGeneratedKeys(true);
        // 与线上一致：枚举按 @EnumValue 的 int code 落库
        configuration.setDefaultEnumTypeHandler(MybatisEnumTypeHandler.class);
        configuration.addMapper(OrderMapper.class);
        configuration.addMapper(CourierMapper.class);
        configuration.addMapper(CourierTaskMapper.class);
        configuration.addMapper(WayBillMapper.class);
        configuration.addMapper(TaskWaybillMapper.class);
        configuration.addMapper(TransportTaskMapper.class);
        configuration.addMapper(DriverMapper.class);
        configuration.addMapper(TruckMapper.class);
        configuration.addMapper(UserMapper.class);

        MybatisSqlSessionFactoryBean factoryBean = new MybatisSqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setConfiguration(configuration);
        GlobalConfig globalConfig = GlobalConfigUtils.defaults();
        globalConfig.setBanner(false);
        factoryBean.setGlobalConfig(globalConfig);
        sqlSessionFactory = factoryBean.getObject();
        System.out.println("[infra] MySQL(MyBatis-Plus) 就绪: " + MYSQL_URL);
    }

    private void initNeo4j() {
        neo4jDriver = GraphDatabase.driver(NEO4J_URI, AuthTokens.basic(NEO4J_USER, NEO4J_PWD));
        neo4jDriver.verifyConnectivity();

        try (org.neo4j.driver.Session session = neo4jDriver.session()) {
            Result nodes = session.run(
                    "MATCH (n) WHERE any(l IN labels(n) WHERE l IN ['AGENCY','OTC','TTC']) " +
                    "RETURN labels(n)[0] AS label, n.bid AS bid, n.name AS name, " +
                    "n.latitude AS lat, n.longitude AS lng");
            while (nodes.hasNext()) {
                Record r = nodes.next();
                OrganNode node = new OrganNode();
                node.label = r.get("label").asString();
                node.bid = r.get("bid").asLong();
                node.name = r.get("name").isNull() ? ("机构" + node.bid) : r.get("name").asString();
                node.latitude = r.get("lat").isNull() ? 30.0 : r.get("lat").asDouble();
                node.longitude = r.get("lng").isNull() ? 120.0 : r.get("lng").asDouble();
                organs.put(node.bid, node);
            }
            Result lines = session.run(
                    "MATCH ()-[p]->() WHERE p.startId IS NOT NULL AND p.endId IS NOT NULL " +
                    "RETURN DISTINCT p.startId AS s, p.endId AS e");
            while (lines.hasNext()) {
                Record r = lines.next();
                long s = r.get("s").asLong();
                long e = r.get("e").asLong();
                if (s == e) {
                    continue;
                }
                linePairs.add(Math.min(s, e) + "-" + Math.max(s, e));
                adjacency.computeIfAbsent(s, k -> new ArrayList<>()).add(e);
                adjacency.computeIfAbsent(e, k -> new ArrayList<>()).add(s);
            }
        }
        System.out.println("[infra] Neo4j 就绪: 机构节点 " + organs.size() + " 个, 运输线路 " + linePairs.size() + " 条");
    }

    private void initMongo() {
        String yaml = fetchNacosConfig("mongo-common.yaml");
        String uri = null;
        String dbName = null;
        if (yaml != null) {
            Map<String, Object> flat = new HashMap<>();
            Object loaded = new Yaml().load(yaml);
            if (loaded instanceof Map) {
                flatten((Map<?, ?>) loaded, "", flat);
            }
            if (flat.get("spring.data.mongodb.uri") != null) {
                uri = String.valueOf(flat.get("spring.data.mongodb.uri"));
            } else {
                String host = String.valueOf(flat.getOrDefault("spring.data.mongodb.host", "localhost"));
                String port = String.valueOf(flat.getOrDefault("spring.data.mongodb.port", "27017"));
                dbName = flat.get("spring.data.mongodb.database") == null ? null
                        : String.valueOf(flat.get("spring.data.mongodb.database"));
                uri = "mongodb://" + host + ":" + port;
            }
            System.out.println("[infra] 从 Nacos mongo-common.yaml 取得 Mongo 配置");
        } else {
            uri = "mongodb://localhost:27017";
            System.out.println("[infra][警告] 无法从 Nacos 读取 mongo-common.yaml，回退使用 " + uri + " 免密连接");
        }
        ConnectionString cs = new ConnectionString(uri);
        mongoClient = MongoClients.create(uri);
        if (dbName == null) {
            dbName = cs.getDatabase();
        }
        mongoDb = pickDatabase(dbName);
        System.out.println("[infra] MongoDB 就绪: database=" + mongoDb.getName());
    }

    private MongoDatabase pickDatabase(String preferred) {
        if (preferred != null && !preferred.isEmpty()) {
            return mongoClient.getDatabase(preferred);
        }
        for (String name : mongoClient.listDatabaseNames()) {
            MongoDatabase db = mongoClient.getDatabase(name);
            for (String col : db.listCollectionNames()) {
                if (ROUTE_COLLECTION.equals(col)) {
                    return db;
                }
            }
        }
        System.out.println("[infra][警告] 未找到含 " + ROUTE_COLLECTION + " 的库，使用默认库 my_express");
        return mongoClient.getDatabase("my_express");
    }

    private String fetchNacosConfig(String dataId) {
        String url = NACOS_BASE + "/nacos/v1/cs/configs?dataId=" + dataId + "&group=DEFAULT_GROUP";
        try (HttpResponse resp = HttpRequest.get(url).timeout(3000).execute()) {
            if (resp.isOk() && !resp.body().trim().isEmpty()) {
                return resp.body();
            }
        } catch (Exception ignored) {
        }
        try (HttpResponse login = HttpRequest.post(NACOS_BASE + "/nacos/v1/auth/login")
                .form("username", "nacos").form("password", "nacos").timeout(3000).execute()) {
            if (!login.isOk()) {
                return null;
            }
            String token = JSONUtil.parseObj(login.body()).getStr("accessToken");
            if (token == null) {
                return null;
            }
            try (HttpResponse resp = HttpRequest.get(url + "&accessToken=" + token).timeout(3000).execute()) {
                if (resp.isOk() && !resp.body().trim().isEmpty()) {
                    return resp.body();
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void flatten(Map<?, ?> map, String prefix, Map<String, Object> out) {
        for (Map.Entry<?, ?> e : map.entrySet()) {
            String key = prefix.isEmpty() ? String.valueOf(e.getKey()) : prefix + "." + e.getKey();
            if (e.getValue() instanceof Map) {
                flatten((Map<?, ?>) e.getValue(), key, out);
            } else {
                out.put(key, e.getValue());
            }
        }
    }

    private void inventory() {
        try (SqlSession s = openSession()) {
            users.addAll(s.getMapper(UserMapper.class).selectList(null));
            couriers.addAll(s.getMapper(CourierMapper.class).selectList(null));
            drivers.addAll(s.getMapper(DriverMapper.class).selectList(null));
            trucks.addAll(s.getMapper(TruckMapper.class).selectList(null));
        }
        System.out.println("[盘点] 用户 " + users.size() + " | 快递员 " + couriers.size()
                + " | 司机 " + drivers.size() + " | 车辆 " + trucks.size());
    }

    /** BFS 求机构路径，返回 bid 序列（含起终点）；不连通返回 null */
    public List<Long> findPath(Long from, Long to) {
        if (from.equals(to) || !organs.containsKey(from) || !organs.containsKey(to)) {
            return null;
        }
        Map<Long, Long> prev = new HashMap<>();
        Set<Long> visited = new HashSet<>();
        List<Long> queue = new ArrayList<>();
        queue.add(from);
        visited.add(from);
        for (int i = 0; i < queue.size(); i++) {
            Long cur = queue.get(i);
            if (cur.equals(to)) {
                List<Long> path = new ArrayList<>();
                for (Long p = to; p != null; p = prev.get(p)) {
                    path.add(0, p);
                }
                return path;
            }
            for (Long next : adjacency.getOrDefault(cur, List.of())) {
                if (visited.add(next)) {
                    prev.put(next, cur);
                    queue.add(next);
                }
            }
        }
        return null;
    }

    public SqlSession openSession() {
        return sqlSessionFactory.openSession(true);
    }

    public Connection jdbcConnection() throws Exception {
        return dataSource.getConnection();
    }

    public MongoCollection<Document> routeCollection() {
        return mongoDb.getCollection(ROUTE_COLLECTION);
    }

    @Override
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
        }
        if (neo4jDriver != null) {
            neo4jDriver.close();
        }
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
