package com.drstrong.health.assistant.performance.role.impl;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.performance.role.BasePerformanceRole;
import com.drstrong.health.assistant.remote.EmrRemotePlus;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 门诊病历添加且确认复诊日期；
 */
@Component
@Slf4j
public class PatientDiseaseAndHaveFollowUpDatePerformanceRole extends BasePerformanceRole {

    @Resource
    private EmrRemotePlus emrRemotePlus;

    private Integer getReserveState(HealthExtraInfo info) {
        String patientDiseaseId = info.getPatientDiseaseId();
        log.info("【健管绩效】-【待添加复诊日期】-【有效工单判断】通过预约单号查询预约单状态 patientDiseaseId:{}", patientDiseaseId);
        return emrRemotePlus.getCureReserveStateByPatientDiseaseId(patientDiseaseId);
    }

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return Objects.equals(getReserveState(info), CureReserveConstant.RESERVE_STATE_TO_CONSULT);
    }

}
