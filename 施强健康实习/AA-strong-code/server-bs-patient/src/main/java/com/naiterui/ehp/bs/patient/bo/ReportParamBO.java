package com.naiterui.ehp.bs.patient.bo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * @author zhoupeipei
 * @date 2019/4/11 下午5:00
 * @since 1.0.0
 */
public class ReportParamBO implements Serializable {
    private static final long serialVersionUID = -6841414494221577847L;
    private Long doctorId;
    private Long patientId;
    private String reportUrl;
    private String reportSN;
    private Long reportId;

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

    public String getReportUrl() {
        return this.reportUrl;
    }

    public void setReportUrl(String reportUrl) {
        this.reportUrl = reportUrl;
    }

    public String getReportSN() {
        return this.reportSN;
    }

    public void setReportSN(String reportSN) {
        this.reportSN = reportSN;
    }

    public Long getReportId() {
        return this.reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public boolean validate() {
        if (null == this.patientId || null == this.doctorId) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
