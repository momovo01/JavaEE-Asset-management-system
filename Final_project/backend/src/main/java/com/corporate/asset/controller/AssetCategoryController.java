package com.corporate.asset.controller;

import com.corporate.asset.common.Result;
import com.corporate.asset.entity.AssetCategory;
import com.corporate.asset.service.AssetCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资产分类控制器
 * 提供资产分类的CRUD操作接口，包括列表查询、新增、修改、删除和按ID查询
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/admin/asset-category")
public class AssetCategoryController {

    @Autowired
    private AssetCategoryService assetCategoryService;

    /**
     * 获取所有资产分类列表
     * 
     * @return 包含所有资产分类的Result对象
     */
    @GetMapping("/list")
    public Result<List<AssetCategory>> list() {
        List<AssetCategory> list = assetCategoryService.list();
        return Result.success(list);
    }

    /**
     * 新增资产分类
     * 
     * @param assetCategory 资产分类对象
     * @return 操作结果消息
     */
    @PostMapping
    public Result<String> add(@RequestBody AssetCategory assetCategory) {
        assetCategoryService.save(assetCategory);
        return Result.success("Added successfully");
    }

    /**
     * 更新资产分类
     * 
     * @param assetCategory 资产分类对象
     * @return 操作结果消息
     */
    @PutMapping
    public Result<String> update(@RequestBody AssetCategory assetCategory) {
        assetCategoryService.updateById(assetCategory);
        return Result.success("Updated successfully");
    }

    /**
     * 根据ID删除资产分类
     * 
     * @param id 资产分类ID
     * @return 操作结果消息
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        assetCategoryService.removeById(id);
        return Result.success("Deleted successfully");
    }

    /**
     * 根据ID获取资产分类详情
     * 
     * @param id 资产分类ID
     * @return 包含资产分类详情的Result对象
     */
    @GetMapping("/{id}")
    public Result<AssetCategory> getById(@PathVariable Long id) {
        AssetCategory assetCategory = assetCategoryService.getById(id);
        return Result.success(assetCategory);
    }
}