package com.naiterui.ehp.bs.patient.vo.patient;

import lombok.Data;

import javax.persistence.Entity;

/**
 * @Auther: lw
 * @Date: 2020/9/19
 * @Description: 患者授权医助
 */
@Entity
@Data
public class PatientAssistantVO {
    Long doctorId;
    Long patientId;
    String doctorName;
    /**
     * 是否授权医助,true授权 false未授权,应前端要求改为type
     */
    Boolean isAuthorize;
}