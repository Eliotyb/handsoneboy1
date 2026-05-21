package com.community.groupon.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.common.Result;
import com.community.groupon.entity.Order;
import com.community.groupon.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 获取订单列表（支持分页、状态筛选、关键词搜索）
     */
    @GetMapping
    public Result<Page<Order>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword) {

        // 如果指定了用户ID，查询该用户的订单
        if (userId != null) {
            List<Order> orders = orderService.findByUserId(userId);
            Page<Order> page = new Page<>(pageNum, pageSize);
            page.setRecords(orders);
            page.setTotal(orders.size());
            return Result.success(page);
        }

        // 如果指定了状态，按状态筛选
        if (status != null && keyword == null) {
            List<Order> orders = orderService.findByStatus(status);
            Page<Order> page = new Page<>(pageNum, pageSize);
            page.setRecords(orders);
            page.setTotal(orders.size());
            return Result.success(page);
        }

        // 默认查询所有订单
        return Result.success(orderService.findAll(pageNum, pageSize));
    }

    /**
     * 根据ID获取订单详情
     */
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return Result.error("订单ID无效");
        }
        Order order = orderService.findById(id);
        if (order != null) {
            return Result.success(order);
        }
        return Result.error("订单不存在");
    }

    /**
     * 获取用户的订单列表
     */
    @GetMapping("/user/{userId}")
    public Result<List<Order>> userOrders(@PathVariable Long userId) {
        if (userId == null || userId <= 0) {
            return Result.error("用户ID无效");
        }
        return Result.success(orderService.findByUserId(userId));
    }

    /**
     * 创建新订单
     */
    @PostMapping
    public Result<Order> create(@RequestBody Order order) {
        try {
            // 参数校验
            if (order.getUserId() == null) {
                return Result.error("用户ID不能为空");
            }
            if (order.getProductId() == null) {
                return Result.error("商品ID不能为空");
            }
            if (order.getQuantity() == null || order.getQuantity() <= 0) {
                return Result.error("购买数量必须大于0");
            }

            Order saved = orderService.save(order);
            return Result.success(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建订单失败: " + e.getMessage());
        }
    }

    /**
     * 更新订单信息
     */
    @PutMapping("/{id}")
    public Result<Order> update(@PathVariable Long id, @RequestBody Order order) {
        try {
            if (id == null || id <= 0) {
                return Result.error("订单ID无效");
            }

            // 检查订单是否存在
            Order existingOrder = orderService.findById(id);
            if (existingOrder == null) {
                return Result.error("订单不存在");
            }

            order.setId(id);

            // 如果修改了数量或价格，需要重新计算金额
            Order updated = orderService.save(order);
            return Result.success(updated);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新订单失败: " + e.getMessage());
        }
    }

    /**
     * 更新订单状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        try {
            if (id == null || id <= 0) {
                return Result.error("订单ID无效");
            }

            Integer status = request.get("status");
            if (status == null) {
                return Result.error("状态值不能为空");
            }

            // 校验状态值是否合法
            if (status < 0 || status > 5) {
                return Result.error("无效的订单状态值（0-5）");
            }

            // 检查订单是否存在
            Order existingOrder = orderService.findById(id);
            if (existingOrder == null) {
                return Result.error("订单不存在");
            }

            if (orderService.updateStatus(id, status)) {
                return Result.success(null);
            }
            return Result.error("状态更新失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新状态失败: " + e.getMessage());
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return Result.error("订单ID无效");
            }

            // 检查订单是否存在
            Order existingOrder = orderService.findById(id);
            if (existingOrder == null) {
                return Result.error("订单不存在");
            }

            if (orderService.deleteById(id)) {
                return Result.success(null);
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除订单
     */
    @DeleteMapping
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的订单");
            }

            if (ids.size() > 100) {
                return Result.error("单次删除数量不能超过100条");
            }

            if (orderService.deleteByIds(ids)) {
                return Result.success(null);
            }
            return Result.error("批量删除失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取订单统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", orderService.countByStatus(null));
        stats.put("pending", orderService.countByStatus(0));      // 待付款
        stats.put("paid", orderService.countByStatus(1));          // 已支付
        stats.put("shipping", orderService.countByStatus(2));      // 待发货
        stats.put("shipped", orderService.countByStatus(3));       // 已发货
        stats.put("completed", orderService.countByStatus(4));     // 已完成
        stats.put("cancelled", orderService.countByStatus(5));     // 已取消
        return Result.success(stats);
    }
}