package com.drstrong.health.common.mq;

import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleReminderMqMsg extends BaseMessage {

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 量表id
     */
    private Long scaleId;

    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 机构id
     */
    private Long orgId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 患者来源
     */
    private Integer source;
    /**
     * 量表填写状态
     */
    private Integer scaleStatus;
    /**
     * 量表填写阶段
     */
    private Integer phase;

}
