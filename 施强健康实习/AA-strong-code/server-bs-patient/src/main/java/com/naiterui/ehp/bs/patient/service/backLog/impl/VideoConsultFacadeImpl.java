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
 * @author zhangzhenwu
 * @description 视频咨询处理类
 * @since 2025/12/22
 */
@Slf4j
@Service
public class VideoConsultFacadeImpl implements BackLogBaseFacade {

    @Resource
    private BacklogService backlogService;

    @Override
    public PatientBacklogBusinessTypeEnum getBacklogBusinessType() {
        return PatientBacklogBusinessTypeEnum.VIDEO_CONSULT;
    }

    @Override
    public void handleBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        log.info("患者处理视频咨询待办 patientBacklogMqMsg:{}", JSON.toJSONString(patientBacklogMqMsg));
        switch (PatientBacklogOperationEnum.getEnumByValue(patientBacklogMqMsg.getBacklogOperation())) {
            case CREATE_VIDEO_CONSULT:
                backlogService.saveBacklog(patientBacklogMqMsg);
                break;
            case COMPLETE_VIDEO_CONSULT:
                backlogService.completeBacklog(patientBacklogMqMsg);
                break;
            case EXPIRE_VIDEO_CONSULT:
                backlogService.expireBacklog(patientBacklogMqMsg);
                break;
            default:
                log.error("未找到匹配的待办操作类型");
                break;
        }
    }

}
