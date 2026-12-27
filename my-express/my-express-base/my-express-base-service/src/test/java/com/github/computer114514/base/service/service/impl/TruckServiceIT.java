package com.github.computer114514.base.service.service.impl;

import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.base.domain.enums.TruckExceptionEnum;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import com.github.computer114514.base.service.entity.TruckEntity;
import com.github.computer114514.base.service.mapper.TruckMapper;
import com.github.computer114514.base.service.service.TruckService;
import com.github.computer114514.common.exception.MyWebException;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * TruckService 集成测试：
 * 只搭建 TruckService 需要的 Spring 上下文（DataSource + MyBatis-Plus + TruckServiceImpl），
 * MySQL 使用 Testcontainers 临时容器，真实执行 SQL / 逻辑删除 / 条件更新。
 */
@SpringBootTest(classes = TruckServiceIT.TestConfig.class)
@Testcontainers
class TruckServiceIT {

    static {
        // Docker Engine 29 最低要求 API 1.40，docker-java 默认 1.32 会被拒绝；测试环境统一抬到 1.44
        System.setProperty("api.version", "1.44");
    }

    private static final long ORGAN_ID = 100L;

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>(
            DockerImageName.parse("docker.xuanyuan.run/library/mysql:8.4.7")
                    .asCompatibleSubstituteFor("mysql"))
            .withDatabaseName("my_express_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("sql/truck-schema.sql");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () ->
                MYSQL.getJdbcUrl() + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai");
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
    }

    @Configuration
    @ImportAutoConfiguration({
            DataSourceAutoConfiguration.class,
            DataSourceTransactionManagerAutoConfiguration.class,
            JdbcTemplateAutoConfiguration.class,
            MybatisPlusAutoConfiguration.class
    })
    @org.mybatis.spring.annotation.MapperScan("com.github.computer114514.base.service.mapper")
    @Import(TruckServiceImpl.class)
    static class TestConfig {

        /**
         * RabbitTemplate 是 TruckServiceImpl 的 @Resource 字段，测试里不连真实 MQ，用子类记录调用
         */
        @Bean
        RabbitTemplate rabbitTemplate() {
            return new FakeRabbitTemplate();
        }

    }

    static class FakeRabbitTemplate extends RabbitTemplate {
        final List<Object[]> messages = new ArrayList<>();

        @Override
        public void convertAndSend(String exchange, String routingKey, Object message) {
            messages.add(new Object[]{exchange, routingKey, message});
        }

        @Override
        public void afterPropertiesSet() {
            // Spring 会调用 InitializingBean.afterPropertiesSet 校验 ConnectionFactory，测试里不需要真实连接
        }
    }

    @Autowired
    private TruckService truckService;

    @Autowired
    private TruckMapper truckMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @BeforeEach
    void clean() {
        jdbcTemplate.execute("TRUNCATE TABLE truck");
        ((FakeRabbitTemplate) rabbitTemplate).messages.clear();
    }

    private TruckDTO newTruckDTO(String number) {
        TruckDTO dto = new TruckDTO();
        dto.setNumber(number);
        dto.setOrganId(ORGAN_ID);
        dto.setType(TruckTypeEnum.LIGHT);
        dto.setWeight(5000);
        dto.setVolume(20000);
        return dto;
    }

    private TruckEntity insertTruck(String number, long organId, TruckStatusEnum status) {
        TruckEntity entity = new TruckEntity();
        entity.setNumber(number);
        entity.setOrganId(organId);
        entity.setType(TruckTypeEnum.LIGHT);
        entity.setWeight(5000);
        entity.setVolume(20000);
        entity.setStatus(status);
        truckMapper.insert(entity);
        return entity;
    }

    private TruckEntity findByNumber(String number) {
        return truckMapper.selectOne(new LambdaQueryWrapper<TruckEntity>()
                .eq(TruckEntity::getNumber, number));
    }

    @Test
    @DisplayName("创建车辆：真实入库，status=RELAX、nextOrganId=null；重复车牌抛 NUMBER_EXIST")
    void createTruck_shouldPersistAndRejectDuplicateNumber() {
        truckService.createTruck(newTruckDTO("苏FIT001"));

        TruckEntity saved = findByNumber("苏FIT001");
        assertNotNull(saved);
        assertEquals(ORGAN_ID, saved.getOrganId());
        assertEquals(TruckStatusEnum.RELAX, saved.getStatus());
        assertNull(saved.getNextOrganId());

        MyWebException ex = assertThrows(MyWebException.class,
                () -> truckService.createTruck(newTruckDTO("苏FIT001")));
        assertEquals(TruckExceptionEnum.NUMBER_EXIST.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("更新 + 逻辑删除：字段落库；删除后 selectById 为 null 且 is_deleted=1；再删抛 CAR_NOT_FOUND")
    void updateAndDeleteTruck_shouldUpdateAndLogicDelete() {
        truckService.createTruck(newTruckDTO("苏FIT002"));
        TruckEntity saved = findByNumber("苏FIT002");

        TruckDTO update = newTruckDTO("苏FIT002-NEW");
        update.setId(saved.getId());
        update.setWeight(8888);
        truckService.updateTruck(update);

        TruckEntity updated = truckMapper.selectById(saved.getId());
        assertEquals("苏FIT002-NEW", updated.getNumber());
        assertEquals(8888, updated.getWeight());

        truckService.deleteTruck(saved.getId());

        // MyBatis-Plus 逻辑删除：selectById 自动带 is_deleted=0，查不到
        assertNull(truckMapper.selectById(saved.getId()));
        // 直接查库确认是逻辑删除而不是物理删除
        Integer deleted = jdbcTemplate.queryForObject(
                "SELECT is_deleted FROM truck WHERE id = ?", Integer.class, saved.getId());
        assertEquals(1, deleted);

        MyWebException ex = assertThrows(MyWebException.class,
                () -> truckService.deleteTruck(saved.getId()));
        assertEquals(TruckExceptionEnum.CAR_NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("派车：只选中本机构 RELAX 的卡车，选中后状态改为 TRANSPORTING；无车返回 null")
    void getUnDispatchedTruck_shouldPickRelaxTruckOfOrganAndMarkTransporting() {
        TruckEntity relax = insertTruck("苏FIT003", ORGAN_ID, TruckStatusEnum.RELAX);
        TruckEntity otherOrgan = insertTruck("苏FIT004", 200L, TruckStatusEnum.RELAX);
        insertTruck("苏FIT005", ORGAN_ID, TruckStatusEnum.TRANSPORTING);

        TruckDTO picked = truckService.getUnDispatchedTruck(ORGAN_ID);

        assertNotNull(picked);
        assertEquals(relax.getId(), picked.getId());
        assertEquals(TruckStatusEnum.TRANSPORTING, truckMapper.selectById(relax.getId()).getStatus());
        // 其它机构的 RELAX 卡车不受影响
        assertEquals(TruckStatusEnum.RELAX, truckMapper.selectById(otherOrgan.getId()).getStatus());

        // 本机构已没有 RELAX 卡车
        assertNull(truckService.getUnDispatchedTruck(ORGAN_ID));
    }

    @Test
    @DisplayName("并发抢车：10 个线程同时抢 1 辆 RELAX 卡车，只有 1 个成功，最终状态为 TRANSPORTING")
    void getUnDispatchedTruck_concurrentOnlyOneWins() throws Exception {
        TruckEntity truck = insertTruck("苏FIT006", ORGAN_ID, TruckStatusEnum.RELAX);

        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<TruckDTO>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    return truckService.getUnDispatchedTruck(ORGAN_ID);
                }));
            }
            ready.await(5, TimeUnit.SECONDS);
            start.countDown();

            long success = 0;
            for (Future<TruckDTO> future : futures) {
                if (future.get(10, TimeUnit.SECONDS) != null) {
                    success++;
                }
            }
            assertEquals(1, success);
        } finally {
            pool.shutdownNow();
        }

        assertEquals(TruckStatusEnum.TRANSPORTING, truckMapper.selectById(truck.getId()).getStatus());
    }

    @Test
    @DisplayName("setTruckStatus：直接更新指定车辆状态")
    void setTruckStatus_shouldUpdateStatus() {
        TruckEntity truck = insertTruck("苏FIT007", ORGAN_ID, TruckStatusEnum.RELAX);

        truckService.setTruckStatus(truck.getId(), TruckStatusEnum.TRANSPORTING);

        assertEquals(TruckStatusEnum.TRANSPORTING, truckMapper.selectById(truck.getId()).getStatus());
    }
}
