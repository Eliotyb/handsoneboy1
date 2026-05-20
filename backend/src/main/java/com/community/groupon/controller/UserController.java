package com.community.groupon.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.groupon.common.Result;
import com.community.groupon.entity.User;
import com.community.groupon.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<Page<User>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) String keyword) {
        
        if (role != null || keyword != null && !keyword.isEmpty()) {
            List<User> users;
            
            if (keyword != null && !keyword.isEmpty()) {
                // 搜索功能：按用户名或姓名搜索
                users = userService.findAllList().stream()
                    .filter(u -> (u.getUsername() != null && u.getUsername().contains(keyword)) ||
                               (u.getName() != null && u.getName().contains(keyword)))
                    .collect(Collectors.toList());
                
                // 如果指定了角色，再过滤一次
                if (role != null) {
                    users = users.stream()
                        .filter(u -> role.equals(u.getRole()))
                        .collect(Collectors.toList());
                }
            } else {
                users = userService.findByRole(role);
            }
            
            Page<User> page = new Page<>(pageNum, pageSize);
            page.setRecords(users);
            page.setTotal(users.size());
            return Result.success(page);
        }
        
        return Result.success(userService.findAll(pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<User> detail(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @GetMapping("/username/{username}")
    public Result<User> byUsername(@PathVariable String username) {
        User user = userService.findByUsername(username);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestParam Long userId) {
        User user = userService.findById(userId);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户不存在");
    }

    @PostMapping
    public Result<User> create(@RequestBody User user) {
        try {
            // 检查用户名是否已存在
            if (userService.existsByUsername(user.getUsername())) {
                return Result.error("用户名已存在");
            }
            
            User saved = userService.save(user);
            return Result.success(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @RequestBody User user) {
        try {
            user.setId(id);
            User updated = userService.save(user);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/role")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer role = request.get("role");
        if (userService.updateRole(id, role)) {
            return Result.success(null);
        }
        return Result.error("角色更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (userService.deleteById(id)) {
            return Result.success(null);
        }
        return Result.error("删除失败");
    }

    @DeleteMapping
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        if (userService.deleteByIds(ids)) {
            return Result.success(null);
        }
        return Result.error("批量删除失败");
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("total", userService.countAll());
        stats.put("admin", userService.countByRole(1));
        stats.put("user", userService.countByRole(0));
        
        // 本月新注册用户（简化版）
        long thisMonthUsers = userService.findAllList().stream()
            .filter(u -> u.getCreateTime() != null)
            .filter(u -> {
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTime(u.getCreateTime());
                int userMonth = cal.get(java.util.Calendar.MONTH);
                int currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH);
                return userMonth == currentMonth;
            })
            .count();
        stats.put("newThisMonth", thisMonthUsers);
        
        return Result.success(stats);
    }

    @PostMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        boolean exists = userService.existsByUsername(username);
        return Result.success(!exists);
    }
}
