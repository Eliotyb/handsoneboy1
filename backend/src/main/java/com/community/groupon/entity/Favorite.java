package com.community.groupon.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Favorite {
    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private String productImage;
    private Double price;
    private String category;
    private LocalDateTime createTime;
}
