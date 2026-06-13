package com.naiterui.ehp.bs.doctor.vo.visit;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class DrVisitDateGroupVO {
    
    @JsonIgnore
    private String fullVisitDate;       // 随访日期全格式
    
    private String visitDate;
    private List<PatientVisitRecordVO> visitInfo;

    public String getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public List<PatientVisitRecordVO> getVisitInfo() {
        return visitInfo;
    }

    public void setVisitInfo(List<PatientVisitRecordVO> visitInfo) {
        this.visitInfo = visitInfo;
    }

    public String getFullVisitDate() {
        return fullVisitDate;
    }

    public void setFullVisitDate(String fullVisitDate) {
        this.fullVisitDate = fullVisitDate;
    }
}
