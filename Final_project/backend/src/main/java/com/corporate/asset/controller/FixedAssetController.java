package com.corporate.asset.controller;

import com.corporate.asset.common.Result;
import com.corporate.asset.entity.FixedAsset;
import com.corporate.asset.service.FixedAssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 固定资产控制器
 * 提供固定资产的CRUD操作接口，包括列表查询、新增、修改、删除和按ID查询
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/admin/fixed-asset")
public class FixedAssetController {

    @Autowired
    private FixedAssetService fixedAssetService;

    /**
     * 获取所有固定资产列表
     * 
     * @return 包含所有固定资产的Result对象
     */
    @GetMapping("/list")
    public Result<List<FixedAsset>> list() {
        List<FixedAsset> list = fixedAssetService.list();
        return Result.success(list);
    }

    /**
     * 新增固定资产
     * 
     * @param fixedAsset 固定资产对象
     * @return 操作结果消息
     */
    @PostMapping
    public Result<String> add(@RequestBody FixedAsset fixedAsset) {
        fixedAssetService.save(fixedAsset);
        return Result.success("Added successfully");
    }

    /**
     * 更新固定资产
     * 
     * @param fixedAsset 固定资产对象
     * @return 操作结果消息
     */
    @PutMapping
    public Result<String> update(@RequestBody FixedAsset fixedAsset) {
        fixedAssetService.updateById(fixedAsset);
        return Result.success("Updated successfully");
    }

    /**
     * 根据ID删除固定资产
     * 
     * @param id 固定资产ID
     * @return 操作结果消息
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        fixedAssetService.removeById(id);
        return Result.success("Deleted successfully");
    }

    /**
     * 根据ID获取固定资产详情
     * 
     * @param id 固定资产ID
     * @return 包含固定资产详情的Result对象
     */
    @GetMapping("/{id}")
    public Result<FixedAsset> getById(@PathVariable Long id) {
        FixedAsset fixedAsset = fixedAssetService.getById(id);
        return Result.success(fixedAsset);
    }
}