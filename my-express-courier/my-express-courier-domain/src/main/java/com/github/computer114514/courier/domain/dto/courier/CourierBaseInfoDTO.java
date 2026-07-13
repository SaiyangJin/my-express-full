package com.github.computer114514.courier.domain.dto.courier;

import com.github.computer114514.common.dto.BaseInfoDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierBaseInfoDTO extends BaseInfoDTO {
    private String image;
}
