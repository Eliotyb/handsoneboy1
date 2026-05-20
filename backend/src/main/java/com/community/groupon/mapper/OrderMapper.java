package com.community.groupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.groupon.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}