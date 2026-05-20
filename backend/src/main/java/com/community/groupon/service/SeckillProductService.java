package com.community.groupon.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.community.groupon.entity.SeckillProduct;
import com.community.groupon.mapper.SeckillProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeckillProductService {

    @Autowired
    private SeckillProductMapper seckillProductMapper;

    public List<SeckillProduct> findByActivityId(Long activityId) {
        QueryWrapper<SeckillProduct> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId);
        return seckillProductMapper.selectList(queryWrapper);
    }

    public List<SeckillProduct> findAll() {
        return seckillProductMapper.selectList(null);
    }

    public SeckillProduct findById(Long id) {
        return seckillProductMapper.selectById(id);
    }

    public SeckillProduct save(SeckillProduct seckillProduct) {
        if (seckillProduct.getId() == null) {
            seckillProductMapper.insert(seckillProduct);
        } else {
            seckillProductMapper.updateById(seckillProduct);
        }
        return seckillProduct;
    }

    public void deleteById(Long id) {
        seckillProductMapper.deleteById(id);
    }

    public void updateSoldCount(Long id, Integer soldCount) {
        SeckillProduct product = new SeckillProduct();
        product.setId(id);
        product.setSoldCount(soldCount);
        seckillProductMapper.updateById(product);
    }
}