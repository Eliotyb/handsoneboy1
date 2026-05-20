package com.community.groupon.mapper;

import com.community.groupon.entity.Cart;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CartMapper {

    @Select("SELECT c.*, p.name as product_name, p.image as product_image, p.price " +
            "FROM cart c LEFT JOIN product p ON c.product_id = p.id " +
            "WHERE c.user_id = #{userId} ORDER BY c.create_time DESC")
    List<Cart> findByUserId(Long userId);

    @Select("SELECT * FROM cart WHERE user_id = #{userId} AND product_id = #{productId}")
    Cart findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    @Insert("INSERT INTO cart (user_id, product_id, quantity, create_time) " +
            "VALUES (#{userId}, #{productId}, #{quantity}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Cart cart);

    @Update("UPDATE cart SET quantity = quantity + #{quantity} WHERE id = #{id}")
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Update("UPDATE cart SET quantity = #{quantity} WHERE id = #{id}")
    int setQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Delete("DELETE FROM cart WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM cart WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}
