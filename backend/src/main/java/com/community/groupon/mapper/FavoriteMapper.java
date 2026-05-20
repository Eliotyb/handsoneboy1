package com.community.groupon.mapper;

import com.community.groupon.entity.Favorite;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FavoriteMapper {

    @Select("SELECT * FROM favorite WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Favorite> findByUserId(Long userId);

    @Select("SELECT * FROM favorite WHERE user_id = #{userId} AND product_id = #{productId}")
    Favorite findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    @Insert("INSERT INTO favorite (user_id, product_id, product_name, product_image, price, category, create_time) " +
            "VALUES (#{userId}, #{productId}, #{productName}, #{productImage}, #{price}, #{category}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Favorite favorite);

    @Delete("DELETE FROM favorite WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM favorite WHERE user_id = #{userId} AND product_id IN (${productIds})")
    int batchDelete(@Param("userId") Long userId, @Param("productIds") String productIds);
}
