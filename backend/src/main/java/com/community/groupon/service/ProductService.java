package com.community.groupon.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.entity.Order;
import com.community.groupon.entity.Product;
import com.community.groupon.mapper.OrderMapper;
import com.community.groupon.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OrderMapper orderMapper;

    public List<Product> findAll() {
        List<Product> products = productMapper.selectList(null);
        products.forEach(this::calculateSales);
        return products;
    }

    public Page<Product> findByPage(int page, int pageSize, String category, String status, String keyword) {
        Page<Product> pageParam = new Page<>(page, pageSize);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();

        if (category != null && !category.isEmpty() && !"全部".equals(category)) {
            wrapper.eq("category", category);
        }
        if (status != null && !status.isEmpty()) {
            if ("active".equals(status) || "上架".equals(status)) {
                wrapper.eq("status", 1);
            } else if ("inactive".equals(status) || "下架".equals(status)) {
                wrapper.eq("status", 0);
            } else {
                wrapper.eq("status", Integer.parseInt(status));
            }
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("name", keyword);
        }

        wrapper.orderByDesc("create_time");
        Page<Product> result = productMapper.selectPage(pageParam, wrapper);
        result.getRecords().forEach(this::calculateSales);
        return result;
    }

    public Product findById(Long id) {
        Product product = productMapper.selectById(id);
        if (product != null) {
            calculateSales(product);
        }
        return product;
    }

    private void calculateSales(Product product) {
        try {
            // 安全检查：如果product_id为null，直接返回0
            if (product.getId() == null) {
                product.setSales(0);
                return;
            }

            QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
            orderWrapper.eq("product_id", product.getId());
            orderWrapper.in("status", 1, 2, 3, 4);
            Long salesCount = orderMapper.selectCount(orderWrapper);
            product.setSales(salesCount != null ? salesCount.intValue() : 0);
        } catch (Exception e) {
            System.err.println("[ProductService] 计算销量失败 productId=" + product.getId() + ": " + e.getMessage());
            product.setSales(0); // 出错时默认为0
        }
    }

    public Product save(Product product) {
        if (product.getId() == null) {
            productMapper.insert(product);
        } else {
            productMapper.updateById(product);
        }
        return product;
    }

    public void deleteById(Long id) {
        productMapper.deleteById(id);
    }
}