package com.github.computer114514.common.constant;

import lombok.Data;

public class RabbitMqConstant {
    public static final String  ROUTE_PLAN_EXCHANGE="routePlan.direct";
    public static final String  COURIER_TASK_EXCHANGE="courierTask.direct";




    public static final String  ROUTE_PLAN_CREATE_ROUTE_KEY="routePlan.create";
    public static final String  COURIER_TASK_CREATE_ROUTE_KEY="courierTask.create";





    public static final String  ROUTE_PLAN_CREATE_QUEUE="routePlan.create.queue";
    public static final String  COURIER_TASK_CREATE_QUEUE="courierTask.create.queue";
}
