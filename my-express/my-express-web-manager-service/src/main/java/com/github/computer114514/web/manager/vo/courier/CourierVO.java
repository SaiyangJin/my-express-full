package com.github.computer114514.web.manager.vo.courier;

import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourierVO {
    private Long id;

    private OrganInfoVO organInfoVO;

    private Integer onDuty;

    private String account;

    private String name;

    private String phone;

    private Integer status;

    private String appImage;
}
