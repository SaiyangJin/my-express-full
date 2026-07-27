package com.github.computer114514.transport.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class TaskWaybillDTO {

    private Long id;

    /** 关联 transport_task.id */
    private Long taskId;

    /** 关联 waybill.id */
    private Long waybillId;

    /** 装车时间 */
    private LocalDateTime loadTime;

    private LocalDateTime createTime;
}
