package com.github.computer114514.web.driver.vo;

import com.github.computer114514.common.vo.BaseInfoVO;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DriverBaseInfoVO extends BaseInfoVO {
    private Long organId;

    private DriverStatusEnum status;

}
