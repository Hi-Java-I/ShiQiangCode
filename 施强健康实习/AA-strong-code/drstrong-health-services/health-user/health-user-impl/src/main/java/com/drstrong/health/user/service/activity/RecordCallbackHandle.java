package com.drstrong.health.user.service.activity;

import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordFillRequest;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;

/**
 * 记录填写回调处理器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:15 2025/3/16
 * @description ：记录填写回调处理器
 */

public interface RecordCallbackHandle {

    void callback(ActivityProjectScaleRecordFillRequest fillRequest, ActivityProjectScaleRecordEntity entity);
}
