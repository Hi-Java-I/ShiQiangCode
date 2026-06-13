package com.naiterui.ehp.bs.doctor.vo.visit;

import java.util.List;

public class DrVisitMonthGroupVO {
    private String visitMonth;
    private List<DrVisitDateGroupVO> visitInfoInMonth;

    public String getVisitMonth() {
        return visitMonth;
    }

    public void setVisitMonth(String visitMonth) {
        this.visitMonth = visitMonth;
    }

    public List<DrVisitDateGroupVO> getVisitInfoInMonth() {
        return visitInfoInMonth;
    }

    public void setVisitInfoInMonth(List<DrVisitDateGroupVO> visitInfoInMonth) {
        this.visitInfoInMonth = visitInfoInMonth;
    }
}
