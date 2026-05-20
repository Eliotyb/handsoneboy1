package com.community.groupon.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.entity.SeckillActivity;
import com.community.groupon.entity.SeckillProduct;
import com.community.groupon.mapper.SeckillActivityMapper;
import com.community.groupon.mapper.SeckillProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class SeckillActivityService {

    @Autowired
    private SeckillActivityMapper seckillActivityMapper;

    @Autowired
    private SeckillProductMapper seckillProductMapper;

    public Page<SeckillActivity> findAll(Integer pageNum, Integer pageSize) {
        Page<SeckillActivity> page = new Page<>(pageNum, pageSize);
        QueryWrapper<SeckillActivity> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        return seckillActivityMapper.selectPage(page, queryWrapper);
    }

    public List<SeckillActivity> findActive() {
        Date now = new Date();
        QueryWrapper<SeckillActivity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.le("start_time", now);
        queryWrapper.ge("end_time", now);
        queryWrapper.orderByAsc("start_time");
        List<SeckillActivity> activities = seckillActivityMapper.selectList(queryWrapper);
        
        for (SeckillActivity activity : activities) {
            List<SeckillProduct> products = seckillProductMapper.findByActivityId(activity.getId());
            activity.setSeckillProducts(products);
        }
        
        return activities;
    }

    public List<SeckillActivity> findByStatus(Integer status) {
        QueryWrapper<SeckillActivity> queryWrapper = new QueryWrapper<>();
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("start_time");
        return seckillActivityMapper.selectList(queryWrapper);
    }

    public SeckillActivity findById(Long id) {
        SeckillActivity activity = seckillActivityMapper.selectById(id);
        if (activity != null) {
            List<SeckillProduct> products = seckillProductMapper.findByActivityId(activity.getId());
            activity.setSeckillProducts(products);
        }
        return activity;
    }

    @Transactional
    public SeckillActivity save(SeckillActivity activity) {
        if (activity.getId() == null) {
            if (activity.getCreateTime() == null) {
                activity.setCreateTime(new Date());
            }
            seckillActivityMapper.insert(activity);
            
            System.out.println("[SeckillActivity] 新活动已创建: " + activity.getName()
                + ", 开始时间: " + activity.getStartTime()
                + ", 结束时间: " + activity.getEndTime());
        } else {
            activity.setUpdateTime(new Date());
            seckillActivityMapper.updateById(activity);
            System.out.println("[SeckillActivity] 活动已更新: id=" + activity.getId());
        }
        return activity;
    }

    public boolean updateStatus(Long id, Integer status) {
        SeckillActivity activity = new SeckillActivity();
        activity.setId(id);
        activity.setStatus(status);
        activity.setUpdateTime(new Date());
        int rows = seckillActivityMapper.updateById(activity);
        System.out.println("[SeckillActivity] 状态更新: id=" + id + ", status=" + status);
        return rows > 0;
    }

    @Transactional
    public boolean deleteById(Long id) {
        // 先删除关联的商品
        seckillProductMapper.deleteByActivityId(id);
        int rows = seckillActivityMapper.deleteById(id);
        System.out.println("[SeckillActivity] 活动已删除: id=" + id);
        return rows > 0;
    }

    @Transactional
    public boolean deleteByIds(List<Long> ids) {
        for (Long id : ids) {
            seckillProductMapper.deleteByActivityId(id);
        }
        int rows = seckillActivityMapper.deleteBatchIds(ids);
        System.out.println("[SeckillActivity] 批量删除: " + ids.size() + "条");
        return rows > 0;
    }

    public long countByStatus(Integer status) {
        QueryWrapper<SeckillActivity> queryWrapper = new QueryWrapper<>();
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        return seckillActivityMapper.selectCount(queryWrapper);
    }

    public void addProduct(Long activityId, SeckillProduct product) {
        product.setActivityId(activityId);
        if (product.getSoldCount() == null) {
            product.setSoldCount(0);
        }
        seckillProductMapper.insert(product);
        System.out.println("[SeckillActivity] 已添加商品: activityId=" + activityId 
            + ", productId=" + product.getProductId()
            + ", price=" + product.getSeckillPrice());
    }

    public boolean removeProduct(Long productId) {
        int rows = seckillProductMapper.deleteById(productId);
        return rows > 0;
    }
}
