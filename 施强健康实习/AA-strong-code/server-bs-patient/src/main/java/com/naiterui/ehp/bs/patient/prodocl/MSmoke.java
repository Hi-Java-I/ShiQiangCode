package com.naiterui.ehp.bs.patient.prodocl;

import org.springframework.data.annotation.Transient;

/**
 * 吸烟状况
 * @Description 概述

 * @version 2015年7月20日 下午12:05:07 by Amber
 */
public class MSmoke {
    /**
     * <日吸烟量>
     */
    private String perdayNum;
    /**
     * <开始吸烟年龄>
     */
    private String smokeStart;
    /**
     * 状态：0已戒烟1吸烟2不吸烟
     */
    private String status;

    /** 吸烟状态：0已戒烟 */
    @Transient
    public static final int SMOKE_STATUS_QUIT = 0;
    /** 吸烟状态：1吸烟 */
    @Transient
    public static final int SMOKE_STATUS_YES = 1;
    /** 吸烟状态：2不吸烟 */
    @Transient
    public static final int SMOKE_STATUS_NO = 2;

    public String getPerdayNum() {
        return this.perdayNum;
    }

    public void setPerdayNum(String perdayNum) {
        this.perdayNum = perdayNum;
    }

    public String getSmokeStart() {
        return this.smokeStart;
    }

    public void setSmokeStart(String smokeStart) {
        this.smokeStart = smokeStart;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "MSmoke{" + "perdayNum='" + this.perdayNum + '\'' + ", smokeStart='" + this.smokeStart + '\'' + ", status='" + this.status + '\''
                + '}';
    }
}
