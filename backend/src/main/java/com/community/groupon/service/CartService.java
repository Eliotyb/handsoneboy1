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
        List<Cart> cartList = cartMapper.findByUserId(userId);

        // 自动补充商品信息（处理productName/price/image为空的旧数据）
        if (cartList != null && !cartList.isEmpty()) {
            for (Cart cart : cartList) {
                try {
                    // 如果关键字段为空且productId有效，从product表补充
                    if ((cart.getProductName() == null || cart.getProductName().isEmpty() ||
                         cart.getPrice() == null || cart.getPrice().compareTo(BigDecimal.ZERO) == 0 ||
                         cart.getProductImage() == null || cart.getProductImage().isEmpty())
                        && cart.getProductId() != null) {

                        System.out.println("[CartService] 补充商品信息, cartId=" + cart.getId()
                                + ", productId=" + cart.getProductId());

                        Product product = productMapper.selectById(cart.getProductId());
                        if (product != null) {
                            // 只补充空字段，保留已有数据
                            if (cart.getProductName() == null || cart.getProductName().isEmpty()) {
                                cart.setProductName(product.getName());
                            }
                            if (cart.getPrice() == null || cart.getPrice().compareTo(BigDecimal.ZERO) == 0) {
                                cart.setPrice(product.getPrice());
                            }
                            if (cart.getProductImage() == null || cart.getProductImage().isEmpty()) {
                                cart.setProductImage(product.getImage());
                            }

                            System.out.println("[CartService] ✅ 补充完成: " + product.getName()
                                    + " ¥" + product.getPrice());
                        } else {
                            // 商品已下架
                            if (cart.getProductName() == null || cart.getProductName().isEmpty()) {
                                cart.setProductName("商品已下架(ID:" + cart.getProductId() + ")");
                            }
                            if (cart.getPrice() == null) {
                                cart.setPrice(BigDecimal.ZERO);
                            }
                        }
                    }

                    // 最终兜底：确保必要字段不为null
                    if (cart.getProductName() == null || cart.getProductName().isEmpty()) {
                        cart.setProductName("未知商品");
                    }
                    if (cart.getPrice() == null) {
                        cart.setPrice(BigDecimal.ZERO);
                    }
                    if (cart.getQuantity() == null) {
                        cart.setQuantity(1);
                    }

                } catch (Exception e) {
                    System.err.println("[CartService] ❌ 补充商品信息失败, cartId=" + cart.getId()
                            + ": " + e.getMessage());
                    // 确保有默认值
                    if (cart.getProductName() == null || cart.getProductName().isEmpty()) {
                        cart.setProductName("数据异常");
                    }
                    if (cart.getPrice() == null) {
                        cart.setPrice(BigDecimal.ZERO);
                    }
                }
            }
        }

        return cartList;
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
        System.out.println("[CartService] ✅ 已清空用户购物车, userId=" + userId);
    }

    public void batchAddToCart(Long userId, List<Cart> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            System.out.println("[CartService] ⚠️ 批量添加: 购物车列表为空");
            return;
        }

        System.out.println("[CartService] 📦 开始批量添加 " + cartItems.size() + " 件商品到用户 " + userId + " 的购物车");

        int successCount = 0;
        int mergeCount = 0;

        for (Cart newItem : cartItems) {
            try {
                if (newItem.getProductId() == null) {
                    System.out.println("[CartService] ⚠️ 跳过无效商品（productId为空）");
                    continue;
                }

                Cart existingCart = cartMapper.findByUserIdAndProductId(userId, newItem.getProductId());

                if (existingCart != null) {
                    int newQuantity = existingCart.getQuantity() + (newItem.getQuantity() != null ? newItem.getQuantity() : 1);
                    cartMapper.updateQuantity(existingCart.getId(), newQuantity);
                    mergeCount++;
                    System.out.println("[CartService] 🔀 合并商品: " + newItem.getProductName()
                            + ", 新数量: " + newQuantity);
                } else {
                    Cart cart = new Cart();
                    cart.setUserId(userId);
                    cart.setProductId(newItem.getProductId());
                    cart.setQuantity(newItem.getQuantity() != null ? newItem.getQuantity() : 1);

                    if (newItem.getProductName() == null || newItem.getProductName().isEmpty()) {
                        this.enrichProductInfo(cart);
                    } else {
                        cart.setProductName(newItem.getProductName());
                        cart.setProductImage(newItem.getProductImage());
                        cart.setPrice(newItem.getPrice());
                    }

                    cartMapper.insert(cart);
                    successCount++;
                    System.out.println("[CartService] ➕ 新增商品: " + cart.getProductName());
                }
            } catch (Exception e) {
                System.err.println("[CartService] ❌ 批量添加失败, productId="
                        + newItem.getProductId() + ": " + e.getMessage());
            }
        }

        System.out.println("[CartService] ✅ 批量添加完成: 新增 "
                + successCount + " 件, 合并 " + mergeCount + " 件");
    }

    private void enrichProductInfo(Cart cart) {
        if (cart.getProductId() == null) return;

        try {
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null) {
                cart.setProductName(product.getName());
                cart.setProductImage(product.getImage());
                cart.setPrice(product.getPrice());
                System.out.println("[CartService] ℹ️ 自动补充商品信息: " + product.getName());
            } else {
                cart.setProductName("未知商品(ID:" + cart.getProductId() + ")");
                cart.setPrice(BigDecimal.ZERO);
                System.out.println("[CartService] ⚠️ 商品不存在: productId=" + cart.getProductId());
            }
        } catch (Exception e) {
            System.err.println("[CartService] ❌ 补充商品信息失败: " + e.getMessage());
            cart.setProductName("数据异常");
            cart.setPrice(BigDecimal.ZERO);
        }
    }

    public synchronized boolean updateCartItem(Long userId, Long productId, Integer quantity) {
        try {
            Cart existingCart = cartMapper.findByUserIdAndProductId(userId, productId);

            if (existingCart != null) {
                if (quantity <= 0) {
                    cartMapper.deleteById(existingCart.getId());
                    System.out.println("[CartService] 🗑️ 删除购物车项: cartId=" + existingCart.getId()
                            + ", productId=" + productId);
                    return true;
                } else {
                    cartMapper.updateQuantity(existingCart.getId(), quantity);
                    System.out.println("[CartService] ✏️ 更新数量: cartId=" + existingCart.getId()
                            + ", quantity=" + quantity);
                    return true;
                }
            } else {
                System.out.println("[CartService] ⚠️ 购物车项不存在: userId=" + userId
                        + ", productId=" + productId);
                return false;
            }
        } catch (Exception e) {
            System.err.println("[CartService] ❌ 更新失败: " + e.getMessage());
            return false;
        }
    }
}
