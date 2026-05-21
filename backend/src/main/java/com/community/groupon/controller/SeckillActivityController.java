package com.community.groupon.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.common.Result;
import com.community.groupon.entity.SeckillActivity;
import com.community.groupon.entity.SeckillProduct;
import com.community.groupon.service.SeckillActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seckill/activities")
public class SeckillActivityController {

    @Autowired
    private SeckillActivityService seckillActivityService;

    @GetMapping
    public Result<Page<SeckillActivity>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {

        if (status != null) {
            List<SeckillActivity> activities = seckillActivityService.findByStatus(status);
            Page<SeckillActivity> pageObj = new Page<>(page, pageSize);
            pageObj.setRecords(activities);
            pageObj.setTotal(activities.size());
            return Result.success(pageObj);
        }

        return Result.success(seckillActivityService.findAll(page, pageSize));
    }

    @GetMapping("/active")
    public Result<List<SeckillActivity>> active() {
        return Result.success(seckillActivityService.findActive());
    }

    @GetMapping("/{id}")
    public Result<SeckillActivity> detail(@PathVariable Long id) {
        SeckillActivity activity = seckillActivityService.findById(id);
        if (activity != null) {
            return Result.success(activity);
        }
        return Result.error("活动不存在");
    }

    @PostMapping
    public Result<SeckillActivity> create(@RequestBody SeckillActivity activity) {
        try {
            SeckillActivity saved = seckillActivityService.save(activity);
            return Result.success(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<SeckillActivity> update(@PathVariable Long id, @RequestBody SeckillActivity activity) {
        try {
            activity.setId(id);
            SeckillActivity updated = seckillActivityService.save(activity);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer status = request.get("status");
        if (seckillActivityService.updateStatus(id, status)) {
            return Result.success(null);
        }
        return Result.error("状态更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (seckillActivityService.deleteById(id)) {
            return Result.success(null);
        }
        return Result.error("删除失败");
    }

    @DeleteMapping
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (seckillActivityService.deleteByIds(ids)) {
            return Result.success(null);
        }
        return Result.error("批量删除失败");
    }

    @PostMapping("/batch-delete")
    public Result<Void> batchDeletePost(@RequestBody Map<String, List<Long>> request) {
        List<Long> ids = request.get("ids");
        if (ids != null && seckillActivityService.deleteByIds(ids)) {
            return Result.success(null);
        }
        return Result.error("批量删除失败");
    }

    @PostMapping("/{id}/products")
    public Result<Void> addProduct(@PathVariable Long id, @RequestBody SeckillProduct product) {
        try {
            seckillActivityService.addProduct(id, product);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error("添加失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/products/{productId}")
    public Result<Void> removeProduct(@PathVariable Long productId) {
        if (seckillActivityService.removeProduct(productId)) {
            return Result.success(null);
        }
        return Result.error("移除失败");
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", seckillActivityService.countByStatus(null));
        stats.put("active", seckillActivityService.countByStatus(1));
        stats.put("inactive", seckillActivityService.countByStatus(0));
        return Result.success(stats);
    }
}
