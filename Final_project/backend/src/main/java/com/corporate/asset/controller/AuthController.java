package com.corporate.asset.controller;

import com.corporate.asset.common.Result;
import com.corporate.asset.dto.LoginRequest;
import com.corporate.asset.dto.RegisterRequest;
import com.corporate.asset.entity.AccessToken;
import com.corporate.asset.entity.User;
import com.corporate.asset.service.AccessTokenService;
import com.corporate.asset.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 认证控制器
 * 提供用户登录、注册等认证相关功能的接口
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/public/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AccessTokenService accessTokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户登录接口
     * 
     * @param req 登录请求对象，包含用户名和密码
     * @return 登录成功返回用户信息，失败返回错误信息
     */
    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginRequest req) {
        // 根据用户名查询用户
        User user = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername()));
        
        // 用户不存在检查
        if (user == null) {
            return Result.error("用户名不存在！");
        }
        
        // 密码验证
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            return Result.error("密码错误！");
        }

        // 用户状态检查
        if (user.getStatus() != 1) {
            if (user.getStatus() == 0) {
                return Result.error("待审批账户！");
            } else {
                return Result.error("账户暂停使用！");
            }
        }

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userService.updateById(user);

        // 不返回密码信息
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 用户注册接口
     * 支持普通用户和管理员注册，管理员注册需要验证token
     * 
     * @param req 注册请求对象，包含用户信息和注册类型
     * @return 注册结果消息
     */
    @PostMapping("/register")
    @Transactional(rollbackFor = Exception.class)
    public Result<String> register(@RequestBody RegisterRequest req) {
        // 检查用户名是否已存在
        long count = userService.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername()));
        if (count > 0) {
            return Result.error("用户名已存在！");
        }

        // 管理员注册逻辑：需要验证token
        AccessToken token = null;
        if ("admin".equals(req.getRole())) {
             if (req.getAdminToken() == null || req.getAdminToken().trim().isEmpty()) {
                 return Result.error("管理员注册需要令牌！");
             }
             // 验证token是否有效且未使用
             token = accessTokenService.getOne(new LambdaQueryWrapper<AccessToken>()
                     .eq(AccessToken::getToken, req.getAdminToken())
                     .eq(AccessToken::getIsUsed, 0));
             
             if (token == null) {
                 return Result.error("无效或已使用的管理令牌！");
             }
        }

        // 创建新用户
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRealName(req.getRealName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setDepartment(req.getDepartment());
        user.setRole(req.getRole());
        
        // 设置用户状态：管理员自动激活，普通用户待审批
        if ("admin".equals(req.getRole())) {
             user.setStatus(1); // 管理员自动激活
             user.setIsActive(1);
        } else {
             user.setStatus(0); // 普通用户待审批
             user.setIsActive(0);
        }
        
        // 自动生成员工工号
        user.setEmployeeId(userService.generateEmployeeId());

        userService.save(user);

        // 如果是管理员注册，更新token使用状态
        if (token != null) {
            token.setIsUsed(1);
            token.setAdminId(user.getId());
            token.setUsedTime(LocalDateTime.now());
            accessTokenService.updateById(token);
        }

        return Result.success("注册成功！");
    }
}