package com.github.computer114514.dto.manager.courier;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierUpdateDTO {
    @NonNull
    private Long id;

    private Long organBid;

    private String name;

    private String phone;


    private String appImage;
}
