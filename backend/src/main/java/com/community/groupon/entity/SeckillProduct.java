package com.community.groupon.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("seckill_product")
public class SeckillProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long activityId;
    private Long productId;
    private BigDecimal seckillPrice;
    private Integer seckillStock;
    private Integer soldCount;
    @TableField(exist = false)
    private Integer perUserLimit;
    private Date createTime;
    @TableField(exist = false)
    private Date updateTime;
}