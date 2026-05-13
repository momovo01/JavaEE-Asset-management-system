package com.corporate.asset.controller;

import com.corporate.asset.common.Result;
import com.corporate.asset.entity.AssetBorrowRecord;
import com.corporate.asset.service.AssetBorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资产领用记录控制器
 * 提供资产领用记录的CRUD操作接口，包括列表查询、新增、修改、删除和按ID查询
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/admin/asset-borrow")
public class AssetBorrowRecordController {

    @Autowired
    private AssetBorrowRecordService assetBorrowRecordService;

    /**
     * 获取所有资产领用记录列表
     * 
     * @return 包含所有资产领用记录的Result对象
     */
    @GetMapping("/list")
    public Result<List<AssetBorrowRecord>> list() {
        List<AssetBorrowRecord> list = assetBorrowRecordService.list();
        return Result.success(list);
    }

    /**
     * 新增资产领用记录
     * 
     * @param record 资产领用记录对象
     * @return 操作结果消息
     */
    @PostMapping
    public Result<String> add(@RequestBody AssetBorrowRecord record) {
        assetBorrowRecordService.save(record);
        return Result.success("Added successfully");
    }

    /**
     * 更新资产领用记录
     * 
     * @param record 资产领用记录对象
     * @return 操作结果消息
     */
    @PutMapping
    public Result<String> update(@RequestBody AssetBorrowRecord record) {
        assetBorrowRecordService.updateById(record);
        return Result.success("Updated successfully");
    }

    /**
     * 根据ID删除资产领用记录
     * 
     * @param id 资产领用记录ID
     * @return 操作结果消息
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        assetBorrowRecordService.removeById(id);
        return Result.success("Deleted successfully");
    }

    /**
     * 根据ID获取资产领用记录详情
     * 
     * @param id 资产领用记录ID
     * @return 包含资产领用记录详情的Result对象
     */
    @GetMapping("/{id}")
    public Result<AssetBorrowRecord> getById(@PathVariable Long id) {
        AssetBorrowRecord record = assetBorrowRecordService.getById(id);
        return Result.success(record);
    }
}