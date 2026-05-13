package com.corporate.asset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 维修记录实体类
 * 用于管理固定资产和车辆资产的维修维护记录
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
@TableName("maintenance_record")
public class MaintenanceRecord {
    
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 维修单号，唯一标识
     */
    private String recordNo;
    
    /**
     * 资产ID，关联固定资产或车辆资产
     */
    private Long assetId;
    
    /**
     * 资产类型
     * FIXED-固定资产，VEHICLE-车辆资产
     */
    private String assetType;
    
    /**
     * 报修人ID，关联用户表
     */
    private Long reportUserId;
    
    /**
     * 报修部门
     */
    private String reportDepartment;
    
    /**
     * 报修日期
     */
    private LocalDate reportDate;
    
    /**
     * 问题描述
     */
    private String problemDesc;
    
    /**
     * 维修类型
     */
    private String maintenanceType;
    
    /**
     * 维修厂商
     */
    private String maintenanceVendor;
    
    /**
     * 维修费用
     */
    private BigDecimal cost;
    
    /**
     * 维修开始日期
     */
    private LocalDate startDate;
    
    /**
     * 维修结束日期
     */
    private LocalDate endDate;
    
    /**
     * 维修状态
     * 待处理、处理中、已完成、已取消
     */
    private String status;
    
    /**
     * 维修结果描述
     */
    private String resultDesc;
    
    /**
     * 质量保证信息
     */
    private String qualityAssurance;
    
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