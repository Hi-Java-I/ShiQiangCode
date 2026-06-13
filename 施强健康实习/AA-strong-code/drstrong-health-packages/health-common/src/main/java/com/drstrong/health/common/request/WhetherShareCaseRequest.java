package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class WhetherShareCaseRequest {
    /**
     *  医生ID
     */
    private Long doctorId;

    /**
     *  医生用户ID
     */
    private Long ucDoctorId;
    /**
     *  患者用户ID
     */
    private Long ucPatientId;
    /**
     *  医生团队ID
     */
    private Long doctorTeamId;

    /**
     *  团长ucUserId
     */
    private Long doctorTeamLeaderUcId;

    /**
     *  患者ID
     */
    private Long PatientId;
    /**
     *  年龄
     */
    private Integer patientAge;
    /**
     *  聊天记录ids
     */
    private String imMsgId;
    /**
     *  问诊id
     */
    private String consultId;
    /**
     *  治疗方案ids
     */
    private String recomIds;
    /**
     *  创建人
     */
    private Long createdBy;

    /**
     *  小结内容
     */
    private String summary;

    /**
     *  病例已读状态 0-未读 1-已读
     */
    private Integer readStatus;
    /**
     *  问诊id
     */
    private Long sessionId;
}
