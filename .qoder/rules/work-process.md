---
trigger: always_on
alwaysApply: true
---

# My Express 业务流程（基于代码实现梳理）

## 整体流程图

```mermaid
flowchart TD
    A[用户端: 下单寄件] -->|估价 /order/getPrice| B[OMS 订单创建]
    B --> C{路线规划: 起点==终点?}
    C -->|是 同一营业部| D[直接生成派件任务]
    C -->|否 跨机构| E[生成运单 Waybill 货物入 Redis 队列 freight:当前机构:下一机构]
    E --> F[快递员: 取件任务 PICK_UP]
    F --> G[XXL-JOB truck_plan 定时调度]
    G --> H[分配空闲货车 + 最闲司机 创建运输任务]
    H --> I[司机端: 开始运输 → 到站]
    I --> J{MQ 到站流转处理}
    J -->|未达终点| K[运单状态更新为到站节点 货物重新入下一段 Redis 队列]
    K --> G
    J -->|到达终点营业部| L[MQ 创建快递员派件任务 DISPATCH]
    L --> M[快递员端: 派件 → 签收完成]
    M --> N[用户端: 查看物流轨迹 /order/track]
```

## 分阶段说明

### 1. 下单（用户端小程序 → user-web-service → oms/carriage）
- `POST /order/getPrice`：运费估价（调运费服务）
- `POST /order/mallingSave`：创建订单
- 订单查询：列表（待寄出/已寄出/已取消）、详情、取消、物流轨迹（`/order/track`，结果缓存于 `track_cache`）
- 代码位置：`my-express-web-user-service/.../user/controller/OrderWebController.java`

### 2. 运单生成（transport-service）
- `WayBillServiceImpl.generateWaybillByRoute(routeDTO)`：
  - 幂等校验（同一订单不重复创建）
  - 起点==终点（同一营业部）：直接发快递员取件消息，跳过干线运输
  - 否则生成运单（起点机构/终点机构/下一机构），货物封装为 `FreightDTO` 推入 Redis 队列 `freight:{当前机构}:{下一机构}`
- 代码位置：`my-express-transport-service/.../service/impl/WayBillServiceImpl.java`

### 3. 取件（快递员端）
- 接口：`GET /courier/task/getUnPicked/{type}/{taskType}` 拉取待取任务 → `GET /getTaskDetail/{id}` → `POST /courier/task/pickUp` 完成取件，货物进入起点机构
- 代码位置：`my-express-web-courier-service/.../courier/controller/CourierTaskController.java`

### 4. 干线运输调度（dispatch-service，核心）
- XXL-JOB 定时任务 `@XxlJob("truck_plan")`（`TruckPlanJob.truckPlan()`），对每条 `freight:**` 队列：
  1. 向 base 服务获取起点机构一辆空闲货车（`getUnDispatchedTruck`），无空闲车则待人工分配（TODO）
  2. 按货车载重/容积上限从队列循环取货，超限或出错则放回队列（`rightPop`/`rightPush`）
  3. 向 driver 服务取最空闲司机（`getRelaxDriverList`），置为 `PREPARING`，创建运输任务（状态 `CREATED`）
  4. 通过 transport 服务批量保存「任务-运单」关联表（`saveTaskWaybillBatch`）
- 代码位置：`my-express-dispatch-service/.../job/TruckPlanJob.java`

### 5. 运输执行（司机端）
- 接口：`GET /driver/task/getPage` 任务列表 → `GET /detail/{id}` → `POST /driver/task/startTransport` 发车 → `POST /driver/task/arrive` 到站 → `POST /driver/task/comeBackRegistry/{id}` 返程登记
- 代码位置：`my-express-web-driver-service/.../driver/controller/TransportTaskController.java`

### 6. 到站流转（事件驱动，RabbitMQ）
- `ArriveFreightPlanListener` 消费 `DISPATCH_ARRIVE_FREIGHT_PLAN_QUEUE`：
  - 批量更新运单状态（`onArriveList`：`ARRIVED_NODE` / `ARRIVED_END`，依据路线 `organIdList` 定位下一机构）
  - 到达终点营业部 → 发 `COURIER_TASK_EXCHANGE` 消息创建快递员派件任务（`CourierTaskTypeEnum.DISPATCH`）
  - 未达终点 → 货物重新压入下一段队列 `freight:{本机构}:{下一机构}`，等待下一轮 `truck_plan` 装车转运（多段中转循环）
  - 广播 `CACHE_REMOVE_FANOUT` 清除对应订单的 `track_cache` 轨迹缓存
- 代码位置：`my-express-dispatch-service/.../mq/ArriveFreightPlanListener.java`

### 7. 派件签收（快递员端）
- 快递员收到派件任务 → `POST /courier/task/dispatch` 确认送达，流程结束；用户可随时查询物流轨迹。

### 支撑线（管理端）
- 管理端维护基础数据：机构与服务范围（organ/scope）、快递员及负责区域、司机、车辆、运输线路（line）
- 其中运输线路是路线规划与运单生成的数据来源。

## 关键机制速查

| 机制 | 用途 |
| :--- | :--- |
| Redis List（`freight:*`） | 货物缓冲队列，按「机构对」分段排队，支持多段中转 |
| RabbitMQ | 快递员任务创建、到站流转、缓存失效广播，异步解耦 |
| XXL-JOB | `truck_plan` 定时装车调度（车+司机+货匹配） |
| Feign | 服务间调用（base/transport/driver/organ/oms/courier 协作） |
| Redis 缓存 + 广播失效 | 物流轨迹（`track_cache`）查询加速 |
