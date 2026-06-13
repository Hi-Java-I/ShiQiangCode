package com.naiterui.ehp.bs.patient.vo.requestparam;

/**
 * 饮酒档案参数

 * @version 2015年6月26日 上午11:16:00 by Amber
 */
public class DrinkParam {
    /**
     * 饮酒频率0：从不； 1：偶尔；2；经常；3：每天
     */
    private Integer frequency;
    /**
     * <日饮酒量>
     */
    private Integer perdayNum;
    /**
     * <开始饮酒年龄>
     */
    private Integer drinkStart;
    /**
     * <戒酒年龄>
     */
    private Integer stopAge;
    /**
     * <饮酒状态：0未戒酒；1已戒酒>
     */
    private Short drinkStatus;
    /**
     * <酒类>
     */
    private SelectOrOthersParam wines;

    public Short getDrinkStatus() {
        return this.drinkStatus;
    }

    public void setDrinkStatus(Short drinkStatus) {
        this.drinkStatus = drinkStatus;
    }

    public Integer getFrequency() {
        return this.frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    public Integer getPerdayNum() {
        return this.perdayNum;
    }

    public void setPerdayNum(Integer perdayNum) {
        this.perdayNum = perdayNum;
    }

    public Integer getDrinkStart() {
        return this.drinkStart;
    }

    public void setDrinkStart(Integer drinkStart) {
        this.drinkStart = drinkStart;
    }

    public Integer getStopAge() {
        return this.stopAge;
    }

    public void setStopAge(Integer stopAge) {
        this.stopAge = stopAge;
    }

    public SelectOrOthersParam getWines() {
        return this.wines;
    }

    public void setWines(SelectOrOthersParam wines) {
        this.wines = wines;
    }

}
