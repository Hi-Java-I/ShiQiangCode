package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.TagMappingScaleConfigEntity;

import java.util.List;

/**
 * <p>
 * 标签映射量表症状结果表 服务类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2025-03-12
 */
public interface ITagMappingScaleConfigService extends IService<TagMappingScaleConfigEntity> {

    List<TagMappingScaleConfigEntity> getTagMappingScaleConfigList();
}
