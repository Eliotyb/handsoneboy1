package com.community.groupon.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long productId;
    @TableField(exist = false)
    private String productName;
    @TableField(exist = false)
    private String productImage;
    private Integer quantity;
    @TableField(exist = false)
    private BigDecimal price;
    @TableField(exist = false)
    private BigDecimal amount;
    @TableField(exist = false)
    private BigDecimal seckillPrice;
    private Integer status;
    @TableField(exist = false)
    private Integer paymentType;
    private Date createTime;
    private Date payTime;
    private Date shipTime;
    @TableField(exist = false)
    private Date completeTime;
    private Date updateTime;
}