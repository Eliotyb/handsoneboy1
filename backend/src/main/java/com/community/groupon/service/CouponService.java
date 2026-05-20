package com.community.groupon.service;

import com.community.groupon.entity.Coupon;
import com.community.groupon.mapper.CouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CouponService {

    @Autowired
    private CouponMapper couponMapper;

    public List<Coupon> findByUserId(Long userId) {
        couponMapper.updateExpiredCoupons();
        return couponMapper.findByUserId(userId);
    }

    public Map<String, Object> getCouponStats(Long userId) {
        List<Coupon> allCoupons = findByUserId(userId);

        long available = allCoupons.stream().filter(c -> "available".equals(c.getStatus())).count();
        long used = allCoupons.stream().filter(c -> "used".equals(c.getStatus())).count();
        long expired = allCoupons.stream().filter(c -> "expired".equals(c.getStatus())).count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("available", available);
        stats.put("used", used);
        stats.put("expired", expired);
        stats.put("total", (long) allCoupons.size());
        return stats;
    }

    public Coupon receiveCoupon(Long userId, Long couponId) {
        Coupon coupon = new Coupon();
        coupon.setUserId(userId);
        coupon.setTitle("新人专享券");
        coupon.setAmount(20);
        coupon.setCondition("满99可用");
        coupon.setStatus("available");
        coupon.setSource("system");
        coupon.setExpireTime(LocalDateTime.now().plusDays(30));

        couponMapper.insert(coupon);
        return coupon;
    }

    public Coupon exchangeCoupon(Long userId, String code) {
        if ("PULSE2024".equalsIgnoreCase(code)) {
            Coupon coupon = new Coupon();
            coupon.setUserId(userId);
            coupon.setTitle("兑换专享券");
            coupon.setAmount(50);
            coupon.setCondition("满199可用");
            coupon.setStatus("available");
            coupon.setSource("exchange");
            coupon.setExpireTime(LocalDateTime.now().plusDays(60));

            couponMapper.insert(coupon);
            return coupon;
        }
        throw new RuntimeException("兑换码无效");
    }

    public boolean useCoupon(Long couponId) {
        int result = couponMapper.useCoupon(couponId);
        return result > 0;
    }
}
