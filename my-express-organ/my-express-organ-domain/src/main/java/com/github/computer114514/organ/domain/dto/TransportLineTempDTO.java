package com.github.computer114514.organ.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportLineTempDTO {
    private String  name ;
    private Long  startId;
    private Long  endId;
    private Integer type;
    private Long updateTime;
}
