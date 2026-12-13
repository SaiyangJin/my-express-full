package com.github.computer114514.common.constant;

import lombok.Data;

public class RabbitMqConstant {
    //路径规划Exchange
    public static final String  ROUTE_PLAN_EXCHANGE="routePlan.direct";
    //快递员任务Exchange
    public static final String  COURIER_TASK_EXCHANGE="courierTask.direct";
    //到站规划Exchange
    public static final String  DISPATCH_DIRECT="dispatch.direct";


    public static final String  ROUTE_PLAN_CREATE_ROUTE_KEY="routePlan.create";
    public static final String  COURIER_TASK_CREATE_ROUTE_KEY="courierTask.create";
    public static final String  DISPATCH_ARRIVE_FREIGHT_PLAN_ROUTE_KEY="dispatch.ArriveFreightPlan";


    public static final String  ROUTE_PLAN_CREATE_QUEUE="routePlan.create.queue";
    public static final String  COURIER_TASK_CREATE_QUEUE="courierTask.create.queue";
    public static final String  DISPATCH_ARRIVE_FREIGHT_PLAN_QUEUE="dispatch.ArriveFreightPlan.queue";

    public static final String CACHE_REMOVE_FANOUT="caffeine.remove.fanout";
    public static final String CUSTOMIZED_CACHE_REMOVE_FANOUT="customize.cache.remove.fanout";

    /*
     * 死信队列和死信交换机和永久删除队列
     */
    public static final String DLX_EXCHANGE="dlx.exchange";

    public static final String COURIER_DELETE_QUEUE="courier.delete.queue";
    public static final String DLQ_COURIER="dlq.courier";




}
