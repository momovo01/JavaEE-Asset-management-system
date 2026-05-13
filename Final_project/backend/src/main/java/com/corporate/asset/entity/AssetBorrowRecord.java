package com.corporate.asset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 资产领用记录实体类
 * 用于管理固定资产和车辆资产的领用、归还和审批流程
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
@TableName("asset_borrow_record")
public class AssetBorrowRecord {
    
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 领用单号，唯一标识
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
     * 领用人ID，关联用户表
     */
    private Long borrowUserId;
    
    /**
     * 领用部门
     */
    private String borrowDepartment;
    
    /**
     * 领用日期
     */
    private LocalDate borrowDate;
    
    /**
     * 预计归还日期
     */
    private LocalDate expectedReturnDate;
    
    /**
     * 实际归还日期
     */
    private LocalDate actualReturnDate;
    
    /**
     * 领用用途
     */
    private String purpose;
    
    /**
     * 审批状态
     * 审批中、已批准、已拒绝、使用中、已归还、超期未还
     */
    private String status;
    
    /**
     * 审批人ID，关联用户表
     */
    private Long approverId;
    
    /**
     * 审批意见
     */
    private String approvalOpinion;
    
    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;
    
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