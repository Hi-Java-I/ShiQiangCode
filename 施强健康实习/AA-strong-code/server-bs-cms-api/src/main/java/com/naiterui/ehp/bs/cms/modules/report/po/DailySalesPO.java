package com.naiterui.ehp.bs.cms.modules.report.po;

/**
 * @Auther: lw
 * @Date: 2020/4/28
 * @Description:
 */
public class DailySalesPO {
    //当日
    private String today;
    //昨日
    private String yesterday;
    //本周
    private String weekToDate;
    //上周开始
    private String lastWeekStart;
    //上周结束
    private String lastWeekEnd;
    //本月
    private String monthToDate;
    //上月
    private String lastMonth;
    //今年
    private String yearToDate;

    public String getToday() {
        return today;
    }

    public DailySalesPO setToday(String today) {
        this.today = today;
        return this;
    }

    public String getYesterday() {
        return yesterday;
    }

    public DailySalesPO setYesterday(String yesterday) {
        this.yesterday = yesterday;
        return this;
    }

    public String getWeekToDate() {
        return weekToDate;
    }

    public DailySalesPO setWeekToDate(String weekToDate) {
        this.weekToDate = weekToDate;
        return this;
    }

    public String getLastWeekStart() {
        return lastWeekStart;
    }

    public DailySalesPO setLastWeekStart(String lastWeekStart) {
        this.lastWeekStart = lastWeekStart;
        return this;
    }

    public String getLastWeekEnd() {
        return lastWeekEnd;
    }

    public DailySalesPO setLastWeekEnd(String lastWeekEnd) {
        this.lastWeekEnd = lastWeekEnd;
        return this;
    }

    public String getMonthToDate() {
        return monthToDate;
    }

    public DailySalesPO setMonthToDate(String monthToDate) {
        this.monthToDate = monthToDate;
        return this;
    }

    public String getLastMonth() {
        return lastMonth;
    }

    public DailySalesPO setLastMonth(String lastMonth) {
        this.lastMonth = lastMonth;
        return this;
    }

    public String getYearToDate() {
        return yearToDate;
    }

    public DailySalesPO setYearToDate(String yearToDate) {
        this.yearToDate = yearToDate;
        return this;
    }
}