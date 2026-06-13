package com.naiterui.ehp.bs.patient.vo.patient;

import java.io.Serializable;

/**
 * 吸烟档案VO

 * @version 2015年6月26日 上午12:05:58 by Amber
 */
public class SmokeVO implements Serializable {
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = -3323688828746555588L;
    private String perdayNum;
    private String smokeStart;
    /**
     * 状态：0已戒烟1吸烟
     */
    private String status;

    public String getPerdayNum() {
        return this.perdayNum == null ? "" : this.perdayNum;
    }

    public void setPerdayNum(String perdayNum) {
        this.perdayNum = perdayNum;
    }

    public String getSmokeStart() {
        return this.smokeStart == null ? "" : this.smokeStart;
    }

    public void setSmokeStart(String smokeStart) {
        this.smokeStart = smokeStart;
    }

    public String getStatus() {
        return this.status == null ? "" : this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
