package com.github.computer114514.web.manager.vo.organ;

import lombok.Builder;
import lombok.Data;

import java.util.List;
@Data
@Builder
public class NodeTreeVO {
    private String label;
    private List<NodeTreeVO> children;
    private Long bid;
    private Long parentBid;
}
