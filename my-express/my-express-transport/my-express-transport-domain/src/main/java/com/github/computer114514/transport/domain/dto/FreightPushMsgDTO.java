package com.github.computer114514.transport.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Redis outbox 动作 freight.push 的消息体：把一件货物推入 freight:{from}:{to} 队列
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FreightPushMsgDTO {
    /**
     * 目标 Redis list 的 key，格式 freight:{fromOrganId}:{toOrganId}
     */
    private String key;

    /**
     * 入队货物数据
     */
    private FreightDTO freightDTO;
}
