package com.github.computer114514.common.rabbit;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CacheRemoveMsgDTO {
    private String cacheNames;
    private String key;
}
