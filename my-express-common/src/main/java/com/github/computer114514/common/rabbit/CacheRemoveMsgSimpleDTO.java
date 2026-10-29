package com.github.computer114514.common.rabbit;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CacheRemoveMsgSimpleDTO {
    private String cacheKey;
}
