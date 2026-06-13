package com.naiterui.ehp.bs.patient.service.notice;

import com.drstrong.health.common.mq.PatientNoticeRecordMqMsg;

/**
 * 患者通知记录生成策略接口
 */
public interface NoticeRecordGenerateStrategy {

    /**
     * 根据 MQ 消息生成通知记录实体
     *
     * @param msg MQ 消息 DTO
     * @return 患者通知记录实体
     */
    void generate(PatientNoticeRecordMqMsg msg);

    /**
     * 获取策略支持的通知类型
     *
     * @return 通知类型（对应 PatientNoticeRecordTypeEnum 的 value）
     */
    Integer supportType();
}