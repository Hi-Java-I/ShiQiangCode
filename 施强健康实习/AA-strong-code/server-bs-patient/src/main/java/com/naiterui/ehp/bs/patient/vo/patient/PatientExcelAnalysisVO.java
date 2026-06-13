package com.naiterui.ehp.bs.patient.vo.patient;

public class PatientExcelAnalysisVO {

    private Long patientId;

    private String patientName;

    private Long doctorId;

    private String doctorName;

    private String hospital;

    private String department;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return "QuestionnaireVO [patientId=" + patientId + ", patientName=" + patientName + ", doctorId=" + doctorId + ", doctorName=" + doctorName
                + ", hospital=" + hospital + ", department=" + department + "]";
    }

}
