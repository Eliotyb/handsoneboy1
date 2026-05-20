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

    @GetMapping
    public Result<Page<Order>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long userId) {
        
        if (userId != null) {
            List<Order> orders = orderService.findByUserId(userId);
            Page<Order> page = new Page<>(pageNum, pageSize);
            page.setRecords(orders);
            page.setTotal(orders.size());
            return Result.success(page);
        }
        
        if (status != null) {
            List<Order> orders = orderService.findByStatus(status);
            Page<Order> page = new Page<>(pageNum, pageSize);
            page.setRecords(orders);
            page.setTotal(orders.size());
            return Result.success(page);
        }
        
        return Result.success(orderService.findAll(pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        Order order = orderService.findById(id);
        if (order != null) {
            return Result.success(order);
        }
        return Result.error("订单不存在");
    }

    @GetMapping("/user/{userId}")
    public Result<List<Order>> userOrders(@PathVariable Long userId) {
        return Result.success(orderService.findByUserId(userId));
    }

    @PostMapping
    public Result<Order> create(@RequestBody Order order) {
        try {
            Order saved = orderService.save(order);
            return Result.success(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Order> update(@PathVariable Long id, @RequestBody Order order) {
        try {
            order.setId(id);
            Order updated = orderService.save(order);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer status = request.get("status");
        if (orderService.updateStatus(id, status)) {
            return Result.success(null);
        }
        return Result.error("状态更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (orderService.deleteById(id)) {
            return Result.success(null);
        }
        return Result.error("删除失败");
    }

    @DeleteMapping
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (orderService.deleteByIds(ids)) {
            return Result.success(null);
        }
        return Result.error("批量删除失败");
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", orderService.countByStatus(null));
        stats.put("pending", orderService.countByStatus(0));
        stats.put("paid", orderService.countByStatus(1));
        stats.put("shipping", orderService.countByStatus(2));
        stats.put("completed", orderService.countByStatus(3));
        stats.put("cancelled", orderService.countByStatus(4));
        return Result.success(stats);
    }
}
