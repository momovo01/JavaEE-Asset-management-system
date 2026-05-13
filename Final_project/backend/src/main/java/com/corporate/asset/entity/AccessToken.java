package com.corporate.asset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 访问令牌实体类
 * 用于管理系统访问令牌的生成、使用和验证
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
@TableName("access_token")
public class AccessToken {
    
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 访问令牌字符串
     */
    private String token;
    
    /**
     * 令牌使用状态
     * 0-未使用，1-已使用
     */
    private Integer isUsed;
    
    /**
     * 管理员ID，关联使用该令牌的管理员
     */
    private Long adminId;
    
    /**
     * 令牌使用时间
     */
    private LocalDateTime usedTime;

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