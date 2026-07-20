package com.github.computer114514.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressBookVO {

    private Long id;
    private String name;
    private Long userId;
    private String address;
    private String phone;
    private Integer isDefault;
}