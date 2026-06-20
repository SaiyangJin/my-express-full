package com.github.computer114514.vo.courier;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

/**
 * 司机端任务列表的vo
 */
@Data
public class CourierTaskVO {
    private Long id;

    private String address;

    private String itemInfo;
}
