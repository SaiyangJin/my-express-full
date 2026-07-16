package com.github.computer114514.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BasePageDTO <T>{
    private Long count;

    private List<T> list;
}
