package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访问卷（ 医生和健康管家） 23001 23002
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyFormMessage implements ImMessage {
    /**
     * 随访表单记录Id
     */
    private Long formRecordId;
    
    /**
     * 随访表单发送记录Id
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
    private Long formTime;

}
