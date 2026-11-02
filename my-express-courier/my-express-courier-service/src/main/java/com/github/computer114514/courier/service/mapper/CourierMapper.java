package com.github.computer114514.courier.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.computer114514.courier.service.entity.CourierEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourierMapper extends BaseMapper<CourierEntity> {
    @Select("select id from courier where delete_flag=0 order by update_time desc,id desc limit #{offset},#{pageSize} ")
    List<Long> getCourierIdListByPage(@Param("offset") Integer offset,@Param("pageSize") Integer pageSize);

}
