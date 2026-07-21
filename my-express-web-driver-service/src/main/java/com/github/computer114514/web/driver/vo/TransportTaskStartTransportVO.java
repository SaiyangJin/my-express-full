package com.github.computer114514.web.driver.vo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TransportTaskStartTransportVO {
    @NotNull(message="请上传凭证!")
    @Size(min = 1,message = "请上传凭证!")
    @Size(max=3,message = "图片最多上传三张!")
    private List<String> startCredList;
    @NotNull(message="请选择任务!")
    private Long taskId;
}
