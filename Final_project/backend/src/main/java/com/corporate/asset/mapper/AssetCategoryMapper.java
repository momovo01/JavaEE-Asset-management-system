package com.corporate.asset.mapper;

import com.corporate.asset.entity.AssetCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资产分类映射器接口
 * 继承MyBatis-Plus的BaseMapper，提供对asset_category表的CRUD操作
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Mapper
public interface AssetCategoryMapper extends BaseMapper<AssetCategory> {
    // 继承BaseMapper提供的所有基础方法，无需额外定义
}