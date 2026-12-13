package com.github.computer114514.web.manager.vo.organ;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 这是数据传输使用的 VO，包含 parentBid，经过处理变成 TreeVO
 */
@Data
@Builder
public class NodeTreeVO {
    private String label;
    private List<NodeTreeVO> children;
    private Long bid;
    private Long parentBid;
}
