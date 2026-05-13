package com.corporate.asset.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 车辆资产实体类
 * 用于管理企业车辆资产信息，包括车辆基本信息、使用状态和维护信息
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Data
@TableName("vehicle_asset")
public class VehicleAsset {
    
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
     * 车牌号码
     */
    private String licensePlate;
    
    /**
     * 车辆类型（如：轿车、SUV、货车等）
     */
    private String vehicleType;
    
    /**
     * 品牌
     */
    private String brand;
    
    /**
     * 型号
     */
    private String model;
    
    /**
     * 颜色
     */
    private String color;
    
    /**
     * 购买日期
     */
    private LocalDate purchaseDate;
    
    /**
     * 购买价格
     */
    private BigDecimal purchasePrice;
    
    /**
     * 当前价值
     */
    private BigDecimal currentValue;
    
    /**
     * 发动机号
     */
    private String engineNumber;
    
    /**
     * 车辆识别码（VIN）
     */
    private String vin;
    
    /**
     * 燃料类型
     * 汽油、柴油、电动、混动、其他
     */
    private String fuelType;
    
    /**
     * 排量（单位：L）
     */
    private String displacement;
    
    /**
     * 行驶里程（单位：公里）
     */
    private BigDecimal mileage;
    
    /**
     * 车辆状态
     * 空闲、使用中、维修中、保养中、报废
     */
    private String status;
    
    /**
     * 使用人ID，关联用户表
     */
    private Long userId;
    
    /**
     * 所属部门
     */
    private String department;
    
    /**
     * 保险到期日期
     */
    private LocalDate insuranceExpiry;
    
    /**
     * 年检到期日期
     */
    private LocalDate annualInspection;
    
    /**
     * 下次保养日期
     */
    private LocalDate nextMaintenanceDate;
    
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