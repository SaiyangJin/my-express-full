package com.github.computer114514.courier.domain.dto.courier;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierUpdateDTO extends CourierBaseSaveDTO {
    @NotNull(message = "id不能为空")
    private Long id;
}
