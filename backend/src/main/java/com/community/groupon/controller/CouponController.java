package com.community.groupon.controller;

import com.community.groupon.common.Result;
import com.community.groupon.entity.Coupon;
import com.community.groupon.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @GetMapping
    public Result<List<Coupon>> getCoupons(@RequestParam Long userId) {
        return Result.success(couponService.findByUserId(userId));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getCouponStats(@RequestParam Long userId) {
        return Result.success(couponService.getCouponStats(userId));
    }

    @PostMapping("/receive/{couponId}")
    public Result<Coupon> receiveCoupon(@RequestParam Long userId, @PathVariable Long couponId) {
        try {
            Coupon coupon = couponService.receiveCoupon(userId, couponId);
            return Result.success(coupon);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/exchange")
    public Result<Coupon> exchangeCoupon(@RequestBody Map<String, String> request) {
        Long userId = Long.valueOf(request.get("userId"));
        String code = request.get("code");

        try {
            Coupon coupon = couponService.exchangeCoupon(userId, code);
            return Result.success(coupon);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/use/{couponId}")
    public Result<Void> useCoupon(@PathVariable Long couponId) {
        boolean success = couponService.useCoupon(couponId);
        if (success) {
            return Result.success();
        }
        return Result.error("优惠券使用失败，可能已过期或已使用");
    }
}
