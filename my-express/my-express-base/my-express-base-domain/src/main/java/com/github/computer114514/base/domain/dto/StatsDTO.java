package com.github.computer114514.base.domain.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StatsDTO {

    /** 运输任务总数 */
    private Long transportTaskCount;

    /** 快递员任务总数 */
    private Long courierTaskCount;

    /** 运单总数 */
    private Long waybillCount;

    /** 司机总数 */
    private Long driverCount;

    /** 快递员总数 */
    private Long courierCount;

    /** 卡车总数 */
    private Long truckCount;
}
