package com.corporate.asset.dto;

import lombok.Data;

/**
 * 登录请求数据传输对象
 * 用于接收前端传递的用户登录信息
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
public class LoginRequest {
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
}