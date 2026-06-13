package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 医生诊金设置VO<p>
 * 第一期支持图文问诊费用设置，以后会扩展电话、视频等问诊费用设置
 * @author Amber
 * @since 1.0.0
 */
public class DoctorChargeVO implements Serializable {
    /**
     * 收费开启：<code>STATUS_OPEN</code>
     */
    public static final int STATUS_OPEN = 1;
    /**
     * 收费关闭：<code>STATUS_CLOSE</code>
     */
    public static final int STATUS_CLOSE = 0;
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7973957358878402197L;
    /**
     * 医生id：<code>doctorId</code>
     */
    private Long doctorId;
    /**
     * 收费开关，0：关；1：开<code>open</code>
     */
    private Integer open;
    /**
     * 当前收费价：<code>currentCharge</code>
     */
    private Integer currentCharge;
    /**
     * 最低收费价-配置数据，不同职级最低值不同：<code>minCharge</code>
     */
    private Integer minCharge;
    /**
     * 最高收费价-配置数据，不同职级最高值不同：<code>maxCharge</code>
     */
    private Integer maxCharge;
    /**
     * 收费描述：<code>chargeDesc</code>
     */
    private String chargeDesc;
    /**
     * 可选费用值：<code>charges</code>
     */
    private List<Integer> charges;
    /**
     * 收费单位描述：<code>chargeUnit</code>
     */
    private String chargeUnit;
    
    /**
     * 出诊状态
     */
    private Integer status;

    /**
     * @return Integer 取得域 open 的方法。
     */
    public Integer getOpen() {
        return open;
    }

    /**
     * @param open 对域 open 的设置方法.
     */
    public void setOpen(Integer open) {
        this.open = open;
    }

    /**
     * @return Integer 取得域 currentCharge 的方法。
     */
    public Integer getCurrentCharge() {
        return currentCharge;
    }

    /**
     * @param currentCharge 对域 currentCharge 的设置方法.
     */
    public void setCurrentCharge(Integer currentCharge) {
        this.currentCharge = currentCharge;
    }

    /**
     * @return Integer 取得域 minCharge 的方法。
     */
    public Integer getMinCharge() {
        return minCharge;
    }

    /**
     * @param minCharge 对域 minCharge 的设置方法.
     */
    public void setMinCharge(Integer minCharge) {
        this.minCharge = minCharge;
    }

    /**
     * @return Integer 取得域 maxCharge 的方法。
     */
    public Integer getMaxCharge() {
        return maxCharge;
    }

    /**
     * @param maxCharge 对域 maxCharge 的设置方法.
     */
    public void setMaxCharge(Integer maxCharge) {
        this.maxCharge = maxCharge;
    }

    /**
     * @return String 取得域 chargeDesc 的方法。
     */
    public String getChargeDesc() {
        return chargeDesc;
    }

    /**
     * @param chargeDesc 对域 chargeDesc 的设置方法.
     */
    public void setChargeDesc(String chargeDesc) {
        this.chargeDesc = chargeDesc;
    }

    /**
     * @return Long 取得域 doctorId 的方法。
     */
    public Long getDoctorId() {
        return doctorId;
    }

    /**
     * @param doctorId 对域 doctorId 的设置方法.
     */
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * @return List<Integer> 取得域 charges 的方法。
     */
    public List<Integer> getCharges() {
        return charges;
    }

    /**
     * @param charges 对域 charges 的设置方法.
     */
    public void setCharges(List<Integer> charges) {
        this.charges = charges;
    }

    /**
     * @return String 取得域 chargeUnit 的方法。
     */
    public String getChargeUnit() {
        return chargeUnit;
    }

    /**
     * @param chargeUnit 对域 chargeUnit 的设置方法.
     */
    public void setChargeUnit(String chargeUnit) {
        this.chargeUnit = chargeUnit;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
    
}
