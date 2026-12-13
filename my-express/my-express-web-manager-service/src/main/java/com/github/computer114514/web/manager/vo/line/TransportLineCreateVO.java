package com.github.computer114514.web.manager.vo.line;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransportLineCreateVO {
    @NotBlank(message = "请填写路线名称!")
    @Size(min = 2,max=15,message = "路线名称长度错误!")
    private String  name ;
    @NotNull(message = "请选择机构!")
    private Long  firstId;
    @NotNull(message = "请选择机构!")
    private Long  secondId;
    @NotNull(message = "请选择路线类型!")
    private Integer type;
}
