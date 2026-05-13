package com.corporate.asset.service.impl;

import com.corporate.asset.entity.User;
import com.corporate.asset.mapper.UserMapper;
import com.corporate.asset.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 * 继承MyBatis-Plus的ServiceImpl，实现UserService接口
 * 提供对User实体的具体业务逻辑实现，包括员工工号生成功能
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 生成下一个员工工号（6位数字，例如：000003）
     * 使用同步方法确保在多线程环境下的唯一性
     * 查询当前最大ID，加1后格式化为6位数字字符串
     * 
     * @return 员工工号字符串
     */
    @Override
    public synchronized String generateEmployeeId() {
        // Find the max id
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("max(id) as id");
        
        User result = this.baseMapper.selectOne(queryWrapper);
        Long maxId = result != null ? result.getId() : 0L;
        
        // Next ID
        long nextId = (maxId == null ? 0 : maxId) + 1;
        
        // Format to 6 digits with leading zeros
        return String.format("%06d", nextId);
    }
}