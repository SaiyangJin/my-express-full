package com.github.computer114514.common.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoordinateDTO {
    @NonNull
    private Double longitude;
    //经度
    @NonNull
    private Double latitude;
    //纬度
}
