package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 有业务来源的已确认复诊预约单；
 */
@Component
@Slf4j
public class HaveSourceFollowUpToConsultPerformanceRole extends BasePerformanceRole {

    @Resource
    private CureFeignPlus cureFeignPlus;

    private Boolean getReserveState(HealthExtraInfo info) {
        log.info("【健管绩效】-【复诊跟踪】-【有效工单判断】查询有业务来源的已确认复诊预约单");
        return cureFeignPlus.getSourceReserveByUcDoctorIdAndPatientId(info.getUcPatientId(), info.getUcDoctorId());
    }

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return getReserveState(info);
    }

}
