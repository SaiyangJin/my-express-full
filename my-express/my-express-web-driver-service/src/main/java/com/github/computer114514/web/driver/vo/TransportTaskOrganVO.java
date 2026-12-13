package com.github.computer114514.web.driver.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportTaskOrganVO {
    private Long id;
    @NotBlank(message = "请输入机构名称(必须以转运中心/分拣中心/营业部结尾)")
    @Size(min = 2,max=15,message = "机构名称长度错误!")
    private String name;
    @NotNull(message = "latitude不能为空")

    private Double latitude;//纬度
    @NotNull(message = "longitude不能为空")
    private Double longitude;//经度

    private Long parentId;
    /**
     * 1,2,3表示otc，ttc，agency
     */
    @NotNull(message = "请选择结构类型")
    private Integer type;
}
