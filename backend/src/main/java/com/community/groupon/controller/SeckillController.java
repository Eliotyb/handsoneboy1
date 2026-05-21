package com.community.groupon.controller;

import com.community.groupon.common.Result;
import com.community.groupon.entity.Order;
import com.community.groupon.entity.SeckillActivity;
import com.community.groupon.entity.SeckillProduct;
import com.community.groupon.service.OrderService;
import com.community.groupon.service.SeckillActivityService;
import com.community.groupon.service.SeckillProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/seckill")
public class SeckillController {

    @Autowired
    private SeckillActivityService seckillActivityService;

    @Autowired
    private SeckillProductService seckillProductService;

    @Autowired
    private OrderService orderService;

    @PostMapping("/buy")
    public Result<?> buy(@RequestBody SeckillBuyRequest request) {
        try {
            System.out.println("[Seckill] 收到秒杀请求: userId=" + request.getUserId() 
                + ", activityId=" + request.getActivityId()
                + ", productId=" + request.getProductId());

            // 1. 验证活动是否存在且有效
            SeckillActivity activity = seckillActivityService.findById(request.getActivityId());
            if (activity == null) {
                return Result.error("秒杀活动不存在");
            }

            if (activity.getStatus() != 1) {
                return Result.error("活动未开始或已结束");
            }

            Date now = new Date();
            if (now.before(activity.getStartTime()) || now.after(activity.getEndTime())) {
                return Result.error("不在活动时间范围内");
            }

            // 2. 查询秒杀商品信息
            List<SeckillProduct> products = seckillProductService.findByActivityId(request.getActivityId());
            if (products == null || products.isEmpty()) {
                return Result.error("该活动暂无商品");
            }

            // 查找指定商品或使用第一个商品
            SeckillProduct targetProduct = null;
            if (request.getProductId() != null) {
                for (SeckillProduct sp : products) {
                    if (sp.getProductId().equals(request.getProductId())) {
                        targetProduct = sp;
                        break;
                    }
                }
            }
            
            if (targetProduct == null) {
                targetProduct = products.get(0);
            }

            // 3. 检查库存
            int remainingStock = targetProduct.getSeckillStock() - (targetProduct.getSoldCount() != null ? targetProduct.getSoldCount() : 0);
            if (remainingStock <= 0) {
                return Result.error("商品已售罄，下次再来吧！");
            }

            // 4. 创建订单
            Order order = new Order();
            order.setUserId(request.getUserId());
            order.setProductId(targetProduct.getProductId());
            order.setQuantity(1);
            order.setStatus(0); // 待付款状态
            
            // 生成订单号
            String orderNo = "SEC-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            order.setOrderNo(orderNo);
            
            // 设置商品信息（从秒杀价格）
            order.setProductName(activity.getName()); // 使用活动名称作为商品名
            order.setTotalAmount(targetProduct.getSeckillPrice());
            order.setCreateTime(now);
            
            // 保存订单
            Order savedOrder = orderService.save(order);
            
            // 5. 更新秒杀库存
            int newSoldCount = (targetProduct.getSoldCount() != null ? targetProduct.getSoldCount() : 0) + 1;
            seckillProductService.updateSoldCount(targetProduct.getId(), newSoldCount);

            System.out.println("[Seckill] 抢购成功! 订单号: " + orderNo 
                + ", 商品: " + activity.getName()
                + ", 价格: ¥" + targetProduct.getSeckillPrice());

            // 返回成功结果，包含订单ID
            return Result.success(new SeckillBuyResponse(
                savedOrder.getId(),
                orderNo,
                "抢购成功！"
            ));

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("[Seckill] 抢购失败: " + e.getMessage());
            return Result.error("抢购失败: " + e.getMessage());
        }
    }

    // 请求对象
    public static class SeckillBuyRequest {
        private Long userId;
        private Long activityId;
        private Long productId;

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public Long getActivityId() { return activityId; }
        public void setActivityId(Long activityId) { this.activityId = activityId; }
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
    }

    // 响应对象
    public static class SeckillBuyResponse {
        private Long orderId;
        private String orderNo;
        private String message;

        public SeckillBuyResponse(Long orderId, String orderNo, String message) {
            this.orderId = orderId;
            this.orderNo = orderNo;
            this.message = message;
        }

        public Long getOrderId() { return orderId; }
        public String getOrderNo() { return orderNo; }
        public String getMessage() { return message; }
    }
}
