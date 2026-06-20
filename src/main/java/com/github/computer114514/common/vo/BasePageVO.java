package com.github.computer114514.common.vo;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.util.List;
@Data
public class BasePageVO<T>{
    private Integer count;

    private List<T> list;
}
