package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访计划 23005
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyPlanMessage implements ImMessage {
    /**
     * 随访计划ID
     */
    private Long planRecordId;
    /**
     * 随访计划标题
     */
    private String planTitle;
    /**
     * 随访问卷标题
     */
    private String surveyTitle;
    /**
     * 随访计划类型，1：问诊结束，2：药品签收
     */
    private Integer planType;
    /**
     * 第1天、第2天、第3天。。。
     * List转Json字符串
     */
    private String planDetail;
}
