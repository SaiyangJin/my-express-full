package com.github.computer114514.common.constant;

/**
 * 统一lowerCamel点分
 * Direct Exchange：<domain>.direct
 * Routing Key：    <domain>.<action>           action 用 lowerCamel
 * Queue：          <domain>.<action>.queue
 * Fanout：         <domain>.<purpose>.fanout
 * DLX：            dlx.exchange
 * DLQ：            dlq.<domain>
 *
 */

public class RabbitMqConstant {
    //转运 Exchange
    public static final String TRANSPORT_DIRECT ="transport.direct";
    //快递员任务 Exchange
    public static final String COURIER_TASK_DIRECT ="courierTask.direct";
    //调度 Exchange
    public static final String  DISPATCH_DIRECT="dispatch.direct";
    //订单 Exchange
    public static final String ORDER_DIRECT ="order.direct";
    //===========================================================================================
    public static final String TRANSPORT_INFO_CREATE_ROUTE_KEY ="transport.infoCreate";
    public static final String  COURIER_TASK_CREATE_ROUTE_KEY="courierTask.create";
    public static final String  DISPATCH_ARRIVE_FREIGHT_PLAN_ROUTE_KEY="dispatch.arriveFreightPlan";
    //订单 状态更新RouteKey
    public static final String ORDER_PICK_UP_UPDATE_ROUTE_KEY ="order.statusUpdate";
    //===========================================================================================
    public static final String TRANSPORT_INFO_CREATE_QUEUE ="transport.infoCreate.queue";
    public static final String  COURIER_TASK_CREATE_QUEUE="courierTask.create.queue";
    public static final String  DISPATCH_ARRIVE_FREIGHT_PLAN_QUEUE="dispatch.arriveFreightPlan.queue";
    //订单 状态更新Queue
    public static final String ORDER_PICK_UP_UPDATE_QUEUE ="order.statusUpdate.queue";
    //===========================================================================================
    public static final String CACHE_REMOVE_FANOUT="caffeine.remove.fanout";
    public static final String CUSTOMIZED_CACHE_REMOVE_FANOUT="customizedCache.remove.fanout";
    //===========================================================================================

    /*
     * 死信队列和死信交换机和永久删除队列
     */
    public static final String DLX_EXCHANGE="dlx.exchange";
    public static final String COURIER_TASK_DELETE_QUEUE ="courierTask.delete.queue";
    public static final String DLQ_COURIER_TASK ="dlq.courierTask";




}
