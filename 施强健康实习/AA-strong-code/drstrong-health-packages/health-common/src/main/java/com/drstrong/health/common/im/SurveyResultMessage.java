package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访问卷结果（患者填写完随访问卷发送）23003 和（患者填写医生复诊提醒中的随访问卷）23007
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyResultMessage implements ImMessage {
    /**
     * 随访表单记录Id
     */
    private Long formRecordId;
    /**
     * 随访表单推送记录Id
     */
    private Long formSendId;
    /**
     * 随访表单标题
     */
    private String formTitle;
    /**
     * 随访表单链接(金数据)
     */
    private String formUrl;
    /**
     * 随访表单发送类型（1、随访计划发送，2、问卷发送）
     */
    private Integer sendType;
    /**
     * 随访表单发送时间
     */
    private Long formSendTime;
    /**
     * 随访表单提交时间
     */
    private Long formSubmitTime;
    /**
     * 随访表单结果
     */
    private String formResult;
}
