package com.naiterui.ehp.bs.patient.bo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * @author zhoupeipei
 * @date 2019/4/9 下午2:27
 * @since 1.0.0
 */
public class CcmReportBO implements Serializable {
    private static final long serialVersionUID = -8351786640203459176L;
    private Long doctorId;
    private Long patientId;
    private String content;
    private String reportUrl;
    private Long reportId;

    public CcmReportBO(Long doctorId, Long patientId, String content, String reportUrl, Long reportId) {
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.content = content;
        this.reportUrl = reportUrl;
        this.reportId = reportId;
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReportUrl() {
        return reportUrl;
    }

    public void setReportUrl(String reportUrl) {
        this.reportUrl = reportUrl;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
