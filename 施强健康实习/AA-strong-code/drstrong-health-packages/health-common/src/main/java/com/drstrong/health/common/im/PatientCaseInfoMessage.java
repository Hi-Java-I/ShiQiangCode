package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * 医生分享病例到医生团队群 im消息实体
 * @Author: zsy
 * @Date: 2025/5/19 14:53
 */
@Data
@Builder
public class PatientCaseInfoMessage implements ImMessage {

    /**
     * 详情id
     */
    private Long patientCaseInfoId;

    /**
     * 患者性别 0:女，1:男，2:未知
     */
    private Integer patientGender;

    /**
     * 患者年龄
     */
    private Integer patientAge;

    /**
     * 患者姓名
     */
    private String patientName;

}
