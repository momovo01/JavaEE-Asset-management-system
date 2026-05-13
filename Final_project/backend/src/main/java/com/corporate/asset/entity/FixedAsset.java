package com.corporate.asset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 固定资产实体类
 * 用于管理企业固定资产信息，包括资产基本信息、财务信息和使用状态
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
@TableName("fixed_asset")
public class FixedAsset {
    
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资产编号，唯一标识
     */
    private String assetCode;
    
    /**
     * 资产名称
     */
    private String assetName;
    
    /**
     * 分类ID，关联资产分类表
     */
    private Long categoryId;
    
    /**
     * 品牌
     */
    private String brand;
    
    /**
     * 型号
     */
    private String model;
    
    /**
     * 规格参数
     */
    private String specification;
    
    /**
     * 序列号
     */
    private String serialNumber;
    
    /**
     * 采购日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 采购价格
     */
    private BigDecimal purchasePrice;
    
    /**
     * 当前价值
     */
    private BigDecimal currentValue;
    
    /**
     * 供应商
     */
    private String supplier;
    
    /**
     * 资产状态
     * 空闲、使用中、维修中、借用中、报废、丢失
     */
    private String status;
    
    /**
     * 存放位置
     */
    private String location;
    
    /**
     * 使用人ID，关联用户表
     */
    private Long userId;
    
    /**
     * 所属部门
     */
    private String department;
    
    /**
     * 保修期限（月）
     */
    private Integer warrantyPeriod;
    
    /**
     * 保修截止日期
     */
    private LocalDate warrantyEndDate;
    
    /**
     * 折旧方法
     */
    private String depreciationMethod;
    
    /**
     * 折旧率
     */
    private BigDecimal depreciationRate;
    
    /**
     * 备注信息
     */
    private String remark;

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