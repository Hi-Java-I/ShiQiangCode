package com.naiterui.ehp.bs.patient.prodocl.crm;

import java.io.Serializable;
import java.util.Date;

public class SynBaseInfo implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -4076033184159622327L;

    private String sign;

    private String orderid;

    private Integer orderStatus;

    private Date timestamp;

    private SynOrderInfo order;

    public String getSign() {
        return this.sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getOrderid() {
        return this.orderid;
    }

    public void setOrderid(String orderid) {
        this.orderid = orderid;
    }

    public Integer getOrderStatus() {
        return this.orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Date getTimestamp() {
        return this.timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public SynOrderInfo getOrder() {
        return this.order;
    }

    public void setOrder(SynOrderInfo order) {
        this.order = order;
    }

    @Override
    public String toString() {
        return "SynBaseInfo [sign=" + this.sign + ", orderid=" + this.orderid + ", orderStatus=" + this.orderStatus + ", timestamp=" + this.timestamp
                + ", order=" + this.order + "]";
    }

}
