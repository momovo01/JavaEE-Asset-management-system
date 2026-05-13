package com.corporate.asset.service.impl;

import com.corporate.asset.entity.AccessToken;
import com.corporate.asset.mapper.AccessTokenMapper;
import com.corporate.asset.service.AccessTokenService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 访问令牌服务实现类
 * 继承MyBatis-Plus的ServiceImpl，实现AccessTokenService接口
 * 提供对AccessToken实体的具体业务逻辑实现
 * 
 * @author 系统自动生成
 * @version 1.0
 * @since 2024
 */
@Service
public class AccessTokenServiceImpl extends ServiceImpl<AccessTokenMapper, AccessToken> implements AccessTokenService {
}