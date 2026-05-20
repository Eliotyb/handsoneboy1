package com.community.groupon.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Wallet {
    private Long id;
    private Long userId;
    private BigDecimal balance;      // 余额
    private Integer points;          // 积分
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
