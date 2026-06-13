package com.drstrong.health.assistant.performance.workorder.impl;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.drstrong.health.assistant.feign.PatientFeign;
import com.drstrong.health.assistant.model.dto.LatestPrescriptionDoctorDTO;
import com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance;
import com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Objects;

import static com.drstrong.health.assistant.performance.workorder.WorkOrderPerformanceContext.PERFORMANCE_BEAN_NAME_PREFIX;

/**
 * 导诊咨询
 *
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType.GUIDE_CONSULT
 */
@Slf4j
@Component
public class GuideConsultPerformanceImpl extends BaseAbsWorkOrderPerformance {


    @Resource
    private PatientFeign patientFeign;


    /**
     * 存在聊天记录
     */
    @Override
    public Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return haveWorkRecord(workCompleteMsg,info);
    }


    /**
     * 推荐并绑定医生
     */
    @Override
    public Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        // 检查患者是否绑定了医生
        LatestPrescriptionDoctorDTO latestDoctorVO = patientFeign.getLatestDoctorBySource(info.getUcPatientId(), Arrays.asList(10));
        if (Objects.nonNull(latestDoctorVO)){
            return workOrderPointsNum.guideConsultNum;
        }
        return 0;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register(PERFORMANCE_BEAN_NAME_PREFIX + WorkOrderBusinessType.GUIDE_CONSULT.getCode(), this);
    }
}
