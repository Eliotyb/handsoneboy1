package com.community.groupon.mapper;

import com.community.groupon.entity.Coupon;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CouponMapper {

    @Select("SELECT * FROM coupon WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Coupon> findByUserId(Long userId);

    @Select("SELECT * FROM coupon WHERE user_id = #{userId} AND status = #{status}")
    List<Coupon> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    @Insert("INSERT INTO coupon (user_id, title, amount, condition, status, source, receive_time, expire_time) " +
            "VALUES (#{userId}, #{title}, #{amount}, #{condition}, #{status}, #{source}, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY))")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Coupon coupon);

    @Update("UPDATE coupon SET status = 'used', use_time = NOW() WHERE id = #{id} AND status = 'available'")
    int useCoupon(Long id);

    @Update("UPDATE coupon SET status = 'expired' WHERE status = 'available' AND expire_time < NOW()")
    int updateExpiredCoupons();
}
