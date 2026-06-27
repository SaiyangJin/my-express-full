package com.github.computer114514.dto.mongo;

import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Data
@Builder
public class CourierScopeDTO {
    @NonNull
    private String name;

    @NonNull
    private Long courierId;
}
