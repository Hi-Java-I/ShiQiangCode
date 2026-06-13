package com.naiterui.ehp.bs.patient.prodocl.crm;

import java.io.Serializable;
import java.util.Date;

public class SynOrderInfo implements Serializable {

    public static final Integer DOCTOR_CANCEL = 8001;
    public static final Integer PATIENT_CANCLE = 8002;
    public static final Integer SYS_CANCEL = 8003;

    public static final Integer NON_PAY_DESCRIBE = 1032;
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4262236632986100556L;
    private Date reserveTime;
    private Date orderTime;
    private String orderPrice;
    private String refundAccount;
    private String drName;
    private String drId;
    private String patientName;
    private String patientId;
    private Integer patientSex;
    private Integer patientAge;
    private String patientMobile;
    private String payOrderSn;
    private Integer payType;
    private Integer payStatus;
    private Integer isRefund;
    private String cancelName;
    private Integer cancelDescribe;
    private String conditionDescribe;
    private Integer cancelType;

    public Date getReserveTime() {

        return this.reserveTime;
    }

    public void setReserveTime(Date reserveTime) {
        this.reserveTime = reserveTime;
    }

    public Date getOrderTime() {
        return this.orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    public String getOrderPrice() {
        return this.orderPrice;
    }

    public void setOrderPrice(String orderPrice) {
        this.orderPrice = orderPrice;
    }

    public String getRefundAccount() {
        return this.refundAccount;
    }

    public void setRefundAccount(String refundAccount) {
        this.refundAccount = refundAccount;
    }

    public String getDrName() {
        return this.drName;
    }

    public void setDrName(String drName) {
        this.drName = drName;
    }

    public String getDrId() {
        return this.drId;
    }

    public void setDrId(String drId) {
        this.drId = drId;
    }

    public String getPatientName() {
        return this.patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientId() {
        return this.patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public Integer getPatientSex() {
        return this.patientSex;
    }

    public void setPatientSex(Integer patientSex) {
        this.patientSex = patientSex;
    }

    public Integer getPatientAge() {
        return this.patientAge;
    }

    public void setPatientAge(Integer patientAge) {
        this.patientAge = patientAge;
    }

    public String getPatientMobile() {
        return this.patientMobile;
    }

    public void setPatientMobile(String patientMobile) {
        this.patientMobile = patientMobile;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }

    public Integer getIsRefund() {
        return this.isRefund;
    }

    public void setIsRefund(Integer isRefund) {
        this.isRefund = isRefund;
    }

    public String getCancelName() {
        return this.cancelName;
    }

    public void setCancelName(String cancelName) {
        this.cancelName = cancelName;
    }

    public Integer getCancelDescribe() {
        return this.cancelDescribe;
    }

    public void setCancelDescribe(Integer cancelDescribe) {
        this.cancelDescribe = cancelDescribe;
    }

    public String getConditionDescribe() {
        return this.conditionDescribe;
    }

    public void setConditionDescribe(String conditionDescribe) {
        this.conditionDescribe = conditionDescribe;
    }

    public Integer getCancelType() {
        return this.cancelType;
    }

    public void setCancelType(Integer cancelType) {
        this.cancelType = cancelType;
    }

    public String getPayOrderSn() {
        return this.payOrderSn;
    }

    public void setPayOrderSn(String payOrderSn) {
        this.payOrderSn = payOrderSn;
    }

    @Override
    public String toString() {
        return "SynOrderInfo [reserveTime=" + this.reserveTime + ", orderTime=" + this.orderTime + ", orderPrice=" + this.orderPrice
                + ", refundAccount=" + this.refundAccount + ", drName=" + this.drName + ", drId=" + this.drId + ", patientName=" + this.patientName
                + ", patientId=" + this.patientId + ", patientSex=" + this.patientSex + ", patientAge=" + this.patientAge + ", patientMobile="
                + this.patientMobile + ", payOrderSn=" + this.payOrderSn + ", payType=" + this.payType + ", payStatus=" + this.payStatus
                + ", isRefund=" + this.isRefund + ", cancelName=" + this.cancelName + ", cancelDescribe=" + this.cancelDescribe
                + ", conditionDescribe=" + this.conditionDescribe + ", cancelType=" + this.cancelType + "]";
    }

}
