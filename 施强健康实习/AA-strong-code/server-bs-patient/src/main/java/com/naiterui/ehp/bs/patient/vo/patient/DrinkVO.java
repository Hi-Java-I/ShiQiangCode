package com.naiterui.ehp.bs.patient.vo.patient;

import java.io.Serializable;

/**
 * 患者饮酒信息VO

 * @version 2015年6月26日 上午11:16:00 by Amber
 */
public class DrinkVO implements Serializable {
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = 5130581449945489987L;
    /**
     * 饮酒频率 1：偶尔；2；经常；3：每天
     */
    private String frequency;
    private String perdayNum;
    private String drinkStart;
    private String stopAge;
    private SelectOrOthersVO wines;

    public String getFrequency() {
        return this.frequency == null ? "" : this.frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getPerdayNum() {
        return this.perdayNum == null ? "" : this.perdayNum;
    }

    public void setPerdayNum(String perdayNum) {
        this.perdayNum = perdayNum;
    }

    public String getDrinkStart() {
        return this.drinkStart == null ? "" : this.drinkStart;
    }

    public void setDrinkStart(String drinkStart) {
        this.drinkStart = drinkStart;
    }

    public String getStopAge() {
        return this.stopAge == null ? "" : this.stopAge;
    }

    public void setStopAge(String stopAge) {
        this.stopAge = stopAge;
    }

    public SelectOrOthersVO getWines() {
        return this.wines;
    }

    public void setWines(SelectOrOthersVO wines) {
        this.wines = wines;
    }

}
