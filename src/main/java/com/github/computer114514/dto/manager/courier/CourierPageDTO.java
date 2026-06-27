package com.github.computer114514.dto.manager.courier;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierPageDTO {
    private Integer pageSize;
    private Integer pageNum;
}
