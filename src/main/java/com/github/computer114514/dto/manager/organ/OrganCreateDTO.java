package com.github.computer114514.dto.manager.organ;

import lombok.Builder;
import lombok.Data;

/**
 * 路线创建/更新 数据传输对象
 */
@Data
@Builder
//距离m，时间s，财务分
public class OrganCreateDTO {

    // ================= 1. 起点 TTC 节点参数 =================
    /** 起点 BID (Neo4j 整数推荐用 Long) */
    private Long firstBid;
    /** 起点经度 */
    private Double longitude;
    /** 起点纬度 */
    private Double latitude;
    /** 起点名称 */
    private String firstName;
    /*
      父节点bid
     */
    private Long parentId;

    // ================= 2. 终点 OTC 节点参数 =================
    /** 终点 BID */
//    private Long endBid;

//    // ================= 3. 去程路线 IN_LINE 参数 =================
//    /** 去程路线 BID */
//    private Long inBid;
//    /** 去程路线名称 */
//    private String inName;
//    /** 去程成本 (涉及金额建议用 BigDecimal，若只是简单数值可用 Double) */
//    private Long inCost;
//    /** 去程耗时 (单位视业务而定，如小时用 Double，分钟用 Long) */
//    private Long inTime;
//    /** 去程距离 (公里/米) */
//    private Long inDistance;
//    /** 去程起点 ID */
//    private Long inStartId;
//    /** 去程终点 ID */
//    private Long inEndId;
//
//    // ================= 4. 回程路线 OUT_LINE 参数 =================
//    /** 回程路线 BID */
//    private Long outBid;
//    /** 回程路线名称 */
//    private String outName;
//    /** 回程成本 */
//    private Long outCost;
//    /** 回程耗时 */
//    private Long outTime;
//    /** 回程距离 */
//    private Long outDistance;
//    /** 回程起点 ID */
//    private Long outStartId;
//    /** 回程终点 ID */
//    private Long outEndId;
}