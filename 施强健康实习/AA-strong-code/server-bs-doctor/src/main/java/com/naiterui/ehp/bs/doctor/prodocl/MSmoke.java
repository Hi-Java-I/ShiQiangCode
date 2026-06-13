package com.naiterui.ehp.bs.doctor.prodocl;

/**
 * 吸烟状况
 * 
 * @Description 概述

 * @version 2015年7月20日 下午12:05:07 by Amber
 */
public class MSmoke {
    public MSmoke(){
        
    }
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

    public String getPerdayNum() {
        return perdayNum;
    }

    public void setPerdayNum(String perdayNum) {
        this.perdayNum = perdayNum;
    }

    public String getSmokeStart() {
        return smokeStart;
    }

    public void setSmokeStart(String smokeStart) {
        this.smokeStart = smokeStart;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
