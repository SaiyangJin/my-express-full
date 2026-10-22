package com.github.computer114514.transport.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.computer114514.transport.service.entity.TaskWaybillEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TaskWaybillMapper extends BaseMapper<TaskWaybillEntity> {
    //Mybatis手写批量插入
    @Insert("""
        <script>
        INSERT INTO task_waybill (task_id, waybill_id, load_time, create_time) values
        <foreach collection='list' item='item' separator=','>
        (#{item.taskId}, #{item.waybillId}, #{item.loadTime}, #{item.createTime})
        </foreach>
        </script>
""")
    void saveBatchOld(@Param("list") List<TaskWaybillEntity> taskWaybillEntityList);
}
