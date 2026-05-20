package com.community.groupon.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.entity.User;
import com.community.groupon.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public Page<User> findAll(Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(page, queryWrapper);
    }

    public List<User> findAllList() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectList(queryWrapper);
    }

    public User findById(Long id) {
        return userMapper.selectById(id);
    }

    public User findByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return userMapper.selectOne(queryWrapper);
    }

    public List<User> findByRole(Integer role) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (role != null) {
            queryWrapper.eq("role", role);
        }
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectList(queryWrapper);
    }

    public User save(User user) {
        if (user.getId() == null) {
            if (user.getCreateTime() == null) {
                user.setCreateTime(new Date());
            }
            
            // 默认角色为普通用户
            if (user.getRole() == null) {
                user.setRole(0);
            }
            
            // 密码加密（简单MD5，实际项目应使用BCrypt）
            if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
                // 这里可以添加密码加密逻辑
            }
            
            userMapper.insert(user);
            
            System.out.println("[UserService] 新用户已创建: " + user.getUsername()
                + ", name=" + user.getName()
                + ", role=" + user.getRole());
        } else {
            user.setUpdateTime(new Date());
            userMapper.updateById(user);
            System.out.println("[UserService] 用户已更新: id=" + user.getId());
        }
        
        return user;
    }

    public boolean updateRole(Long id, Integer role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setUpdateTime(new Date());
        int rows = userMapper.updateById(user);
        System.out.println("[UserService] 用户角色更新: id=" + id + ", role=" + role);
        return rows > 0;
    }

    public boolean deleteById(Long id) {
        int rows = userMapper.deleteById(id);
        System.out.println("[UserService] 用户已删除: id=" + id);
        return rows > 0;
    }

    public boolean deleteByIds(List<Long> ids) {
        int rows = userMapper.deleteBatchIds(ids);
        System.out.println("[UserService] 批量删除用户: " + ids.size() + "条");
        return rows > 0;
    }

    public long countByRole(Integer role) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (role != null) {
            queryWrapper.eq("role", role);
        }
        return userMapper.selectCount(queryWrapper);
    }

    public long countAll() {
        return userMapper.selectCount(null);
    }

    public boolean existsByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return userMapper.selectCount(queryWrapper) > 0;
    }
}
