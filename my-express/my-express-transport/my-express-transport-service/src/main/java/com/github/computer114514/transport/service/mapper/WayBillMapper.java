package com.github.computer114514.transport.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.computer114514.transport.service.entity.WaybillEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WayBillMapper extends BaseMapper<WaybillEntity> {

    /**
     * 根据任务ID查询运单：waybill JOIN waybill。
     */
    @Select("""
            SELECT w.* order by tw.id FROM task_waybill tw
                inner join waybill w on tw.waybill_id=w.id
                             where tw.task_id=#{taskId}
            """)
    List<WaybillEntity> selectByTaskId(@Param("taskId") Long taskId);

}
