package com.github.computer114514.transport.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FreightDTO {
    Long waybillId;
    Integer weight;
    Integer volume;
    String itemInfo;
}
