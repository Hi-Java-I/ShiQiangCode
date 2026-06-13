package com.drstrong.health.user.service.source.Impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.cache.SourceCacheManager;
import com.drstrong.health.user.dao.SourceConfigDao;
import com.drstrong.health.user.dto.request.source.payload.SelfLoginPayloadRequest;
import com.drstrong.health.user.entity.SourceConfigEntity;
import com.drstrong.health.user.service.source.ISourceConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Service
@Slf4j
public class SourceConfigServiceImpl extends ServiceImpl<SourceConfigDao, SourceConfigEntity> implements ISourceConfigService {

    @Resource
    private SourceCacheManager sourceCacheManager;

    @Override
    public SourceConfigEntity getConfigByUserTypeAndUserScene(Integer userType, Integer userScene) {
        Ensure.that(userType).isNotNull().orThrowBusinessException("用户类型不能为空");
        Ensure.that(userScene).isNotNull().orThrowBusinessException("场景来源不能为空");
        if (sourceCacheManager.enable() && sourceCacheManager.get(userType, userScene) != null) {
            return sourceCacheManager.get(userType, userScene);
        }

        SourceConfigEntity sourceConfigEntity = baseMapper.selectOne(Wrappers.<SourceConfigEntity>lambdaQuery()
                .eq(SourceConfigEntity::getUserType, userType)
                .eq(SourceConfigEntity::getUserScene, userScene)
                .eq(SourceConfigEntity::getIsEnabled, YesNoEnum.YES.getValue())
                .eq(SourceConfigEntity::getDelFlag, YesNoEnum.NO.getValue())
                .last("limit 1"));
        if (sourceConfigEntity != null) {
            sourceCacheManager.set(userType, userScene, sourceConfigEntity);
        }
        return sourceConfigEntity;
    }
}