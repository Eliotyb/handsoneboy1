package com.community.groupon.mapper;

import com.community.groupon.entity.Wallet;
import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;

@Mapper
public interface WalletMapper {

    @Select("SELECT * FROM wallet WHERE user_id = #{userId}")
    Wallet findByUserId(Long userId);

    @Insert("INSERT INTO wallet (user_id, balance, points, create_time, update_time) " +
            "VALUES (#{userId}, #{balance}, #{points}, NOW(), NOW()) " +
            "ON DUPLICATE KEY UPDATE update_time = NOW()")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Wallet wallet);

    @Update("UPDATE wallet SET balance = balance + #{amount}, update_time = NOW() WHERE user_id = #{userId}")
    int recharge(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE wallet SET balance = balance - #{amount}, points = points + #{points}, update_time = NOW() WHERE user_id = #{userId} AND balance >= #{amount}")
    int exchange(@Param("userId") Long userId, @Param("amount") BigDecimal amount, @Param("points") Integer points);
}
