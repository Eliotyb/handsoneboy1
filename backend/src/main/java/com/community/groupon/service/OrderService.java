package com.community.groupon.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.entity.Order;
import com.community.groupon.entity.Product;
import com.community.groupon.mapper.OrderMapper;
import com.community.groupon.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ProductMapper productMapper;

    public Page<Order> findAll(Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        Page<Order> result = orderMapper.selectPage(page, queryWrapper);
        result.setRecords(enrichOrdersWithProductInfo(result.getRecords()));
        return result;
    }

    public List<Order> findByUserId(Long userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        List<Order> orders = orderMapper.selectList(queryWrapper);
        return enrichOrdersWithProductInfo(orders);
    }

    public List<Order> findByStatus(Integer status) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("create_time");
        List<Order> orders = orderMapper.selectList(queryWrapper);
        return enrichOrdersWithProductInfo(orders);
    }

    public Order findById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            List<Order> singleOrderList = java.util.Collections.singletonList(order);
            enrichOrdersWithProductInfo(singleOrderList);
            return singleOrderList.get(0);
        }
        return null;
    }

    private List<Order> enrichOrdersWithProductInfo(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return orders;
        }

        for (Order order : orders) {
            if (order.getProductId() != null) {
                try {
                    Product product = productMapper.selectById(order.getProductId());
                    if (product != null) {
                        // 从 product 表获取真实价格和名称
                        order.setProductName(product.getName());
                        order.setProductImage(product.getImage());
                        // 设置单价
                        BigDecimal unitPrice = product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO;
                        order.setPrice(unitPrice);
                        // 计算总价 = 单价 × 数量
                        int quantity = order.getQuantity() != null ? order.getQuantity() : 1;
                        order.setAmount(unitPrice.multiply(new BigDecimal(quantity)));
                    } else {
                        order.setProductName("商品已下架");
                        order.setProductImage("");
                        order.setAmount(BigDecimal.ZERO);
                    }
                } catch (Exception e) {
                    System.err.println("[OrderService] 查询商品信息失败, productId=" + order.getProductId());
                    order.setProductName("未知商品");
                    order.setAmount(BigDecimal.ZERO);
                }
            } else {
                order.setProductName("未知商品");
                order.setAmount(BigDecimal.ZERO);
            }
        }
        return orders;
    }

    public Order save(Order order) {
        if (order.getId() == null) {
            if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
                String prefix = order.getStatus() != null && order.getStatus() == 1 ? "SEC" : "ORD";
                order.setOrderNo(prefix + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
            }
            
            if (order.getCreateTime() == null) {
                order.setCreateTime(new Date());
            }
            
            orderMapper.insert(order);
            
            System.out.println("[OrderService] 新订单已创建: " + order.getOrderNo() 
                + ", userId=" + order.getUserId()
                + ", productId=" + order.getProductId()
                + ", quantity=" + order.getQuantity());
        } else {
            order.setUpdateTime(new Date());
            orderMapper.updateById(order);
            System.out.println("[OrderService] 订单已更新: id=" + order.getId());
        }
        
        return order;
    }

    public boolean updateStatus(Long id, Integer status) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        order.setUpdateTime(new Date());
        int rows = orderMapper.updateById(order);
        System.out.println("[OrderService] 订单状态更新: id=" + id + ", status=" + status);
        return rows > 0;
    }

    public boolean deleteById(Long id) {
        int rows = orderMapper.deleteById(id);
        System.out.println("[OrderService] 订单已删除: id=" + id);
        return rows > 0;
    }

    public boolean deleteByIds(List<Long> ids) {
        int rows = orderMapper.deleteBatchIds(ids);
        System.out.println("[OrderService] 批量删除订单: " + ids.size() + "条");
        return rows > 0;
    }

    public long countByStatus(Integer status) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        return orderMapper.selectCount(queryWrapper);
    }
}
