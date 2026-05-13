package com.corporate.asset.controller;

import com.corporate.asset.common.Result;
import com.corporate.asset.entity.MaintenanceRecord;
import com.corporate.asset.service.MaintenanceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 维修记录控制器
 * 提供维修记录的CRUD操作接口，包括列表查询、新增、修改、删除和按ID查询
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/admin/maintenance-record")
public class MaintenanceRecordController {

    @Autowired
    private MaintenanceRecordService maintenanceRecordService;

    /**
     * 获取所有维修记录列表
     * 
     * @return 包含所有维修记录的Result对象
     */
    @GetMapping("/list")
    public Result<List<MaintenanceRecord>> list() {
        List<MaintenanceRecord> list = maintenanceRecordService.list();
        return Result.success(list);
    }

    /**
     * 新增维修记录
     * 
     * @param record 维修记录对象
     * @return 操作结果消息
     */
    @PostMapping
    public Result<String> add(@RequestBody MaintenanceRecord record) {
        maintenanceRecordService.save(record);
        return Result.success("Added successfully");
    }

    /**
     * 更新维修记录
     * 
     * @param record 维修记录对象
     * @return 操作结果消息
     */
    @PutMapping
    public Result<String> update(@RequestBody MaintenanceRecord record) {
        maintenanceRecordService.updateById(record);
        return Result.success("Updated successfully");
    }

    /**
     * 根据ID删除维修记录
     * 
     * @param id 维修记录ID
     * @return 操作结果消息
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        maintenanceRecordService.removeById(id);
        return Result.success("Deleted successfully");
    }

    /**
     * 根据ID获取维修记录详情
     * 
     * @param id 维修记录ID
     * @return 包含维修记录详情的Result对象
     */
    @GetMapping("/{id}")
    public Result<MaintenanceRecord> getById(@PathVariable Long id) {
        MaintenanceRecord record = maintenanceRecordService.getById(id);
        return Result.success(record);
    }
}