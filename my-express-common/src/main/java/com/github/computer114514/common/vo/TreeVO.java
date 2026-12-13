package com.github.computer114514.common.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 这是前端表示形态的 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreeVO {
    private String id;
    private String label;
    private List<TreeVO> children;
}
