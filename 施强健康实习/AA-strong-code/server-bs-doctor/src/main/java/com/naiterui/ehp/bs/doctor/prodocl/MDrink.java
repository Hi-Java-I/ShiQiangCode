package com.naiterui.ehp.bs.doctor.prodocl;

/**
 * 饮酒状况
 * 
 * @Description 概述

 * @version 2015年7月20日 下午12:05:31 by Amber
 */
public class MDrink {
    public MDrink(){
        
    }
    /**
     * 饮酒频率0：从不； 1：偶尔；2；经常；3：每天
     */
    private Integer frequency;
    /**
     * <日饮酒量>
     */
    private String perdayNum;
    /**
     * <开始饮酒年龄>
     */
    private String drinkStart;
    /**
     * <戒酒年龄>
     */
    private String stopAge;
    /**
     * <饮酒状态：0未戒酒；1已戒酒>
     */
    private String drinkStatus;
    /**
     * <酒类>
     */
    private MSelectOrOthers wines;

    public String getDrinkStatus() {
        return drinkStatus;
    }

    public void setDrinkStatus(String drinkStatus) {
        this.drinkStatus = drinkStatus;
    }

    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public String getPerdayNum() {
        return perdayNum;
    }

    public void setPerdayNum(String perdayNum) {
        this.perdayNum = perdayNum;
    }

    public String getDrinkStart() {
        return drinkStart;
    }

    public void setDrinkStart(String drinkStart) {
        this.drinkStart = drinkStart;
    }

    public String getStopAge() {
        return stopAge;
    }

    public void setStopAge(String stopAge) {
        this.stopAge = stopAge;
    }

    public MSelectOrOthers getWines() {
        return wines;
    }

    public void setWines(MSelectOrOthers wines) {
        this.wines = wines;
    }
}