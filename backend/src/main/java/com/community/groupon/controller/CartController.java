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
}
