package com.naiterui.ehp.bs.doctor.vo;

/**
 * Created with IntelliJ IDEA.
 * User: Administrator
 * Date: 15-6-24
 * Time: 上午11:42
 * To change this template use File | Settings | File Templates.
 */
public class DrBayConsultVO implements java.io.Serializable{
    private static final long serialVersionUID = 5382521310503837890L;
    private long workId;
    private int weekIndex;
    private String work;

    public long getWorkId() {
        return workId;
    }

    public void setWorkId(long workId) {
        this.workId = workId;
    }



    public int getWeekIndex() {
        return weekIndex;
    }

    public void setWeekIndex(int weekIndex) {
        this.weekIndex = weekIndex;
    }

    public String getWork() {
        return work;
    }

    public void setWork(String work) {
        this.work = work;
    }
}
