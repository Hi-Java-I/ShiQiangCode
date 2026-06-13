/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

import java.util.Date;

/**
 * 首单5折-推荐优惠VO
 * @author guoyongxiang
 * @since 2.0.0
 */
public class RecomPreferentialVO {

    /*
     * 推荐ID
     */
    private Long recomId;
    /*
     * 患者unionId
     */
    private String unionId;
    /*
     * 是否有活动资格
     */
    private Boolean preferential;
    /*
     * 过期时间
     */
    private Date expireTime;
    /*
     *备注 
     */
    private String remark;

    /**
     * 构造函数
     */
    public RecomPreferentialVO() {
        super();
    }

    /**
     * 构造函数
     * @param recomId
     * @param preferential
     * @param expireTime
     */
    public RecomPreferentialVO(Long recomId, Boolean preferential, Date expireTime, String remark) {
        super();
        this.recomId = recomId;
        this.preferential = preferential;
        this.expireTime = expireTime;
        this.remark = remark;
    }

    /**
     * 构造函数
     * @param recomId
     * @param unionId
     * @param preferential
     * @param expireTime
     */
    public RecomPreferentialVO(Long recomId, String unionId, Boolean preferential, Date expireTime,
            String remark) {
        super();
        this.recomId = recomId;
        this.unionId = unionId;
        this.preferential = preferential;
        this.expireTime = expireTime;
        this.remark = remark;
    }

    /**
     * @return Long 取得域 recomId 的方法。
     */
    public Long getRecomId() {
        return recomId;
    }

    /**
     * @param recomId 对域 recomId 的设置方法.
     */
    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    /**
     * @return String 取得域 unionId 的方法。
     */
    public String getUnionId() {
        return unionId;
    }

    /**
     * @param unionId 对域 unionId 的设置方法.
     */
    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    /**
     * @return Boolean 取得域 preferential 的方法。
     */
    public Boolean getPreferential() {
        return preferential;
    }

    /**
     * @param preferential 对域 preferential 的设置方法.
     */
    public void setPreferential(Boolean preferential) {
        this.preferential = preferential;
    }

    /**
     * @return Date 取得域 expireTime 的方法。
     */
    public Date getExpireTime() {
        return expireTime;
    }

    /**
     * @param expireTime 对域 expireTime 的设置方法.
     */
    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * @return String 取得域 remark 的方法。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * @param remark 对域 remark 的设置方法.
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

}
