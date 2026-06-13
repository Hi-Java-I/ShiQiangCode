/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * 一键签到处理VO
 * @author guoyongxiang
 * @since 2.8.0
 */
public class SignOneKeyHandleVO {

    /** 签到积分 */
    private Integer signPoint;
    /** 未签到天数 */
    private Integer unsignCount;
    /** 失败计数 */
    private Integer failedCount;
    /** 最后签到日期 */
    private String lastSignDate;

    public SignOneKeyHandleVO() {
        super();
        this.signPoint = 0;
        this.unsignCount = 0;
        this.failedCount = 0;
    }

    public SignOneKeyHandleVO(Integer signPoint, Integer unsignCount, Integer failedCount, String lastSignDate) {
        super();
        this.signPoint = signPoint;
        this.unsignCount = unsignCount;
        this.failedCount = failedCount;
        this.lastSignDate = lastSignDate;
    }

    public Integer getSignPoint() {
        return signPoint;
    }

    public void setSignPoint(Integer signPoint) {
        this.signPoint = signPoint;
    }

    public Integer getUnsignCount() {
        return unsignCount;
    }

    public void setUnsignCount(Integer unsignCount) {
        this.unsignCount = unsignCount;
    }

    public Integer getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(Integer failedCount) {
        this.failedCount = failedCount;
    }

    public String getLastSignDate() {
        return lastSignDate;
    }

    public void setLastSignDate(String lastSignDate) {
        this.lastSignDate = lastSignDate;
    }

}
