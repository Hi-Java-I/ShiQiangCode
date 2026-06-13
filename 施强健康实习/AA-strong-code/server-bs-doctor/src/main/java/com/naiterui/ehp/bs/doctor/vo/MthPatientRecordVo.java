package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

/**
 * @Description 每日患者病历档案

 * @version 2015年9月10日 上午11:53:20 by chenlin
 */
public class MthPatientRecordVo {

    // 日期
    private String stage;
    // 病情档案集合
    private List<PatientRecordVo> patientRecords;

    // 推荐用药集合
    // private List<MedicationRecomVO> medicationRecoms;
    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public List<PatientRecordVo> getPatientRecords() {
        return patientRecords;
    }

    public void setPatientRecords(List<PatientRecordVo> patientRecords) {
        this.patientRecords = patientRecords;
    }
    // public List<MedicationRecomVO> getMedicationRecoms() {
    // return medicationRecoms;
    // }
    // public void setMedicationRecoms(List<MedicationRecomVO> medicationRecoms)
    // {
    // this.medicationRecoms = medicationRecoms;
    // }

}
