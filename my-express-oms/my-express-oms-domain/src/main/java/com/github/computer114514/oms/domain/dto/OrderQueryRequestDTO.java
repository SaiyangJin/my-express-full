package com.github.computer114514.oms.domain.dto;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "订单查询分页请求参数")
public class OrderQueryRequestDTO extends BasePageRequestDTO {

}
