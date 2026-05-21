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

    // 数量和金额（根据数据库真实字段）
    private Integer quantity;
    private BigDecimal totalAmount;   // 对应 total_amount
    private BigDecimal payAmount;     // 对应 pay_amount

    // 订单状态：0-待付款，1-已支付，2-待发货，3-已发货，4-已完成，5-已取消
    private Integer status;

    // 时间字段（根据数据库真实字段名）
    private Date createTime;
    private Date payTime;
    private Date shipTime;
    private Date receiveTime;        // 对应 receive_time
    private Date finishTime;         // 对应 finish_time

    // 非数据库字段（关联查询用）
    @TableField(exist = false)
    private String productName;

    @TableField(exist = false)
    private String productImage;

    @TableField(exist = false)
    private BigDecimal price;        // 单价（计算用）

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String userPhone;

    @TableField(exist = false)
    private String categoryName;
}