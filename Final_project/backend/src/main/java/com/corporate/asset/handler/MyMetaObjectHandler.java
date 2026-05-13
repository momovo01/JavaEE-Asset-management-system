package com.corporate.asset.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus元对象处理器
 * 实现自动填充功能，用于在数据库操作时自动设置创建时间和更新时间
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入操作时的自动填充处理
     * 当执行INSERT操作时，自动设置createTime和updateTime字段
     * 
     * @param metaObject 元对象，包含实体类的字段信息
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        // 如果createTime字段为空，则设置为当前时间
        if (getFieldValByName("createTime", metaObject) == null) {
            setFieldValByName("createTime", now, metaObject);
        }
        // 如果updateTime字段为空，则设置为当前时间
        if (getFieldValByName("updateTime", metaObject) == null) {
            setFieldValByName("updateTime", now, metaObject);
        }
    }

    /**
     * 更新操作时的自动填充处理
     * 当执行UPDATE操作时，自动更新updateTime字段为当前时间
     * 
     * @param metaObject 元对象，包含实体类的字段信息
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        setFieldValByName("updateTime", LocalDateTime.now(), metaObject);
    }
}