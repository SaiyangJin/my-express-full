package com.github.computer114514.driver.domain.dto;

import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DriverBaseInfoDTO extends BaseInfoDTO {
    private Long organId;

    private DriverStatusEnum status;
}
