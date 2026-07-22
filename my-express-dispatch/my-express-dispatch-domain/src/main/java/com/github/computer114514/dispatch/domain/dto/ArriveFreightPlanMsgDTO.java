package com.github.computer114514.dispatch.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArriveFreightPlanMsgDTO {
    private Long organId;
    private List<Long> wayBillIdList;
}
