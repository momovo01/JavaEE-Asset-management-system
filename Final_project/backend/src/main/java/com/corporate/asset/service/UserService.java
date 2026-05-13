package com.corporate.asset.service;

import com.corporate.asset.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户服务接口
 * 继承MyBatis-Plus的IService，提供对User实体的基础CRUD操作和自定义方法
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
public interface UserService extends IService<User> {
    /**
     * 生成下一个员工工号（6位数字，例如：000003）
     * 
     * @return 员工工号字符串
     */
    String generateEmployeeId();
}