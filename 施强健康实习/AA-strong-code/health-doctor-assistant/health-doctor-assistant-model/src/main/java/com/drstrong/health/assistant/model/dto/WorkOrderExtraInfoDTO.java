package com.drstrong.health.assistant.model.dto;

import io.swagger.models.auth.In;
import lombok.Data;

import java.io.Serializable;

/**
 * 工单扩展字段
 */
@Data
public class WorkOrderExtraInfoDTO implements Serializable {

    /**
     * BDID
     */
    private Long ucBDId;

    /**
     * bd姓名
     */
    private String ucBDName;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 工单受理者ID
     */
    private Long acceptorId;

    /**
     * 工单受理者姓名
     */
    private String acceptorName;

    /**
     * 医生姓名
     */
    private String ucDoctorName;

    /**
     * 患者姓名
     */
    private String ucPatientName;

    /**
     * session超时时间
     */
    private Integer sessionTimeoutSeconds;

    /**
     * 医患群组id
     */
    private String doctorPatientGroupId;

    /**
     * 患者私聊群id
     */
    private String assistantPatientGroupId;

    /**
     * 转交标识
     */
    private Integer transferFlag;

    /**
     * 工单触发时主体角色的头像
     */
    private String icon;
}
