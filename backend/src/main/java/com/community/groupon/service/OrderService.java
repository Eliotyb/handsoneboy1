package com.community.groupon.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.entity.Order;
import com.community.groupon.entity.Product;
import com.community.groupon.entity.User;
import com.community.groupon.mapper.OrderMapper;
import com.community.groupon.mapper.ProductMapper;
import com.community.groupon.mapper.UserMapper;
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

    @Autowired
    private UserMapper userMapper;

    /**
     * 分页查询所有订单（带关联信息）
     */
    public Page<Order> findAll(Integer pageNum, Integer pageSize) {
        try {
            Page<Order> page = new Page<>(pageNum, pageSize);
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.orderByDesc("create_time");
            Page<Order> result = orderMapper.selectPage(page, queryWrapper);

            if (result != null && result.getRecords() != null) {
                System.out.println("[OrderService] 查询到 " + result.getRecords().size() + " 条订单记录");
                List<Order> enrichedOrders = enrichOrdersWithDetails(result.getRecords());
                result.setRecords(enrichedOrders);
            }

            return result;
        } catch (Exception e) {
            System.err.println("[OrderService] ❌ findAll方法异常: " + e.getMessage());
            e.printStackTrace();

            Page<Order> emptyPage = new Page<>(pageNum, pageSize);
            emptyPage.setRecords(new java.util.ArrayList<>());
            emptyPage.setTotal(0);
            return emptyPage;
        }
    }

    /**
     * 根据用户ID查询订单
     */
    public List<Order> findByUserId(Long userId) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        List<Order> orders = orderMapper.selectList(queryWrapper);
        return enrichOrdersWithDetails(orders);
    }

    /**
     * 根据状态查询订单
     */
    public List<Order> findByStatus(Integer status) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("create_time");
        List<Order> orders = orderMapper.selectList(queryWrapper);
        return enrichOrdersWithDetails(orders);
    }

    /**
     * 根据ID查询订单详情
     */
    public Order findById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            List<Order> singleOrderList = java.util.Collections.singletonList(order);
            enrichOrdersWithDetails(singleOrderList);
            return singleOrderList.get(0);
        }
        return null;
    }

    /**
     * 保存/创建订单（自动填充商品信息和计算金额）
     */
    public Order save(Order order) {
        if (order.getId() == null) {
            // 自动生成订单编号
            if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
                String prefix = "ORD";
                order.setOrderNo(prefix + System.currentTimeMillis());
            }

            // 设置创建时间
            if (order.getCreateTime() == null) {
                order.setCreateTime(new Date());
            }

            // 从商品表获取信息并填充
            if (order.getProductId() != null) {
                Product product = productMapper.selectById(order.getProductId());
                if (product != null) {
                    order.setProductName(product.getName());
                    order.setProductImage(product.getImage());

                    // 设置单价（用于显示）
                    if (order.getPrice() == null) {
                        order.setPrice(product.getPrice());
                    }

                    // 如果没有设置总金额，自动计算
                    if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(BigDecimal.ZERO) == 0) {
                        int quantity = order.getQuantity() != null ? order.getQuantity() : 1;
                        BigDecimal unitPrice = order.getPrice() != null ? order.getPrice() : product.getPrice();
                        order.setTotalAmount(unitPrice.multiply(new BigDecimal(quantity)));
                    }
                }
            }

            // 默认状态为待付款
            if (order.getStatus() == null) {
                order.setStatus(0);
            }

            // 插入数据库
            orderMapper.insert(order);

            System.out.println("[OrderService] ✅ 新订单已创建: " + order.getOrderNo()
                    + ", userId=" + order.getUserId()
                    + ", totalAmount=" + order.getTotalAmount()
                    + ", status=" + order.getStatus());
        } else {
            // 更新订单
            if (order.getProductId() != null && (order.getPrice() == null || order.getTotalAmount() == null)) {
                Product product = productMapper.selectById(order.getProductId());
                if (product != null) {
                    order.setProductName(product.getName());
                    order.setProductImage(product.getImage());
                    order.setPrice(order.getPrice() != null ? order.getPrice() : product.getPrice());
                    int quantity = order.getQuantity() != null ? order.getQuantity() : 1;
                    order.setTotalAmount(order.getPrice().multiply(new BigDecimal(quantity)));
                }
            }

            orderMapper.updateById(order);
            System.out.println("[OrderService] ✅ 订单已更新: id=" + order.getId());
        }

        return order;
    }

    /**
     * 更新订单状态
     */
    public boolean updateStatus(Long id, Integer status) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(status);

        Date now = new Date();
        switch (status) {
            case 1: // 已支付
                order.setPayTime(now);
                break;
            case 3: // 已发货
                order.setShipTime(now);
                break;
            case 4: // 已完成（收货）
                order.setReceiveTime(now);
                break;
            default:
                break;
        }

        int rows = orderMapper.updateById(order);
        System.out.println("[OrderService] 订单状态更新: id=" + id + ", status=" + status + " " + getStatusName(status));
        return rows > 0;
    }

    /**
     * 删除订单
     */
    public boolean deleteById(Long id) {
        int rows = orderMapper.deleteById(id);
        System.out.println("[OrderService] 订单已删除: id=" + id);
        return rows > 0;
    }

    /**
     * 批量删除订单
     */
    public boolean deleteByIds(List<Long> ids) {
        int rows = orderMapper.deleteBatchIds(ids);
        System.out.println("[OrderService] 批量删除订单: " + ids.size() + "条");
        return rows > 0;
    }

    /**
     * 统计各状态的订单数量
     */
    public long countByStatus(Integer status) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        return orderMapper.selectCount(queryWrapper);
    }

    /**
     * 丰富订单详情（关联查询用户和商品信息）
     */
    private List<Order> enrichOrdersWithDetails(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return orders;
        }

        for (Order order : orders) {
            try {
                // 查询用户信息
                if (order.getUserId() != null) {
                    User user = userMapper.selectById(order.getUserId());
                    if (user != null) {
                        order.setUsername(user.getName());
                        order.setUserPhone(user.getPhone());
                    } else {
                        order.setUsername("用户" + order.getUserId());
                    }
                }

                // 查询商品信息（如果productId不为null）
                if (order.getProductId() != null) {
                    Product product = productMapper.selectById(order.getProductId());
                    if (product != null) {
                        // 设置商品名称和图片
                        if (order.getProductName() == null || order.getProductName().isEmpty()) {
                            order.setProductName(product.getName());
                        }
                        if (order.getProductImage() == null || order.getProductImage().isEmpty()) {
                            order.setProductImage(product.getImage());
                        }
                        // 设置单价
                        if (order.getPrice() == null) {
                            order.setPrice(product.getPrice());
                        }
                    } else {
                        if (order.getProductName() == null || order.getProductName().isEmpty()) {
                            order.setProductName("商品已下架(ID:" + order.getProductId() + ")");
                        }
                    }
                } else {
                    // productId为null时，显示提示
                    if (order.getProductName() == null || order.getProductName().isEmpty()) {
                        order.setProductName("未知商品");
                    }
                }

                // 确保必要字段不为null
                if (order.getQuantity() == null) {
                    order.setQuantity(1);
                }
                if (order.getTotalAmount() == null) {
                    order.setTotalAmount(BigDecimal.ZERO);
                }
                if (order.getPayAmount() == null) {
                    order.setPayAmount(BigDecimal.ZERO);
                }
                if (order.getPrice() == null) {
                    order.setPrice(BigDecimal.ZERO);
                }

            } catch (Exception e) {
                System.err.println("[OrderService] ❌ 丰富订单信息失败, orderId=" + order.getId() + ": " + e.getMessage());
                order.setProductName("数据异常");
                order.setTotalAmount(BigDecimal.ZERO);
            }
        }

        return orders;
    }

    /**
     * 获取状态名称
     */
    public String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待付款";
            case 1: return "已支付";
            case 2: return "待发货";
            case 3: return "已发货";
            case 4: return "已完成";
            case 5: return "已取消";
            default: return "未知";
        }
    }
}