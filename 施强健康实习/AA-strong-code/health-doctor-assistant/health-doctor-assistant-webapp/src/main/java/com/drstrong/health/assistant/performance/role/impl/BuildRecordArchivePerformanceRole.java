package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 已建档
 */
@Component
@Slf4j
public class BuildRecordArchivePerformanceRole extends BasePerformanceRole {

    @Resource
    private IRecomRemoteFeignClient recomRemoteFeignClient;

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        // 患者已建档
        Integer integer = recomRemoteFeignClient.getDoctorPatientArchiveByUcId(info.getUcDoctorId(), info.getUcPatientId());
        return Objects.equals(integer, YesNoEnum.YES.getValue());
    }
}
