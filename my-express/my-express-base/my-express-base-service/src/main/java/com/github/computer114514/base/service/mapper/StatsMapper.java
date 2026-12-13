package com.github.computer114514.base.service.mapper;

import com.github.computer114514.base.domain.dto.StatsDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StatsMapper {

    /**
     * 全局首页统计
     */
    @Select("""
            SELECT
                (SELECT COUNT(*) FROM `transport_task` WHERE `is_deleted` = 0) AS transportTaskCount,
                (SELECT COUNT(*) FROM `courier_task`)                           AS courierTaskCount,
                (SELECT COUNT(*) FROM `waybill`)                                AS waybillCount,
                (SELECT COUNT(*) FROM `driver` WHERE `is_deleted` = 0)          AS driverCount,
                (SELECT COUNT(*) FROM `courier` WHERE `delete_flag` = 0)        AS courierCount,
                (SELECT COUNT(*) FROM `truck` WHERE `is_deleted` = 0)           AS truckCount
            """)
    StatsDTO getStats();

    /**
     * 机构统计：运输任务按起点机构归属
     */
    @Select("SELECT COUNT(*) FROM `transport_task` WHERE `is_deleted` = 0 AND `start_id` = #{organId}")
    Long countTransportTasks(@Param("organId") Long organId);

    /**
     * 机构统计：快递员任务按快递员所属机构归属
     */
    @Select("""
            SELECT COUNT(*) FROM `courier_task` ct
            JOIN `courier` c ON ct.`courier_id` = c.`id`
            WHERE c.`organ_bid` = #{organId}
            """)
    Long countCourierTasks(@Param("organId") Long organId);

    /**
     * 机构统计：运单按起点机构归属
     */
    @Select("SELECT COUNT(*) FROM `waybill` WHERE `start_organ_id` = #{organId}")
    Long countWaybills(@Param("organId") Long organId);

    /**
     * 机构统计：司机
     */
    @Select("SELECT COUNT(*) FROM `driver` WHERE `is_deleted` = 0 AND `organ_id` = #{organId}")
    Long countDrivers(@Param("organId") Long organId);

    /**
     * 机构统计：快递员
     */
    @Select("SELECT COUNT(*) FROM `courier` WHERE `delete_flag` = 0 AND `organ_bid` = #{organId}")
    Long countCouriers(@Param("organId") Long organId);

    /**
     * 机构统计：卡车
     */
    @Select("SELECT COUNT(*) FROM `truck` WHERE `is_deleted` = 0 AND `organ_id` = #{organId}")
    Long countTrucks(@Param("organId") Long organId);
}
