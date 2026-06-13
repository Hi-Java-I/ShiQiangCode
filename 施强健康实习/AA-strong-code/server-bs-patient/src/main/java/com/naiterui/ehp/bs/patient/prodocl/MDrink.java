package com.naiterui.ehp.bs.patient.prodocl;

import org.springframework.data.annotation.Transient;

/**
 * 饮酒状况
 * @Description 概述

 * @version 2015年7月20日 下午12:05:31 by Amber
 */
public class MDrink {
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

    /** 未戒酒 */
    @Transient
    public static final int DRINK_STATUS_YES = 0;
    /** 已戒酒 */
    @Transient
    public static final int DRINK_STATUS_NO = 1;

    @Transient
    /** 饮酒频率0：从不； 1：偶尔；2；经常；3：每天 */
    public static final int DRINK_FREQUENCY_NO = 0;

    @Transient
    /** 饮酒频率0：从不； 1：偶尔；2；经常；3：每天 */
    public static final int DRINK_STATUS_SOMETIME = 1;

    @Transient
    /** 饮酒频率0：从不； 1：偶尔；2；经常；3：每天 */
    public static final int DRINK_STATUS_OFTEN = 2;

    @Transient
    /** 饮酒频率0：从不； 1：偶尔；2；经常；3：每天 */
    public static final int DRINK_STATUS_EVERYDAY = 3;

    public String getDrinkStatus() {
        return this.drinkStatus;
    }

    public void setDrinkStatus(String drinkStatus) {
        this.drinkStatus = drinkStatus;
    }

    public Integer getFrequency() {
        return this.frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public String getPerdayNum() {
        return this.perdayNum;
    }

    public void setPerdayNum(String perdayNum) {
        this.perdayNum = perdayNum;
    }

    public String getDrinkStart() {
        return this.drinkStart;
    }

    public void setDrinkStart(String drinkStart) {
        this.drinkStart = drinkStart;
    }

    public String getStopAge() {
        return this.stopAge;
    }

    public void setStopAge(String stopAge) {
        this.stopAge = stopAge;
    }

    public MSelectOrOthers getWines() {
        return this.wines;
    }

    public void setWines(MSelectOrOthers wines) {
        this.wines = wines;
    }

    @Override
    public String toString() {
        return "MDrink{" + "frequency=" + this.frequency + ", perdayNum='" + this.perdayNum + '\'' + ", drinkStart='" + this.drinkStart + '\''
                + ", stopAge='" + this.stopAge + '\'' + ", drinkStatus='" + this.drinkStatus + '\'' + ", wines=" + this.wines + '}';
    }
}