package com.github.computer114514.web.driver.vo;

import com.github.computer114514.web.manager.vo.organ.OrganVO;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class TransportTaskVO {
    private Long id;

    private String taskNo;

    //注意不同!
    private OrganVO startOrganVO;

    //注意不同！要封装VO
    private OrganVO endOrganVO;

    private Long truckId;

    /** 计划发车时间 */
    private LocalDateTime planLeavingTime;

    /** 计划到达时间 */
    private LocalDateTime planArrivingTime;

    /** 货物载重(g) */
    private Integer weight;

    /** 货物体积(cm³) */
    private Integer volume;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
