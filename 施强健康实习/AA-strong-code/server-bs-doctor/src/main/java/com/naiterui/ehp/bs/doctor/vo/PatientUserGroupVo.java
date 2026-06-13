package com.naiterui.ehp.bs.doctor.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 患者组内成员
 * @Description 概述

 * @version 2015年6月21日 下午6:25:18 by chenlin
 */
@Builder
@Data
@AllArgsConstructor
@Accessors(chain = true)
public class PatientUserGroupVo implements Serializable {

    private static final long serialVersionUID = -6217154293797532457L;

    private Long groupId;
    private Long patientId;
    private Long ucPatientId;
    private String name;
    private String patientIcon;
    private String remarkName;
    private String realName;

    public PatientUserGroupVo() {
        super();
    }

    public PatientUserGroupVo(Long groupId, Long patientId, String name, String patientIcon, String remarkName) {
        super();
        this.groupId = groupId;
        this.patientId = patientId;
        this.name = name;
        this.patientIcon = patientIcon;
        this.remarkName = remarkName;
    }

    public PatientUserGroupVo(Long groupId, Long patientId, String name, String patientIcon, String remarkName, Long ucPatientId) {
        super();
        this.groupId = groupId;
        this.patientId = patientId;
        this.name = name;
        this.patientIcon = patientIcon;
        this.remarkName = remarkName;
        this.ucPatientId = ucPatientId;
    }
}
