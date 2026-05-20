package com.community.groupon.service;

import com.community.groupon.entity.Cart;
import com.community.groupon.entity.Product;
import com.community.groupon.mapper.CartMapper;
import com.community.groupon.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    public List<Cart> getCartByUserId(Long userId) {
        return cartMapper.findByUserId(userId);
    }

    public void addToCart(Long userId, Long productId, Integer quantity) {
        Cart existingCart = cartMapper.findByUserIdAndProductId(userId, productId);

        if (existingCart != null) {
            cartMapper.updateQuantity(existingCart.getId(), existingCart.getQuantity() + quantity);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);

            Product product = productMapper.selectById(productId);
            if (product != null) {
                cart.setProductName(product.getName());
                cart.setProductImage(product.getImage());
                cart.setPrice(product.getPrice());
            } else {
                cart.setProductName("未知商品");
                cart.setPrice(BigDecimal.ZERO);
            }

            cartMapper.insert(cart);
        }
    }

    public void addToCart(Long userId, Long productId, Integer quantity, String productName, String productImage, BigDecimal price) {
        Cart existingCart = cartMapper.findByUserIdAndProductId(userId, productId);

        if (existingCart != null) {
            cartMapper.updateQuantity(existingCart.getId(), existingCart.getQuantity() + quantity);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cart.setProductName(productName);
            cart.setProductImage(productImage);
            cart.setPrice(price);
            cartMapper.insert(cart);
        }
    }

    public void updateQuantity(Long cartId, Integer quantity) {
        if (quantity <= 0) {
            cartMapper.deleteById(cartId);
        } else {
            cartMapper.setQuantity(cartId, quantity);
        }
    }

    public void removeFromCart(Long cartId) {
        cartMapper.deleteById(cartId);
    }

    public void clearCart(Long userId) {
        cartMapper.deleteByUserId(userId);
    }
}
