package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.Data;

/**
 * 上传门诊病历 21020
 */
@Data
public class SupplementConsultRecordMessage implements ImMessage {

    /**
     * 标题
     */
    private String title = "补充诊疗记录";

    /**
     * 文字描述
     */
    private String desc = "请及时上传门诊诊疗记录，便于医生掌握您疾病情况，我们将为您提供全病程诊疗服务。";

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
//
//    /**
//     * 预先生成预病历id
//     */
//    private String preOfflineCaseId;

}
