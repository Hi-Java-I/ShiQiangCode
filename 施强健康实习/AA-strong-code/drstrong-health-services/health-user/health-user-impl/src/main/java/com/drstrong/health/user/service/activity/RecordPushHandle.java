package com.drstrong.health.user.service.activity;

import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;

/**
 * 表单推送处理器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:36 2025/3/14
 * @description ：表单推送处理器
 */
public interface RecordPushHandle {

    ActivityProjectScaleRecordEntity push(ActivityProjectScaleRecordPushRequest request);
}
