package com.corporate.asset.controller;

import com.corporate.asset.common.Result;
import com.corporate.asset.entity.VehicleAsset;
import com.corporate.asset.service.VehicleAssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车辆资产控制器
 * 提供车辆资产的CRUD操作接口，包括列表查询、新增、修改、删除和按ID查询
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/admin/vehicle-asset")
public class VehicleAssetController {

    @Autowired
    private VehicleAssetService vehicleAssetService;

    /**
     * 获取所有车辆资产列表
     * 
     * @return 包含所有车辆资产的Result对象
     */
    @GetMapping("/list")
    public Result<List<VehicleAsset>> list() {
        List<VehicleAsset> list = vehicleAssetService.list();
        return Result.success(list);
    }

    /**
     * 新增车辆资产
     * 
     * @param vehicleAsset 车辆资产对象
     * @return 操作结果消息
     */
    @PostMapping
    public Result<String> add(@RequestBody VehicleAsset vehicleAsset) {
        vehicleAssetService.save(vehicleAsset);
        return Result.success("Added successfully");
    }

    /**
     * 更新车辆资产
     * 
     * @param vehicleAsset 车辆资产对象
     * @return 操作结果消息
     */
    @PutMapping
    public Result<String> update(@RequestBody VehicleAsset vehicleAsset) {
        vehicleAssetService.updateById(vehicleAsset);
        return Result.success("Updated successfully");
    }

    /**
     * 根据ID删除车辆资产
     * 
     * @param id 车辆资产ID
     * @return 操作结果消息
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        vehicleAssetService.removeById(id);
        return Result.success("Deleted successfully");
    }

    /**
     * 根据ID获取车辆资产详情
     * 
     * @param id 车辆资产ID
     * @return 包含车辆资产详情的Result对象
     */
    @GetMapping("/{id}")
    public Result<VehicleAsset> getById(@PathVariable Long id) {
        VehicleAsset vehicleAsset = vehicleAssetService.getById(id);
        return Result.success(vehicleAsset);
    }
}