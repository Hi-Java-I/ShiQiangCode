package com.naiterui.ehp.bs.patient.vo.patient;

/**
 * 积分详细信息
 * @author wangzehao
 * @since 1.0.0
 */
public class PointList implements java.io.Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 5112283636989213379L;

    /**
     * 积分id
     */
    private Long pointId;

    /**
     * 积分类型1-消费积分
     */
    private Integer pointType;

    /**
     * 积分来源（业务渠道）3-患者app
     */
    private Integer source;

    /**
     * 未知
     */
    private String sink;

    /**
     * 积分数
     */
    private String fee;

    private String createDate;

    /**
     * 积分说明字段或域定义：<code>integralExplain</code>
     */
    private String integralExplain;

    public Long getPointId() {
        return pointId;
    }

    public void setPointId(Long pointId) {
        this.pointId = pointId;
    }

    public Integer getPointType() {
        return pointType;
    }

    public void setPointType(Integer pointType) {
        this.pointType = pointType;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public String getSink() {
        return sink;
    }

    public void setSink(String sink) {
        this.sink = sink;
    }

    public String getFee() {
        return fee;
    }

    public void setFee(String fee) {
        this.fee = fee;
    }

    public String getCreateDate() {
        return createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public String getIntegralExplain() {
        return integralExplain;
    }

    public void setIntegralExplain(String integralExplain) {
        this.integralExplain = integralExplain;
    }

}
