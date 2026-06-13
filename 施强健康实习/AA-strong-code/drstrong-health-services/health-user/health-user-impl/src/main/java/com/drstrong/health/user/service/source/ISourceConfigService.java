package com.drstrong.health.user.service.source;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.SourceConfigEntity;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
public interface ISourceConfigService extends IService<SourceConfigEntity> {
    SourceConfigEntity getConfigByUserTypeAndUserScene(Integer userType, Integer userSource);
}