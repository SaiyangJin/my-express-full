package com.github.computer114514.organ.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportLineDTO {
//    private Long  id;
    private String  name ;
    private Long  firstId;
    private Long  secondId;
    private Integer type;
    private Long updateTime;
}
