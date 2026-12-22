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
}
