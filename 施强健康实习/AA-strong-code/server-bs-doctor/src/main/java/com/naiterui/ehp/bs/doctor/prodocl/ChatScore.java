/**
 * 
 */
package com.naiterui.ehp.bs.doctor.prodocl;

/** 
 * @Description 聊天得分
 */
public class ChatScore {

    private String id;
    private Long doctorId;
    private Long patientId;
    private String recordTime;
    
    public String getId() {
        return this.id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public Long getDoctorId() {
        return this.doctorId;
    }
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }
    public Long getPatientId() {
        return this.patientId;
    }
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
    public String getRecordTime() {
        return this.recordTime;
    }
    public void setRecordTime(String recordTime) {
        this.recordTime = recordTime;
    }
}
