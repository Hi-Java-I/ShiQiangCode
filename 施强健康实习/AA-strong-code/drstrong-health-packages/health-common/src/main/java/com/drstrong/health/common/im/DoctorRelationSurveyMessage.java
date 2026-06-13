package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 医生关联量表 23008
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorRelationSurveyMessage implements ImMessage {

    /**
     * 文字描述
     */
    private String tipDesc = "您好，为节省您的就诊时间，请根据自身情况选择下方疾病，系统将根据选择的疾病推送量表。";

    /**
     * 疾病列表
     */
    private String illInfoListStr;

}
