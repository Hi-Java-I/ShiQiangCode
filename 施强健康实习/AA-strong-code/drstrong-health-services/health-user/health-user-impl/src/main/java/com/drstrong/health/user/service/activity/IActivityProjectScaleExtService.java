package com.drstrong.health.user.service.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.ActivityProjectScaleExtEntity;

/**
 * 活动量表扩展信息service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:29 2025/3/20
 * @description ：活动量表扩展信息service
 */
public interface IActivityProjectScaleExtService extends IService<ActivityProjectScaleExtEntity> {
    ActivityProjectScaleExtEntity getByScaleId(Long scaleId);
}
