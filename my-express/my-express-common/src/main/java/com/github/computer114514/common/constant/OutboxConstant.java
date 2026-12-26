package com.github.computer114514.common.constant;

/**
 * Outbox 命名常量。
 * MQ 目标的 exchange / routingKey 沿用 {@link RabbitMqConstant}；
 * Redis / Mongo 目标的动作名（存各自 outbox 表的 action）统一定义在这里。
 */
public class OutboxConstant {
    /**
     * Redis 动作：货物入队 freight:{fromOrganId}:{toOrganId}
     */
    public static final String REDIS_ACTION_FREIGHT_PUSH = "freight.push";

    /**
     * Mongo 动作：保存订单路线到 my_express_route
     */
    public static final String MONGO_ACTION_ROUTE_SAVE = "route.save";

    // ==================== bizId 前缀常量（格式：{动作}:{业务id}，动作需明确表示是哪里的什么操作） ====================

    /**
     * 下单后创建取件派单任务
     */
    public static final String BIZ_ORDER_CREATE_DISPATCH_PICK_UP_TASK = "orderCreateDispatchPickUpTask";

    /**
     * 取件后更新订单状态
     */
    public static final String BIZ_PICK_UP_UPDATE_ORDER_STATUS = "pickUpUpdateOrderStatus";

    /**
     * 取件后触发路线规划 + 生成运单
     */
    public static final String BIZ_PICK_UP_CREATE_ROUTE_AND_WAYBILL = "pickUpCreateRouteAndWaybill";

    /**
     * 发送快递员派单消息
     */
    public static final String BIZ_SEND_DISPATCH_TASK = "sendDispatchTask";

    /**
     * 运输任务到站触发货物流转
     */
    public static final String BIZ_ARRIVE_TRIGGER_FREIGHT_PLAN = "arriveTriggerFreightPlan";

    /**
     * 路线规划结果写入 Mongo
     */
    public static final String BIZ_ROUTE_PLAN_SAVE_ROUTE = "routePlanSaveRoute";

    /**
     * 起终点同站直接派件
     */
    public static final String BIZ_SAME_ORGAN_DISPATCH_COURIER_TASK = "sameOrganDispatchCourierTask";

    /**
     * 建运单后货物推入调度队列
     */
    public static final String BIZ_CREATE_WAYBILL_PUSH_FREIGHT = "createWaybillPushFreight";

    /**
     * 货物到站后（到达终点营业部）给快递员派发派件任务
     */
    public static final String BIZ_ARRIVE_DISPATCH_COURIER_TASK = "arriveDispatchCourierTask";

    /**
     * 货物到站后继续流转，推入下一段调度队列
     */
    public static final String BIZ_ARRIVE_PUSH_FREIGHT = "arrivePushFreight";
}
