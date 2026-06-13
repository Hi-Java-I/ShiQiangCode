package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 邀请患者上传预线下病历 21004
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvitePreOffLineMessage implements ImMessage {

    /**
     * 标题
     */
    private String title = "上传线下病历";

    /**
     * 文字描述
     */
    private String desc = "请上传您的线下就诊病历、处方及检查单，我们将为您提供全病程诊疗服务。";

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 预先生成预病历id
     */
    private String preOfflineCaseId;

}
