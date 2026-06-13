package com.naiterui.ehp.bs.patient.vo.patient;

/**
 * 患者积分
 * @author wangzehao
 * @since 1.0.0
 */
public class Balance implements java.io.Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 554805548698146406L;

    /**
     * 总积分
     */
    private int totalBalance;

    /**
     * 积分时间
     */
    private String date;

    /**
     * 积分类型1-消费积分
     */
    private Integer pointType;

    /**
     * 积分数量
     */
    private String num;
    /**
     * 积分说明
     */
    private String integralExplain;

    public Balance() {
    }

    public Balance(int totalBalance, String date, Integer pointType, String num, String integralExplain) {
        this.totalBalance = totalBalance;
        this.date = date;
        this.pointType = pointType;
        this.num = num;
        this.integralExplain = integralExplain;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getPointType() {
        return pointType;
    }

    public void setPointType(Integer pointType) {
        this.pointType = pointType;
    }

    public String getNum() {
        return num;
    }

    public void setNum(String num) {
        this.num = num;
    }

    public int getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(int totalBalance) {
        this.totalBalance = totalBalance;
    }

    public String getIntegralExplain() {
        return integralExplain;
    }

    public void setIntegralExplain(String integralExplain) {
        this.integralExplain = integralExplain;
    }
}
