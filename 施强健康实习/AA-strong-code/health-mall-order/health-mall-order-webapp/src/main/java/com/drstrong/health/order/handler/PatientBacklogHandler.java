package com.drstrong.health.order.handler;

import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.mq.BaseMqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/9/12 14:53
 * @ClassName: PatientBacklogHandler
 * @Description : 患者待办处理器
 */
@Service
@Slf4j
public class PatientBacklogHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 处理患者待办（生成）
     */
    public void sendHandlePatientBacklogMq(Integer backlogType, Integer backlogOperation, Long ucOwnerId, Integer backlogStatus, String backlogTitle, String backlogContent, String businessId, String remark, Long operateUcId) {
        log.info("发送处理患者待办MQ, backlogType:{}, backlogOperation:{}, ucOwnerId:{}, businessId:{}", backlogType, backlogOperation, ucOwnerId, businessId);
        PatientBacklogMqMsg msg = PatientBacklogMqMsg.builder()
                .backlogType(backlogType)
                .backlogOperation(backlogOperation)
                .ucOwnerId(ucOwnerId)
                .backlogStatus(backlogStatus)
                .backlogTitle(backlogTitle)
                .backlogContent(backlogContent)
                .businessId(businessId)
                .remark(remark)
                .operateUcId(operateUcId)
                .build();
        // 发送处理患者待办MQ
        this.sendMsg(mqTopicConfig.getOrderHandlePatientBacklogTopic(), null, msg);
    }

    /**
     * 【通用完成/失效患者待办方法】发送患者待办（完成 or 失效）
     */
    public void sendCompleteOrInvalidPatientBacklogMq(Integer patientBacklogType, Integer operationValue, String businessId) {
        this.sendHandlePatientBacklogMq(patientBacklogType, operationValue, null, null, null, null,
                businessId, null, null);
    }

    /**
     * 发送患者续方提醒待办（生成）
     */
    public void sendCreateXuFangRemindPatientBacklogMq(Long ucPatientId, String parentInstanceSn, String maxEndTime) {
        log.info("生成患者【续方提醒】待办，ucPatientId:{}，parentInstanceSn:{}，maxEndTime:{}", ucPatientId, parentInstanceSn, maxEndTime);
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue(), PatientBacklogOperationEnum.CREATE_XUFANG_REMIND.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getDesc(), null,
                parentInstanceSn, maxEndTime, null);
    }
}
