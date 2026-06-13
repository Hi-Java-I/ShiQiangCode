package com.naiterui.ehp.bs.patient.bo.workorder;

import lombok.Data;

@Data
public class WorkOrderExtraInfo {
    /**
     * 患者ID
     */
    private Long ucPatientId;

    /**
     * 患者姓名
     */
    private String ucPatientName;

    /**
     * 医生ID
     */
    private Long ucDoctorId;

    /**
     * 医生姓名
     */
    private String ucDoctorName;

    /**
     * BDID
     */
    private Long ucBDId;

    /**
     * BD姓名
     */
    private String ucBDName;

    /**
     * 工单触发时主体角色的头像
     */
    private String icon;

    /**
     * 医患群组id
     */
    private String doctorPatientGroupId;

    /**
     * 私聊群组id
     */
    private String assistantPatientGroupId;
}
