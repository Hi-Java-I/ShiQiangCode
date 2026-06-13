package com.naiterui.ehp.bs.doctor.vo;

/**
 * Created by 王泽浩 on 2016/9/23.
 * 结算主体VO
 */
public class EHospitalVo implements java.io.Serializable {
    private Integer id;
    private String name;
    private Float adminFeeRate;
    private Integer isEnable;

    public EHospitalVo() {
    }

    public EHospitalVo(Integer id, String name, Float adminFeeRate, Integer isEnable) {
        this.id = id;
        this.name = name;
        this.adminFeeRate = adminFeeRate;
        this.isEnable = isEnable;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Float getAdminFeeRate() {
        return adminFeeRate;
    }

    public void setAdminFeeRate(Float adminFeeRate) {
        this.adminFeeRate = adminFeeRate;
    }

    public Integer getIsEnable() {
        return isEnable;
    }

    public void setIsEnable(Integer isEnable) {
        this.isEnable = isEnable;
    }

    @Override
    public String toString() {
        return "EHospitalVo{" + "id=" + id + ", name='" + name + '\'' + ", adminFeeRate=" + adminFeeRate + ", isEnable=" + isEnable + '}';
    }

}
