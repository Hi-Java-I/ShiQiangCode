/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.util.Date;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 推荐用药周期VO
 *

 * @since 2.19
 */
public class RecomDrugCycleVO {

    private Long recommendId;

    private Long skuId;
    // 用药周期，向上取整结果
    private Integer drugCycle;

    private Long patientId;

    private Long doctorId;

    //订单ID
    private Long baseOrderId;
    //当前时间
    private Date nowDate;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getBaseOrderId() {
        return baseOrderId;
    }

    public void setBaseOrderId(Long baseOrderId) {
        this.baseOrderId = baseOrderId;
    }

    public Date getNowDate() {
        return nowDate;
    }

    public void setNowDate(Date nowDate) {
        this.nowDate = nowDate;
    }

    public RecomDrugCycleVO() {
        super();
    }

    public Long getRecommendId() {
        return recommendId;
    }

    public Long getSkuId() {
        return skuId;
    }

    public Integer getDrugCycle() {
        return drugCycle;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public void setDrugCycle(Integer drugCycle) {
        this.drugCycle = drugCycle;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
