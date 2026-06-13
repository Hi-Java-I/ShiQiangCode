package com.naiterui.ehp.bs.patient.service.backLog.impl;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.naiterui.ehp.bs.patient.service.BacklogService;
import com.naiterui.ehp.bs.patient.service.backLog.BackLogBaseFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 复诊预约处理类
 * @since 2025/8/1
 */
@Slf4j
@Service
public class CureReserveFacadeImpl implements BackLogBaseFacade {

    @Resource
    private BacklogService backlogService;

    @Override
    public PatientBacklogBusinessTypeEnum getBacklogBusinessType() {
        return PatientBacklogBusinessTypeEnum.CURE_RESERVE;
    }

    @Override
    public void handleBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        log.info("患者处理复诊预约待办 patientBacklogMqMsg:{}", JSON.toJSONString(patientBacklogMqMsg));
        switch (PatientBacklogOperationEnum.getEnumByValue(patientBacklogMqMsg.getBacklogOperation())) {
            case CREATE_CURE_RESERVE:
                backlogService.saveBacklog(patientBacklogMqMsg);
                break;
            case COMPLETE_CURE_RESERVE:
                backlogService.completeBacklog(patientBacklogMqMsg);
                break;
            case EXPIRE_CURE_RESERVE:
                backlogService.expireBacklog(patientBacklogMqMsg);
                break;
            default:
                log.error("未找到匹配的待办操作类型");
                break;
        }
    }

}
