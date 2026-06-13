package com.naiterui.ehp.bs.patient.vo.patient;

/**
 * 获取B2C 患者积分优惠券和账户余额
 * @author wangzehao
 * @since 1.0.0
 */
public class B2cInfo implements java.io.Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -1736219730503722126L;

    /**
     * 积分数
     */
    private int points;

    /**
     * 优惠卷数
     */
    private int coupons;

    /**
     * 账户余额
     */
    private String acounts;

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getCoupons() {
        return coupons;
    }

    public void setCoupons(int coupons) {
        this.coupons = coupons;
    }

    public String getAcounts() {
        return acounts;
    }

    public void setAcounts(String acounts) {
        this.acounts = acounts;
    }

}
