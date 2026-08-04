package com.github.computer114514.user.vo;

import com.github.computer114514.common.dto.CoordinateDTO;
import lombok.Data;

import java.util.List;
@Data
public class TrackVO {
    private String orderId;
    private List<CoordinateDTO> list;
    private String startCityName;
    private String endCityName;
    private TrackCurrentInfoVO trackCurrentInfoDTO;
}
