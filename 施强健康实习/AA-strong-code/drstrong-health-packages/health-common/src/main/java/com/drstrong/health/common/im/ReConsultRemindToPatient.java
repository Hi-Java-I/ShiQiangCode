package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 复诊提醒（医生定时发给患者） 23006
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReConsultRemindToPatient implements ImMessage {

    /**
     * 复诊项目类型：1只有复诊提醒，2包括随访问卷
     */
    private Integer itemType;

    /**
     * 复诊提醒创建时间，格式 2000年1月1日
     */
    private String remindCreatedAt;

    /**
     * 复诊内容
     */
    private String remindContent;

    /**
     * 随访问卷推送id
     */
    private Long surveySendId;

    /**
     * 随访问卷id
     */
    private Long surveyId;

    /**
     * 随访问卷名称
     */
    private String surveyName;

    /**
     * 随访问卷url
     */
    private String surveyUrl;

    /**
     * 复诊提醒项目id
     */
    private Long reConsultRemindItemId;

}
