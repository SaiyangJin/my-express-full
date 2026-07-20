package com.github.computer114514.base.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressBookDTO {

    private Long id;
    private String name;
    private String address;
    private String phone;
    private Long userId;
    private Integer isDefault;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}