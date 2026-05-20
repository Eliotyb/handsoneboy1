package com.community.groupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.groupon.entity.SeckillProduct;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SeckillProductMapper extends BaseMapper<SeckillProduct> {

    @Select("SELECT * FROM seckill_product WHERE activity_id = #{activityId}")
    List<SeckillProduct> findByActivityId(Long activityId);

    @Delete("DELETE FROM seckill_product WHERE activity_id = #{activityId}")
    int deleteByActivityId(Long activityId);
}