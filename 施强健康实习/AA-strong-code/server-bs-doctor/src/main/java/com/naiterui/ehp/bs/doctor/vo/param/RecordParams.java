package com.naiterui.ehp.bs.doctor.vo.param;


public class RecordParams {
    public Long doctorId;
    public Long patientId;
    public String recordUuid;
    public String content;
    public Integer type;
    public Integer hasPic;
    public Long getDoctorId() {
        return doctorId;
    }
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getRecordUuid() {
        return recordUuid;
    }

    public void setRecordUuid(String recordUuid) {
        this.recordUuid = recordUuid;
    }
    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public Integer getType() {
        return type;
    }
    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getHasPic() {
        return hasPic;
    }

    public void setHasPic(Integer hasPic) {
        this.hasPic = hasPic;
    }

    @Override
    public String toString() {
        return "RecordParams [doctorId=" + doctorId + ", patientId=" + patientId + ", recordUuid=" + recordUuid + ", content=" + content + ", type="
                + type + ", hasPic=" + hasPic + "]";
    }


}
