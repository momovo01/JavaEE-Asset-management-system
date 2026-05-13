package com.corporate.asset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 资产分类实体类
 * 用于管理资产分类体系，支持多级分类结构
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
@TableName("asset_category")
public class AssetCategory {
    
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分类编码，唯一标识
     */
    private String categoryCode;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 父级分类ID，0表示根分类
     */
    private Long parentId;
    
    /**
     * 是否为系统内置分类
     * 0-否，1-是
     */
    private Integer isSystem;
    
    /**
     * 分类描述
     */
    private String description;
    
    /**
     * 排序序号，数值越小排序越靠前
     */
    private Integer sortOrder;

    /**
     * 创建人ID，自动填充
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 更新人ID，自动填充
     * 注意：数据库字段为update_by，与其他表的updated_by不一致，保持原样
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;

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