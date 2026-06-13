package com.drstrong.health.user.service.activity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.TagMappingScaleConfigDao;
import com.drstrong.health.user.entity.TagMappingScaleConfigEntity;
import com.drstrong.health.user.service.activity.ITagMappingScaleConfigService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 标签映射量表症状结果表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2025-03-12
 */
@Service
public class TagMappingScaleConfigServiceImpl extends ServiceImpl<TagMappingScaleConfigDao, TagMappingScaleConfigEntity> implements ITagMappingScaleConfigService {

    @Override
    public List<TagMappingScaleConfigEntity> getTagMappingScaleConfigList() {
        return this.baseMapper.selectAllTag();
    }
}
