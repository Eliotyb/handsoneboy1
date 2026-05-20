package com.community.groupon.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Coupon {
    private Long id;
    private Long userId;
    private String title;
    private Integer amount;
    private String condition;
    private String status; // available, used, expired
    private LocalDateTime receiveTime;
    private LocalDateTime useTime;
    private LocalDateTime expireTime;
    private String source; // system, exchange, activity
}
