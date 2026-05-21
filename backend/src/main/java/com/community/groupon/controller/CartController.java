package com.community.groupon.controller;

import com.community.groupon.common.Result;
import com.community.groupon.entity.Cart;
import com.community.groupon.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public Result<List<Cart>> getCart(@RequestParam Long userId) {
        return Result.success(cartService.getCartByUserId(userId));
    }

    @PostMapping
    public Result<Void> addToCart(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long productId = Long.valueOf(request.get("productId").toString());
            Integer quantity = Integer.valueOf(request.get("quantity").toString());

            if (request.containsKey("productName") && request.get("productName") != null) {
                String productName = request.get("productName").toString();
                String productImage = request.get("productImage") != null ? 
                    request.get("productImage").toString() : "";
                BigDecimal price = new BigDecimal(request.get("price").toString());
                
                cartService.addToCart(userId, productId, quantity, productName, productImage, price);
            } else {
                cartService.addToCart(userId, productId, quantity);
            }
            
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("添加购物车失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Integer quantity = Integer.valueOf(request.get("quantity").toString());
            cartService.updateQuantity(id, quantity);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> removeFromCart(@PathVariable Long id) {
        cartService.removeFromCart(id);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> clearCart(@RequestParam Long userId) {
        cartService.clearCart(userId);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result<String> batchAddToCart(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");

            if (items == null || items.isEmpty()) {
                return Result.error("购物车列表不能为空");
            }

            List<Cart> cartItems = new java.util.ArrayList<>();

            for (Map<String, Object> item : items) {
                Cart cart = new Cart();
                cart.setProductId(Long.valueOf(item.get("productId").toString()));
                cart.setQuantity(item.get("quantity") != null ?
                    Integer.valueOf(item.get("quantity").toString()) : 1);

                if (item.containsKey("productName") && item.get("productName") != null) {
                    cart.setProductName(item.get("productName").toString());
                    cart.setProductImage(item.get("productImage") != null ?
                        item.get("productImage").toString() : "");
                    cart.setPrice(new BigDecimal(item.get("price").toString()));
                }

                cartItems.add(cart);
            }

            cartService.batchAddToCart(userId, cartItems);

            return Result.success("批量添加成功: 新增 " + cartItems.size() + " 件商品");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量添加失败: " + e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<Boolean> updateCartItem(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long productId = Long.valueOf(request.get("productId").toString());
            Integer quantity = Integer.valueOf(request.get("quantity").toString());

            boolean success = cartService.updateCartItem(userId, productId, quantity);
            if (success) {
                return Result.success(true);
            } else {
                return Result.error("更新失败：购物车项不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新失败: " + e.getMessage());
        }
    }
}
