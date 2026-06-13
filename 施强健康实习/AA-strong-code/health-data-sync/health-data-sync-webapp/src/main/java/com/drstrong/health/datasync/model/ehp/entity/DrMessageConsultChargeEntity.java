package com.drstrong.health.datasync.model.ehp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/11/3 20:13
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrMessageConsultChargeEntity {
    // 对应数据库字段 doctor_id
    private Long doctorId;
    // 对应数据库字段 patient_id
    private Long patientId;
    // 对应数据库字段 charge（咨询费用，建议用 BigDecimal 存储金额）
    private Long charge;
    // 对应数据库字段 uc_doctor_id
    private Long ucDoctorId;
    // 对应数据库字段 uc_patient_id
    private Long ucPatientId;
    private Date createdAt;
    private Date changedAt;
}
