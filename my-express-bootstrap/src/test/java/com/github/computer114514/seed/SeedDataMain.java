package com.github.computer114514.seed;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import com.github.computer114514.base.service.entity.TruckEntity;
import com.github.computer114514.base.service.mapper.TruckMapper;
import com.github.computer114514.courier.domain.enums.CourierOnDutyEnum;
import com.github.computer114514.courier.domain.enums.CourierTaskStatusEnum;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import com.github.computer114514.courier.service.entity.CourierEntity;
import com.github.computer114514.courier.service.entity.CourierTaskEntity;
import com.github.computer114514.courier.service.mapper.CourierMapper;
import com.github.computer114514.courier.service.mapper.CourierTaskMapper;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import com.github.computer114514.driver.service.entity.DriverEntity;
import com.github.computer114514.driver.service.entity.TransportTaskEntity;
import com.github.computer114514.driver.service.mapper.DriverMapper;
import com.github.computer114514.driver.service.mapper.TransportTaskMapper;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import com.github.computer114514.oms.service.entity.OrderEntity;
import com.github.computer114514.oms.service.mapper.OrderMapper;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.entity.TaskWaybillEntity;
import com.github.computer114514.transport.service.entity.WaybillEntity;
import com.github.computer114514.transport.service.mapper.TaskWaybillMapper;
import com.github.computer114514.transport.service.mapper.WayBillMapper;
import com.github.computer114514.user.service.entity.UserEntity;
import com.github.computer114514.user.service.mapper.UserMapper;
import org.apache.ibatis.session.SqlSession;
import org.bson.Document;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 种子数据生成入口（普通 main，IDEA 直接运行即可）。
 * 生成 100 条订单的完整链路：订单 → 取件任务 → 运单 → 运输任务(+任务-运单关联) → 派件任务 → Mongo 路线。
 * 状态分布：60 已完成 / 15 运输中 / 10 已取件待装车 / 5 待取件 / 5 已取消 / 5 拒收。
 */
public class SeedDataMain {

    static final Random R = new Random(20240601L);
    static final String[] SURNAMES = {"张", "王", "李", "赵", "陈", "刘", "杨", "黄", "周", "吴"};
    static final String[] GIVEN = {"伟", "芳", "娜", "敏", "静", "磊", "军", "洋", "勇", "艳", "杰", "涛"};
    static final String[] ITEMS = {"衣物", "数码产品", "书籍", "日用品", "零食礼盒", "化妆品", "文具", "运动器材"};
    static final String[] REGIONS = {"西湖区", "滨江区", "余杭区", "萧山区", "拱墅区", "上城区"};
    static final String[] STREETS = {"幸福路", "解放路", "建设大道", "人民路", "科技大道", "环城北路"};
    /** 单个运输任务的载重上限（kg），模拟车辆装载约束 */
    static final int TASK_WEIGHT_CAP = 4500;

    private SeedInfra infra;
    private LocalDateTime now;
    private int driverCursor = 0;
    private int truckGlobalCursor = 0;
    private final Map<Long, Integer> truckCursorByOrgan = new HashMap<>();

    // ---------- 生成清单 ----------
    private final List<String> orderNos = new ArrayList<>();
    private final List<Long> courierTaskIds = new ArrayList<>();
    private final List<Long> waybillIds = new ArrayList<>();
    private final List<Long> transportTaskIds = new ArrayList<>();
    private final List<Long> taskWaybillIds = new ArrayList<>();
    private final List<Long> supplUserIds = new ArrayList<>();
    private final List<Long> supplCourierIds = new ArrayList<>();
    private final List<Long> supplDriverIds = new ArrayList<>();
    private final List<Long> supplTruckIds = new ArrayList<>();
    private final Map<String, Integer> counters = new LinkedHashMap<>();

    public static void main(String[] args) throws Exception {
        try (SeedInfra infra = new SeedInfra()) {
            infra.init();
            new SeedDataMain().run(infra);
        }
    }

    private void run(SeedInfra infra) throws Exception {
        this.infra = infra;
        now = LocalDateTime.now().withNano(0);

        List<Long> agencies = new ArrayList<>();
        infra.organs.values().forEach(o -> {
            if ("AGENCY".equals(o.label)) {
                agencies.add(o.bid);
            }
        });
        List<Long> allOrgans = new ArrayList<>(infra.organs.keySet());
        if (agencies.size() < 2) {
            System.out.println("[警告] Neo4j 中营业部(AGENCY)不足 2 个，改用全部机构节点作为起终点");
            agencies.clear();
            agencies.addAll(allOrgans);
        }
        if (agencies.size() < 2 || infra.linePairs.isEmpty()) {
            System.out.println("[终止] Neo4j 中缺少机构节点或运输线路，无法生成链路数据。请先通过管理端创建机构与线路。");
            return;
        }

        JSONObject manifest = JSONUtil.createObj();
        manifest.set("generatedAt", now.toString());
        supplement(infra);

        List<OrderStatusEnum> plan = new ArrayList<>();
        for (int i = 0; i < 60; i++) plan.add(OrderStatusEnum.COMPLETED);
        for (int i = 0; i < 15; i++) plan.add(OrderStatusEnum.TRANSPORTING);
        for (int i = 0; i < 10; i++) plan.add(OrderStatusEnum.PROCESSING);
        for (int i = 0; i < 5; i++) plan.add(OrderStatusEnum.CREATED);
        for (int i = 0; i < 5; i++) plan.add(OrderStatusEnum.USER_CANCELED);
        for (int i = 0; i < 5; i++) plan.add(OrderStatusEnum.REJECTED);
        Collections.shuffle(plan, R);

        Map<String, TaskAcc> pending = new LinkedHashMap<>();
        for (OrderStatusEnum status : plan) {
            generateOne(infra, status, agencies, pending);
        }
        finalizeTransportTasks(infra, pending);
        writeManifest(manifest);
        verify(infra);
    }

    // ======================================================================
    // 单笔订单链路生成
    // ======================================================================

    private void generateOne(SeedInfra infra, OrderStatusEnum status, List<Long> agencies,
                             Map<String, TaskAcc> pending) {
        // 1. 选择起终点机构与路线（BFS 沿现有运输线路）
        List<Long> path = null;
        for (int attempt = 0; attempt < 80 && path == null; attempt++) {
            long a = agencies.get(R.nextInt(agencies.size()));
            long b = agencies.get(R.nextInt(agencies.size()));
            if (a == b) {
                continue;
            }
            List<Long> p = infra.findPath(a, b);
            if (p != null && p.size() >= 2 && p.size() <= 5) {
                path = p;
            }
        }
        if (path == null) {
            throw new IllegalStateException("任意两个机构之间都找不到可达路线，请检查运输线路数据");
        }
        int legs = path.size() - 1;
        Long startOrgan = path.get(0);
        Long endOrgan = path.get(path.size() - 1);
        SeedInfra.OrganNode sNode = infra.organs.get(startOrgan);
        SeedInfra.OrganNode eNode = infra.organs.get(endOrgan);

        // 2. 随机货物与客户信息
        UserEntity user = infra.users.get(R.nextInt(infra.users.size()));
        int weight = 1 + R.nextInt(40);
        int volume = 1 + R.nextInt(8);
        String senderName = randomName();
        String receiverName = randomName();
        String senderPhone = randomPhone();
        String receiverPhone = randomPhone();
        String senderAddress = sNode.name + STREETS[R.nextInt(STREETS.length)] + (1 + R.nextInt(200)) + "号";
        String receiverAddress = eNode.name + STREETS[R.nextInt(STREETS.length)] + (1 + R.nextInt(200)) + "号";
        String itemInfo = ITEMS[R.nextInt(ITEMS.length)] + "，重约" + weight + "kg";

        // 3. 计算链路时间偏移（分钟，相对下单时间严格递增）
        int pickupOff = 30 + R.nextInt(240);
        int[] loadOff = new int[legs];
        int[] arriveOff = new int[legs];
        int cursor = pickupOff;
        for (int k = 0; k < legs; k++) {
            loadOff[k] = cursor + 20 + R.nextInt(100);
            int travel = 180 + R.nextInt(300);
            arriveOff[k] = loadOff[k] + travel;
            cursor = arriveOff[k] + 60 + R.nextInt(180);
        }
        int dispatchOff = arriveOff[legs - 1] + 60 + R.nextInt(240);

        // 4. 下单基准时间（按状态倒推，保证所有事件时间 <= 当前时间）
        LocalDateTime create;
        int progressLeg = R.nextInt(legs); // 运输中订单当前所处路段
        switch (status) {
            case COMPLETED, REJECTED ->
                    create = now.minusMinutes(dispatchOff + 120 + R.nextInt(27 * 24 * 60));
            case TRANSPORTING ->
                    create = now.minusMinutes(loadOff[progressLeg] + 30 + R.nextInt(2 * 24 * 60));
            case PROCESSING ->
                    create = now.minusMinutes(pickupOff + 30 + R.nextInt(3 * 24 * 60));
            case CREATED ->
                    create = now.minusMinutes(10 + R.nextInt(5 * 60));
            default -> // USER_CANCELED
                    create = now.minusMinutes(70 + R.nextInt(25 * 24 * 60));
        }
        LocalDateTime pickupTime = create.plusMinutes(pickupOff);
        boolean pickedUp = status != OrderStatusEnum.CREATED && status != OrderStatusEnum.USER_CANCELED;

        try (SqlSession s = infra.openSession()) {
            OrderMapper orderMapper = s.getMapper(OrderMapper.class);
            CourierTaskMapper taskMapper = s.getMapper(CourierTaskMapper.class);
            WayBillMapper waybillMapper = s.getMapper(WayBillMapper.class);

            // 5. 订单
            String orderNo = Ids.nextOrderId();
            OrderEntity order = OrderEntity.builder()
                    .id(orderNo)
                    .status(status)
                    .userId(user.getId())
                    .senderName(senderName).senderPhone(senderPhone).senderAddress(senderAddress)
                    .receiverName(receiverName).receiverPhone(receiverPhone).receiverAddress(receiverAddress)
                    .itemInfo(itemInfo)
                    .senderOrganId(startOrgan)
                    .senderProvince("浙江省").senderCity("杭州市").senderRegion(REGIONS[R.nextInt(REGIONS.length)])
                    .senderLongitude(sNode.longitude + (R.nextDouble() - 0.5) * 0.02)
                    .senderLatitude(sNode.latitude + (R.nextDouble() - 0.5) * 0.02)
                    .receiverOrganId(endOrgan)
                    .receiverProvince("浙江省").receiverCity("杭州市").receiverRegion(REGIONS[R.nextInt(REGIONS.length)])
                    .receiverLongitude(eNode.longitude + (R.nextDouble() - 0.5) * 0.02)
                    .receiverLatitude(eNode.latitude + (R.nextDouble() - 0.5) * 0.02)
                    .estimateWeight(weight).estimateVolume(volume)
                    .weight(weight).volume(volume)
                    .build();
            if (status == OrderStatusEnum.USER_CANCELED) {
                order.setCancelTime(create.plusMinutes(10 + R.nextInt(50)));
            }
            order.createTime = create;
            order.updateTime = status == OrderStatusEnum.COMPLETED || status == OrderStatusEnum.REJECTED
                    ? create.plusMinutes(dispatchOff)
                    : (status == OrderStatusEnum.USER_CANCELED ? order.getCancelTime() : pickupTime);
            orderMapper.insert(order);
            orderNos.add(orderNo);
            count("user_order");

            if (status == OrderStatusEnum.USER_CANCELED) {
                // 已取消订单：无下游数据
                return;
            }

            // 6. 取件任务
            CourierTaskEntity pickTask = CourierTaskEntity.builder()
                    .orderId(orderNo)
                    .taskType(CourierTaskTypeEnum.PICK_UP)
                    .courierId(pickCourier(startOrgan))
                    .name(senderName).phone(senderPhone).address(senderAddress)
                    .itemInfo(itemInfo)
                    .estimateWeight(weight).estimateVolume(volume)
                    .status(pickedUp ? CourierTaskStatusEnum.COMPLETED : CourierTaskStatusEnum.CREATED)
                    .build();
            pickTask.createTime = create;
            pickTask.updateTime = pickedUp ? pickupTime : create;
            taskMapper.insert(pickTask);
            courierTaskIds.add(pickTask.getId());
            count("courier_task");

            // 7. 运单
            WaybillStatusEnum wbStatus;
            Long currentOrgan, nextOrgan;
            LocalDateTime wbUpdateTime;
            if (status == OrderStatusEnum.COMPLETED || status == OrderStatusEnum.REJECTED) {
                wbStatus = WaybillStatusEnum.ARRIVED_END;
                currentOrgan = endOrgan;
                nextOrgan = endOrgan;
                wbUpdateTime = create.plusMinutes(arriveOff[legs - 1]);
            } else if (status == OrderStatusEnum.TRANSPORTING) {
                boolean transiting = R.nextBoolean();
                wbStatus = transiting ? WaybillStatusEnum.IN_TRANSIT : WaybillStatusEnum.ARRIVED_NODE;
                currentOrgan = path.get(progressLeg);
                nextOrgan = path.get(progressLeg + 1);
                wbUpdateTime = progressLeg > 0
                        ? create.plusMinutes(arriveOff[progressLeg - 1])
                        : pickupTime;
            } else {
                wbStatus = WaybillStatusEnum.CREATED;
                currentOrgan = startOrgan;
                nextOrgan = path.get(1);
                wbUpdateTime = pickupTime;
            }
            WaybillEntity waybill = WaybillEntity.builder()
                    .orderId(orderNo)
                    .startOrganId(startOrgan).endOrganId(endOrgan)
                    .currentOrganId(currentOrgan).nextOrganId(nextOrgan)
                    .weight(weight).volume(volume)
                    .status(wbStatus)
                    .build();
            waybill.setCreateTime(create.plusMinutes(1));
            waybill.setUpdateTime(wbUpdateTime);
            waybillMapper.insert(waybill);
            waybillIds.add(waybill.getId());
            count("waybill");

            // 8. Mongo 路线（物流轨迹查询依赖）
            insertRoute(infra, orderNo, path);

            // 9. 运输任务累积（同一「机构对+日期」合并装车）
            boolean fullChain = status == OrderStatusEnum.COMPLETED || status == OrderStatusEnum.REJECTED;
            for (int k = 0; k < legs; k++) {
                if (!fullChain && k > progressLeg) {
                    break; // 运输中订单只生成已走过的路段
                }
                boolean legDone = fullChain || k < progressLeg;
                boolean transitingLeg = !fullChain && k == progressLeg
                        && wbStatus == WaybillStatusEnum.IN_TRANSIT;
                addToPending(pending, path.get(k), path.get(k + 1),
                        create.plusMinutes(loadOff[k]), create.plusMinutes(arriveOff[k]),
                        waybill.getId(), weight, volume, legDone, transitingLeg);
            }

            // 10. 派件任务（完成/拒收才有）
            if (fullChain) {
                LocalDateTime arrivedEnd = create.plusMinutes(arriveOff[legs - 1]);
                CourierTaskEntity dispatchTask = CourierTaskEntity.builder()
                        .orderId(orderNo)
                        .taskType(CourierTaskTypeEnum.DISPATCH)
                        .courierId(pickCourier(endOrgan))
                        .name(receiverName).phone(receiverPhone).address(receiverAddress)
                        .itemInfo(itemInfo)
                        .estimateWeight(weight).estimateVolume(volume)
                        .status(CourierTaskStatusEnum.COMPLETED)
                        .build();
                dispatchTask.createTime = arrivedEnd;
                dispatchTask.updateTime = create.plusMinutes(dispatchOff);
                taskMapper.insert(dispatchTask);
                courierTaskIds.add(dispatchTask.getId());
                count("courier_task");
            }
        }
    }

    private void insertRoute(SeedInfra infra, String orderNo, List<Long> path) {
        List<List<Double>> coords = new ArrayList<>();
        for (Long bid : path) {
            SeedInfra.OrganNode node = infra.organs.get(bid);
            coords.add(List.of(node.longitude, node.latitude));
        }
        Document line = new Document("type", "LineString").append("coordinates", coords);
        Document doc = new Document()
                .append("_id", orderNo)
                .append("orderId", orderNo)
                .append("startId", path.get(0))
                .append("endId", path.get(path.size() - 1))
                .append("organIdList", path)
                .append("line", line);
        infra.routeCollection().insertOne(doc);
        count("mongo_route");
    }

    // ======================================================================
    // 运输任务：合并装载 + 落库
    // ======================================================================

    static class TaskAcc {
        long from;
        long to;
        boolean done;
        boolean transiting;
        int travelMin;
        int weightSum;
        int volumeSum;
        final List<Long> waybillIds = new ArrayList<>();
        final List<Integer> weights = new ArrayList<>();
        final List<Integer> volumes = new ArrayList<>();
        final List<LocalDateTime> loads = new ArrayList<>();
    }

    private void addToPending(Map<String, TaskAcc> pending, Long from, Long to,
                              LocalDateTime loadTime, LocalDateTime arriveTime,
                              Long waybillId, int weight, int volume,
                              boolean legDone, boolean transitingLeg) {
        int travelMin = (int) java.time.Duration.between(loadTime, arriveTime).toMinutes();
        String base = from + ">" + to + "|" + loadTime.toLocalDate() + "|" + (legDone ? "D" : "A");
        TaskAcc acc = null;
        for (int seq = 0; ; seq++) {
            String key = seq == 0 ? base : base + "#" + seq;
            TaskAcc cand = pending.get(key);
            if (cand == null) {
                acc = new TaskAcc();
                acc.from = from;
                acc.to = to;
                acc.done = legDone;
                acc.travelMin = travelMin;
                pending.put(key, acc);
                break;
            }
            if (cand.weightSum + weight <= TASK_WEIGHT_CAP) {
                acc = cand;
                break;
            }
        }
        acc.transiting |= transitingLeg;
        acc.weightSum += weight;
        acc.volumeSum += volume;
        acc.waybillIds.add(waybillId);
        acc.weights.add(weight);
        acc.volumes.add(volume);
        acc.loads.add(loadTime);
    }

    private void finalizeTransportTasks(SeedInfra infra, Map<String, TaskAcc> pending) {
        try (SqlSession s = infra.openSession()) {
            TransportTaskMapper taskMapper = s.getMapper(TransportTaskMapper.class);
            TaskWaybillMapper twMapper = s.getMapper(TaskWaybillMapper.class);
            for (TaskAcc acc : pending.values()) {
                TransportTaskEntity task = new TransportTaskEntity();
                task.setTaskNo(Ids.nextTaskNo());
                task.setDriverId(pickDriver());
                task.setTruckId(pickTruck(acc.from));
                task.setStartId(acc.from);
                task.setEndId(acc.to);
                task.setWeight(acc.weightSum);
                task.setVolume(acc.volumeSum);
                LocalDateTime earliestLoad = acc.loads.stream().min(LocalDateTime::compareTo).orElse(now);
                task.setPlanLeavingTime(earliestLoad.plusHours(2));
                task.setCreateTime(earliestLoad);
                if (acc.done) {
                    LocalDateTime leaving = task.getPlanLeavingTime().plusMinutes(20 + R.nextInt(30));
                    LocalDateTime arriving = leaving.plusMinutes(acc.travelMin);
                    LocalDateTime back = arriving.plusMinutes(30 + R.nextInt(120));
                    task.setLeavingTime(leaving);
                    task.setArrivingTime(arriving);
                    task.setBackTime(back);
                    task.setStatus(TransportTaskStatusEnum.COMPLETED);
                    task.setUpdateTime(back);
                } else if (acc.transiting) {
                    LocalDateTime leaving = task.getPlanLeavingTime().plusMinutes(10 + R.nextInt(20));
                    task.setLeavingTime(leaving);
                    task.setStatus(TransportTaskStatusEnum.PROCESSING);
                    task.setUpdateTime(leaving);
                } else {
                    task.setStatus(TransportTaskStatusEnum.CREATED);
                    task.setUpdateTime(task.getPlanLeavingTime());
                }
                task.setIsDeleted(0);
                taskMapper.insert(task);
                transportTaskIds.add(task.getId());
                count("transport_task");

                for (int i = 0; i < acc.waybillIds.size(); i++) {
                    TaskWaybillEntity tw = new TaskWaybillEntity();
                    tw.setTaskId(task.getId());
                    tw.setWaybillId(acc.waybillIds.get(i));
                    tw.setLoadTime(acc.loads.get(i));
                    tw.setCreateTime(acc.loads.get(i));
                    twMapper.insert(tw);
                    taskWaybillIds.add(tw.getId());
                    count("task_waybill");
                }
            }
        }
    }

    // ======================================================================
    // 基础数据补齐（仅在库中为空时）
    // ======================================================================

    private void supplement(SeedInfra infra) {
        try (SqlSession s = infra.openSession()) {
            if (infra.users.isEmpty()) {
                UserMapper m = s.getMapper(UserMapper.class);
                for (int i = 1; i <= 10; i++) {
                    UserEntity u = new UserEntity();
                    u.setAccount("seed_user_" + String.format("%02d", i));
                    u.setUserName(randomName());
                    u.setPhoneNumber(randomPhone());
                    String salt = "seed";
                    u.setSalt(salt);
                    u.setPassword(SecureUtil.md5("123456" + salt));
                    u.createTime = now;
                    u.updateTime = now;
                    m.insert(u);
                    infra.users.add(u);
                    supplUserIds.add(u.getId());
                }
                System.out.println("[补齐] 用户为空，已创建 10 个种子用户");
            }
            if (infra.couriers.isEmpty()) {
                CourierMapper m = s.getMapper(CourierMapper.class);
                List<Long> organIds = new ArrayList<>(infra.organs.keySet());
                for (int i = 1; i <= 4; i++) {
                    CourierEntity c = new CourierEntity();
                    c.setOrganBid(organIds.get((i - 1) % organIds.size()));
                    c.setAccount("seed_courier_" + String.format("%02d", i));
                    c.setCourierOnDutyEnum(CourierOnDutyEnum.ON_DUTY);
                    c.setName(randomName());
                    String salt = "seed";
                    c.setSalt(salt);
                    c.setPassword(SecureUtil.md5("123456" + salt));
                    c.setPhone(randomPhone());
                    c.setStatus(1);
                    c.setDeleteFlag(0);
                    c.createTime = now;
                    c.updateTime = now;
                    m.insert(c);
                    infra.couriers.add(c);
                    supplCourierIds.add(c.getId());
                }
                System.out.println("[补齐] 快递员为空，已创建 4 个种子快递员");
            }
            if (infra.drivers.isEmpty()) {
                DriverMapper m = s.getMapper(DriverMapper.class);
                List<Long> organIds = new ArrayList<>(infra.organs.keySet());
                for (int i = 1; i <= 4; i++) {
                    DriverEntity d = new DriverEntity();
                    d.setName(randomName());
                    d.setOrganId(organIds.get((i - 1) % organIds.size()));
                    d.setStatus(DriverStatusEnum.RELAX);
                    d.setPhone(randomPhone());
                    d.setAccount("seed_driver_" + String.format("%02d", i));
                    String salt = "seed";
                    d.setSalt(salt);
                    d.setPassword(SecureUtil.md5("123456" + salt));
                    d.setIsDeleted(0);
                    d.setCreateTime(now);
                    d.setUpdateTime(now);
                    m.insert(d);
                    infra.drivers.add(d);
                    supplDriverIds.add(d.getId());
                }
                System.out.println("[补齐] 司机为空，已创建 4 个种子司机");
            }
            if (infra.trucks.isEmpty()) {
                TruckMapper m = s.getMapper(TruckMapper.class);
                List<Long> organIds = new ArrayList<>(infra.organs.keySet());
                for (int i = 1; i <= 4; i++) {
                    TruckEntity t = new TruckEntity();
                    t.setNumber("浙ASEED" + String.format("%02d", i));
                    t.setOrganId(organIds.get((i - 1) % organIds.size()));
                    t.setType(TruckTypeEnum.LIGHT);
                    t.setWeight(5);
                    t.setVolume(20);
                    t.setStatus(TruckStatusEnum.RELAX);
                    t.setIsDeleted(0);
                    t.setCreateTime(now);
                    t.setUpdateTime(now);
                    m.insert(t);
                    infra.trucks.add(t);
                    supplTruckIds.add(t.getId());
                }
                System.out.println("[补齐] 车辆为空，已创建 4 个种子车辆");
            }
        }
    }

    // ======================================================================
    // 资源挑选 / 工具
    // ======================================================================

    /** 优先选所属机构匹配的快递员，否则任意轮询 */
    private Long pickCourier(Long organId) {
        List<CourierEntity> matched = new ArrayList<>();
        for (CourierEntity c : infra.couriers) {
            if (organId.equals(c.getOrganBid())) {
                matched.add(c);
            }
        }
        List<CourierEntity> pool = matched.isEmpty() ? infra.couriers : matched;
        return pool.get(R.nextInt(pool.size())).getId();
    }

    /** 司机轮询分配（模拟「最闲司机」的均匀分配效果） */
    private Long pickDriver() {
        DriverEntity d = infra.drivers.get(driverCursor % infra.drivers.size());
        driverCursor++;
        return d.getId();
    }

    /** 优先起点机构的车辆轮询，否则全局车辆轮询 */
    private Long pickTruck(Long fromOrgan) {
        List<TruckEntity> matched = new ArrayList<>();
        for (TruckEntity t : infra.trucks) {
            if (fromOrgan.equals(t.getOrganId())) {
                matched.add(t);
            }
        }
        if (!matched.isEmpty()) {
            int cursor = truckCursorByOrgan.getOrDefault(fromOrgan, 0);
            truckCursorByOrgan.put(fromOrgan, cursor + 1);
            return matched.get(cursor % matched.size()).getId();
        }
        TruckEntity t = infra.trucks.get(truckGlobalCursor % infra.trucks.size());
        truckGlobalCursor++;
        return t.getId();
    }

    private void count(String table) {
        counters.merge(table, 1, Integer::sum);
    }

    private static String randomName() {
        return SURNAMES[R.nextInt(SURNAMES.length)] + GIVEN[R.nextInt(GIVEN.length)];
    }

    private static String randomPhone() {
        return "13" + String.format("%09d", R.nextInt(1_000_000_000));
    }

    private void writeManifest(JSONObject manifest) {
        manifest.set("orderNos", orderNos);
        manifest.set("courierTaskIds", courierTaskIds);
        manifest.set("waybillIds", waybillIds);
        manifest.set("transportTaskIds", transportTaskIds);
        manifest.set("taskWaybillIds", taskWaybillIds);
        manifest.set("supplementUserIds", supplUserIds);
        manifest.set("supplementCourierIds", supplCourierIds);
        manifest.set("supplementDriverIds", supplDriverIds);
        manifest.set("supplementTruckIds", supplTruckIds);
        File dir = new File(System.getProperty("seed.manifestDir", "target"));
        if (!dir.exists() && !dir.mkdirs()) {
            dir = new File(".");
        }
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        File file = new File(dir, "seed-manifest-" + ts + ".json");
        FileUtil.writeUtf8String(manifest.toStringPretty(), file);
        System.out.println("[清单] 已写入 " + file.getAbsolutePath());
    }

    private void verify(SeedInfra infra) {
        System.out.println();
        System.out.println("================ 生成完成 ================");
        counters.forEach((k, v) -> System.out.println("  " + k + " 插入 " + v + " 条"));
        try (SqlSession s = infra.openSession()) {
            List<Map<String, Object>> orders = s.getMapper(OrderMapper.class)
                    .selectMaps(new QueryWrapper<OrderEntity>().in("id", orderNos));
            Map<Object, Long> byStatus = new HashMap<>();
            orders.forEach(o -> byStatus.merge(o.get("status"), 1L, Long::sum));
            System.out.println("[自检] 订单按状态分布: " + byStatus);
            long wb = s.getMapper(WayBillMapper.class).selectCount(new QueryWrapper<WaybillEntity>().in("id", waybillIds));
            long tt = s.getMapper(TransportTaskMapper.class).selectCount(new QueryWrapper<TransportTaskEntity>().in("id", transportTaskIds));
            long tw = s.getMapper(TaskWaybillMapper.class).selectCount(new QueryWrapper<TaskWaybillEntity>().in("id", taskWaybillIds));
            long ct = s.getMapper(CourierTaskMapper.class).selectCount(new QueryWrapper<CourierTaskEntity>().in("id", courierTaskIds));
            System.out.println("[自检] 运单 " + wb + " | 运输任务 " + tt + " | 任务-运单 " + tw + " | 取派件任务 " + ct);
        }
        System.out.println("如需回滚：运行 SeedCleaner（读取最新 manifest 反向删除）");
    }

    /**
     * 业务单号生成：优先 TinyID，服务不可达时回退本地雪花（保持与 GenerateIdUtil 相同的前缀格式）。
     */
    static class Ids {
        static final String TINYID_URL = "http://localhost:9999/tinyid/id/nextIdSimple";
        static boolean warned = false;

        static String nextOrderId() {
            return "MY" + next("user_order", "0f673adf80504e2eaa552f5d791b644c", true);
        }

        static String nextTaskNo() {
            return "DTT" + next("transport_task", "0f673adf80504e2eaa552f5d791b644b", false);
        }

        private static String next(String bizType, String token, boolean useGet) {
            try (HttpResponse resp = useGet
                    ? HttpRequest.get(TINYID_URL).form("bizType", bizType).form("token", token).timeout(3000).execute()
                    : HttpRequest.post(TINYID_URL).form("bizType", bizType).form("token", token).timeout(3000).execute()) {
                if (resp.isOk() && StrUtil.isNotBlank(resp.body())) {
                    return resp.body().trim();
                }
            } catch (Exception ignored) {
            }
            if (!warned) {
                warned = true;
                System.out.println("[警告] TinyID(9999) 不可用，业务单号回退为本地雪花算法生成");
            }
            return String.valueOf(IdWorker.getId());
        }
    }
}
