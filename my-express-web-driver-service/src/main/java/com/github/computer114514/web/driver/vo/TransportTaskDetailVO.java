package com.github.computer114514.web.driver.vo;


import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.FreightVO;
import com.github.computer114514.web.manager.vo.organ.OrganVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransportTaskDetailVO {
    private Long id;

    private String taskNo;

    private OrganVO startOrganVO;

    private OrganVO endOrganVO;

    //注意不同！要封装truck-SimpleVO
    private TruckSimpleVO truckSimpleVO;

    //注意不同！要指定List<FreightDTO>
    private List<FreightVO> FreightList;

    private LocalDateTime planLeavingTime;

    private LocalDateTime planArrivingTime;

    private Integer weight;

    private Integer volume;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
