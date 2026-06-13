package com.drstrong.health.user.service.activity.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.ActivityProjectScaleExtDao;
import com.drstrong.health.user.entity.ActivityProjectScaleExtEntity;
import com.drstrong.health.user.service.activity.IActivityProjectScaleExtService;
import org.springframework.stereotype.Service;

/**
 * 活动量表扩展信息 service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:31 2025/3/20
 * @description ：活动量表扩展信息 service impl
 */
@Service
public class ActivityProjectScaleExtServiceImpl extends ServiceImpl<ActivityProjectScaleExtDao, ActivityProjectScaleExtEntity> implements IActivityProjectScaleExtService {
    @Override
    public ActivityProjectScaleExtEntity getByScaleId(Long scaleId) {
        return getOne(Wrappers.lambdaQuery(ActivityProjectScaleExtEntity.class)
                .eq(ActivityProjectScaleExtEntity::getScaleId, scaleId));
    }
}
