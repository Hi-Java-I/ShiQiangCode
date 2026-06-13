package com.naiterui.ehp.bs.patient.service.backLog;

import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;

/**
 * @author huangpeng
 * @description BackLogBaseFacade
 * @since 2025/8/1
 */

public interface BackLogBaseFacade {

    /**
     * 返回待办的处理类型
     *
     * @return
     */
    PatientBacklogBusinessTypeEnum getBacklogBusinessType();

    void handleBacklog(PatientBacklogMqMsg patientBacklogMqMsg);

}
