package com.corporate.asset.controller;

import com.corporate.asset.common.Result;
import com.corporate.asset.entity.User;
import com.corporate.asset.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户管理控制器
 * 提供用户管理相关接口，包括用户列表查询、新增用户、删除用户和状态更新功能
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/admin/user")
public class UserManagementController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 获取所有用户列表
     * 返回用户列表时隐藏密码信息
     * 
     * @return 包含所有用户信息的Result对象（密码已隐藏）
     */
    @GetMapping("/list")
    public Result<List<User>> list() {
        List<User> list = userService.list();
        // 遍历列表，隐藏密码信息
        list.forEach(u -> u.setPassword(null));
        return Result.success(list);
    }

    /**
     * 新增用户（仅限普通用户）
     * 管理员通过后台添加用户，自动激活状态
     * 
     * @param user 用户信息对象
     * @return 操作结果消息
     */
    @PostMapping("/add")
    public Result<String> addUser(@RequestBody User user) {
        // 检查用户名是否已存在
        long count = userService.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        if (count > 0) {
            return Result.error("用户名已存在！");
        }

        // 设置用户信息
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("user"); // 只能添加普通用户
        user.setStatus(1); // 管理员添加的用户自动激活
        user.setIsActive(1);
        user.setEmployeeId(userService.generateEmployeeId()); // 自动生成工号
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        boolean saved = userService.save(user);
        if (saved) {
            return Result.success("用户添加成功！");
        } else {
            return Result.error("用户添加失败！");
        }
    }

    /**
     * 删除用户
     * 只能删除普通用户，不能删除管理员
     * 
     * @param id 用户ID
     * @param adminId 执行操作的管理员ID
     * @return 操作结果消息
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id, @RequestParam Long adminId) {
        // 检查用户是否存在
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在！");
        }

        // 检查是否为管理员，不能删除管理员
        if ("admin".equals(user.getRole())) {
            return Result.error("不能删除管理员用户！");
        }

        // 执行删除操作
        boolean deleted = userService.removeById(id);
        if (deleted) {
            return Result.success("用户删除成功！");
        } else {
            return Result.error("用户删除失败！");
        }
    }

    /**
     * 更新用户状态
     * 支持更新用户状态为待审批、正常、停用
     * 
     * @param id 用户ID
     * @param status 目标状态：0-待审批，1-正常，2-停用
     * @param adminId 执行操作的管理员ID
     * @return 操作结果消息
     */
    @PutMapping("/status/{id}")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status, @RequestParam Long adminId) {
        // 验证状态值有效性
        if (status < 0 || status > 2) {
            return Result.error("Invalid status value");
        }

        // 更新用户状态和激活状态
        boolean updated = userService.update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, id)
                .set(User::getStatus, status)
                .set(User::getUpdatedBy, adminId)
                .set(User::getIsActive, status == 1 ? 1 : 0)
        );

        if (updated) {
            return Result.success("User status updated successfully");
        } else {
            return Result.error("User not found or update failed");
        }
    }

    /**
     * 更新用户信息
     * 支持更新用户基本信息，包括用户名、真实姓名、邮箱、手机号、部门、职位
     * 
     * @param id 用户ID
     * @param user 用户信息对象
     * @param adminId 执行操作的管理员ID
     * @return 操作结果消息
     */
    @PutMapping("/{id}")
    public Result<String> updateUser(@PathVariable Long id, @RequestBody User user, @RequestParam Long adminId) {
        // 检查用户是否存在
        User existingUser = userService.getById(id);
        if (existingUser == null) {
            return Result.error("用户不存在！");
        }

        // 检查用户名是否已被其他用户使用（排除当前用户）
        if (user.getUsername() != null && !user.getUsername().equals(existingUser.getUsername())) {
            long count = userService.count(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, user.getUsername())
                    .ne(User::getId, id));
            if (count > 0) {
                return Result.error("用户名已被其他用户使用！");
            }
        }

        // 更新用户信息
        boolean updated = userService.update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, id)
                .set(user.getUsername() != null, User::getUsername, user.getUsername())
                .set(user.getRealName() != null, User::getRealName, user.getRealName())
                .set(user.getEmail() != null, User::getEmail, user.getEmail())
                .set(user.getPhone() != null, User::getPhone, user.getPhone())
                .set(user.getDepartment() != null, User::getDepartment, user.getDepartment())
                .set(user.getPosition() != null, User::getPosition, user.getPosition())
                .set(User::getUpdatedBy, adminId)
                .set(User::getUpdateTime, LocalDateTime.now())
        );

        if (updated) {
            return Result.success("用户信息更新成功！");
        } else {
            return Result.error("用户信息更新失败！");
        }
    }

    /**
     * 重置用户密码
     * 将用户密码重置为默认密码"123456"
     * 
     * @param id 用户ID
     * @param adminId 执行操作的管理员ID
     * @return 操作结果消息
     */
    @PutMapping("/{id}/reset-password")
    public Result<String> resetPassword(@PathVariable Long id, @RequestParam Long adminId) {
        // 检查用户是否存在
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在！");
        }

        // 重置密码为"123456"
        boolean updated = userService.update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, id)
                .set(User::getPassword, passwordEncoder.encode("123456"))
                .set(User::getUpdatedBy, adminId)
                .set(User::getUpdateTime, LocalDateTime.now())
        );

        if (updated) {
            return Result.success("密码重置成功！");
        } else {
            return Result.error("密码重置失败！");
        }
    }

    /**
     * 普通用户修改个人信息
     * 支持用户修改自己的基本信息，包括真实姓名、邮箱、手机号、部门、职位和密码
     * 
     * @param user 用户信息对象
     * @return 操作结果消息
     */
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestBody User user) {
        // 从请求中获取当前用户ID（通过认证信息）
        // 这里需要从安全上下文中获取当前登录用户ID
        // 暂时使用user对象中的ID，实际项目中应该从安全上下文获取
        
        if (user.getId() == null) {
            return Result.error("用户ID不能为空！");
        }

        // 检查用户是否存在
        User existingUser = userService.getById(user.getId());
        if (existingUser == null) {
            return Result.error("用户不存在！");
        }

        // 检查用户名是否已被其他用户使用（排除当前用户）
        if (user.getUsername() != null && !user.getUsername().equals(existingUser.getUsername())) {
            long count = userService.count(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, user.getUsername())
                    .ne(User::getId, user.getId()));
            if (count > 0) {
                return Result.error("用户名已被其他用户使用！");
            }
        }

        // 构建更新条件
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<User>()
                .eq(User::getId, user.getId())
                .set(user.getUsername() != null, User::getUsername, user.getUsername())
                .set(user.getRealName() != null, User::getRealName, user.getRealName())
                .set(user.getEmail() != null, User::getEmail, user.getEmail())
                .set(user.getPhone() != null, User::getPhone, user.getPhone())
                .set(user.getDepartment() != null, User::getDepartment, user.getDepartment())
                .set(user.getPosition() != null, User::getPosition, user.getPosition())
                .set(User::getUpdateTime, LocalDateTime.now());

        // 如果提供了新密码，则更新密码
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            updateWrapper.set(User::getPassword, passwordEncoder.encode(user.getPassword()));
        }

        boolean updated = userService.update(updateWrapper);

        if (updated) {
            return Result.success("个人信息更新成功！");
        } else {
            return Result.error("个人信息更新失败！");
        }
    }
}