package com.corporate.asset.dto;

import lombok.Data;

/**
 * 注册请求数据传输对象
 * 用于接收前端传递的用户注册信息
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
public class RegisterRequest {
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 邮箱地址
     */
    private String email;
    
    /**
     * 手机号码
     */
    private String phone;
    
    /**
     * 所属部门
     */
    private String department;
    
    /**
     * 用户角色：'admin' 或 'user'
     */
    private String role; // 'admin' or 'user'
    
    /**
     * 管理员注册令牌（仅管理员注册时需要）
     */
    private String adminToken; // Admin registration token
}