package com.naiterui.ehp.bs.patient.vo.requestparam;

/**
 * 吸烟档案参数

 * @version 2015年6月26日 上午12:05:58 by Amber
 */
public class SmokeParam {
    /**
     * <日吸烟量>
     */
    private Integer perdayNum;
    /**
     * <开始吸烟年龄>
     */
    private Integer smokeStart;
    /**
     * 状态：0已戒烟1吸烟2不吸烟
     */
    private Integer status;

    public Integer getPerdayNum() {
        return this.perdayNum;
    }

    public void setPerdayNum(Integer perdayNum) {
        this.perdayNum = perdayNum;
    }

    public Integer getSmokeStart() {
        return this.smokeStart;
    }

    public void setSmokeStart(Integer smokeStart) {
        this.smokeStart = smokeStart;
    }

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

}
