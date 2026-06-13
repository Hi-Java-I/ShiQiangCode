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
 * @description 处方待购处理类
 * @since 2025/8/1
 */
@Slf4j
@Service
public class PrescriptionUnpaidFacadeImpl implements BackLogBaseFacade {

    @Resource
    private BacklogService backlogService;

    @Override
    public PatientBacklogBusinessTypeEnum getBacklogBusinessType() {
        return PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID;
    }

    @Override
    public void handleBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        log.info("患者处理处方待购待办 patientBacklogMqMsg:{}", JSON.toJSONString(patientBacklogMqMsg));
        switch (PatientBacklogOperationEnum.getEnumByValue(patientBacklogMqMsg.getBacklogOperation())) {
            case CREATE_PRESCRIPTION_UNPAID:
                backlogService.saveBacklog(patientBacklogMqMsg);
                break;
            case COMPLETE_PRESCRIPTION_UNPAID:
                backlogService.completeBacklog(patientBacklogMqMsg);
                break;
            case EXPIRE_PRESCRIPTION_UNPAID:
                backlogService.expireBacklog(patientBacklogMqMsg);
                break;
            default:
                log.error("未找到匹配的待办操作类型");
                break;
        }
    }

}
