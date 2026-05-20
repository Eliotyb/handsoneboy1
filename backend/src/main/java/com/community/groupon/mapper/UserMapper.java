package com.community.groupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.groupon.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
