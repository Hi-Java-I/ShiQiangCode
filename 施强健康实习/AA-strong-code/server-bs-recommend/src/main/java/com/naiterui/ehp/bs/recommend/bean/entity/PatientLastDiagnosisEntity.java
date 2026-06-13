package com.naiterui.ehp.bs.recommend.bean.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 患者的最新诊断信息
 *
 * @author liuqiuyi
 * @date 2025/7/3 17:45
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@TableName("patient_last_diagnosis")
public class PatientLastDiagnosisEntity implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    private Long id;
    private Long doctorId;
    private Long patientId;
    private String diagnosisJson;
    private Integer version;
    private Integer delFlag;
    private Long createdBy;
    private Date createdAt;
    private Long changedBy;
    private Date changedAt;
}
