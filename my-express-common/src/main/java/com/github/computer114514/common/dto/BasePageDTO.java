package com.github.computer114514.common.dto;

import lombok.Data;

import java.util.List;
@Data
public class BasePageDTO <T>{
    private Long count;

    private List<T> list;
}
