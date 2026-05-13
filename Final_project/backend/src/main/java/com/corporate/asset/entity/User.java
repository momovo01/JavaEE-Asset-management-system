package com.corporate.asset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 用于管理系统用户信息，包括用户基本信息、权限和状态管理
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
@TableName("user")
public class User {
    
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名，登录账号
     */
    private String username;
    
    /**
     * 密码，加密存储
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
     * 员工工号
     */
    private String employeeId;
    
    /**
     * 所属部门
     */
    private String department;
    
    /**
     * 职位/岗位
     */
    private String position;

    /**
     * 用户角色
     * admin-管理员，user-普通用户
     */
    private String role;

    /**
     * 用户状态
     * 0-待激活，1-正常，2-停用
     */
    private Integer status;

    /**
     * 是否激活
     * 0-否，1-是
     */
    private Integer isActive;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;
    
    /**
     * 最后登录IP地址
     */
    private String lastLoginIp;

    /**
     * 创建人ID，自动填充
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 更新人ID，自动填充
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    /**
     * 创建时间，自动填充
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间，自动填充
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}