package com.community.groupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.groupon.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}