package com.naiterui.ehp.bs.doctor.vo;

/**
 * Created with IntelliJ IDEA.
 * User: Administrator
 * Date: 15-6-24
 * Time: 上午11:41
 * To change this template use File | Settings | File Templates.
 */
public class DrConsultVO implements java.io.Serializable{
    private static final long serialVersionUID = 3267306124345984434L;
    private long workId;
    private int weekIndex;
    private Integer am;
    private Integer pm;
    private Integer night;

    public long getWorkId() {
        return workId;
    }

    public void setWorkId(long workId) {
        this.workId = workId;
    }

    public Integer getNight() {
        return night;
    }

    public void setNight(Integer night) {
        this.night = night;
    }


    public int getWeekIndex() {
        return weekIndex;
    }

    public void setWeekIndex(int weekIndex) {
        this.weekIndex = weekIndex;
    }

    public Integer getAm() {
        return am;
    }

    public void setAm(Integer am) {
        this.am = am;
    }

    public Integer getPm() {
        return pm;
    }

    public void setPm(Integer pm) {
        this.pm = pm;
    }
}
