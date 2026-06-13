package com.drstrong.health.user.service.activity;

import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordFillRequest;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 普通记录填写回调处理器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:15 2025/3/16
 * @description ：普通记录填写回调处理器
 */
@Component
@Slf4j
public class NormalRecordCallbackHandle implements RecordCallbackHandle {
    @Override
    public void callback(ActivityProjectScaleRecordFillRequest fillRequest, ActivityProjectScaleRecordEntity entity ) {
        // 正常暂时不需要做任何处理，直接结束
        return;
    }
}
