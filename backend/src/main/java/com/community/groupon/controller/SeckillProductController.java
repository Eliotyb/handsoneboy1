package com.community.groupon.controller;

import com.community.groupon.common.Result;
import com.community.groupon.entity.SeckillProduct;
import com.community.groupon.service.SeckillProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seckill/products")
public class SeckillProductController {

    @Autowired
    private SeckillProductService seckillProductService;

    @GetMapping
    public Result<List<SeckillProduct>> getAllSeckillProducts() {
        return Result.success(seckillProductService.findAll());
    }

    @GetMapping("/activity/{activityId}")
    public Result<List<SeckillProduct>> getProductsByActivityId(@PathVariable Long activityId) {
        return Result.success(seckillProductService.findByActivityId(activityId));
    }

    @GetMapping("/{id}")
    public Result<SeckillProduct> getSeckillProductById(@PathVariable Long id) {
        SeckillProduct seckillProduct = seckillProductService.findById(id);
        if (seckillProduct != null) {
            return Result.success(seckillProduct);
        }
        return Result.error("秒杀商品不存在");
    }

    @PostMapping
    public Result<SeckillProduct> createSeckillProduct(@RequestBody SeckillProduct seckillProduct) {
        return Result.success(seckillProductService.save(seckillProduct));
    }

    @PutMapping("/{id}")
    public Result<SeckillProduct> updateSeckillProduct(@PathVariable Long id, @RequestBody SeckillProduct seckillProduct) {
        seckillProduct.setId(id);
        return Result.success(seckillProductService.save(seckillProduct));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteSeckillProduct(@PathVariable Long id) {
        seckillProductService.deleteById(id);
        return Result.success();
    }
}
