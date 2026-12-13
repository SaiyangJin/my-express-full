package com.github.computer114514.web.manager.vo.line;

import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransportLineShowVO {
    private String  name ;
    private OrganInfoVO firstOrgan;
    private OrganInfoVO  secondOrgan;
    private Integer type;
    private Long updateTime;
}
