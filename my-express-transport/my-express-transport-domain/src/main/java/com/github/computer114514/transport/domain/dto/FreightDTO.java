package com.github.computer114514.transport.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FreightDTO {
    Long waybillId;
    Integer weight;
    Integer volume;
    String itemInfo;
}
