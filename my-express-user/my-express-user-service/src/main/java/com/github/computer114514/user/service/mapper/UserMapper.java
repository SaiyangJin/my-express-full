package com.github.computer114514.user.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.computer114514.user.service.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;


@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {

}
