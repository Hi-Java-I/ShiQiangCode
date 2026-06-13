package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DepositPrescription implements Serializable {
    private static final long serialVersionUID = -2490494486880124317L;
    /** 处方编号[必填] */
    private String id;
    /** 诊所信息 */
    private DepositClinic clinic;
    /** 医生信息 */
    private DepositDoctor doctor;
    /** 诊断信息 */
    private List<DepositDiagnoses> diagnoses;
    /** 药品信息 */
    private List<DepositMedicines> prescriptionmedicines;
    /** 总额[必填] */
    private String price;
    /** 处方时间yyyy/MM/dd HH:mm:ss[必填] */
    private String prescription_time;
    //0西药方 1中药方
    private Integer prescription_type;
    //用法用量
    private String dosage;
    //医嘱
    private String doctor_advice;
    //医生备注
    private String doctor_memo;
    //症状
    private String symptom;
    //剂型
    private String prescription_form;
    //服用禁忌
    private String Contraindications;
    //贴数
    private String tie_amount;
}
