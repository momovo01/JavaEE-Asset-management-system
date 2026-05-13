package com.corporate.asset.mapper;

import com.corporate.asset.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户映射器接口
 * 继承MyBatis-Plus的BaseMapper，提供对user表的CRUD操作
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 继承BaseMapper提供的所有基础方法，无需额外定义
}