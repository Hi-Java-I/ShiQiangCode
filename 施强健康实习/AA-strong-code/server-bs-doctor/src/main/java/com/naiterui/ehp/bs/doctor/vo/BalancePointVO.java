package com.naiterui.ehp.bs.doctor.vo;



/**
 * 
  * @Description 提现记录VO
 */
public class BalancePointVO implements java.io.Serializable {

    private static final long serialVersionUID = 3493775965388608065L;

    private long id;

    private String applyTime; //申请时间
    private String applyName; //申请人
    private int point; //提现积分
    private int extraMoney; //提现金额 分
    private String bankName; //开户银行
    private String bankCardNum; //开户账号
    private String bankAccount; //账户名
    private int examStatus; //审核状态(0待审核；1,客服审核通过；2,客服核不通过；3,财务审核通过；4,财务审核不通过；5,人工扣减；6,废单)
    private String examJobNum; //审核工号
    private String examTime; //审核时间
    private int settleStatus; //结算状态(0,待处理；1,已打款；2,转账失败)
    private String settleTime; //结算确认时间
    private String settleJobNum; //结算确认工号
    private String color; //前端显示的状态颜色 16进制值  如#cc3300

    private long doctorId; //申请人ID
    private String reason;//审核状态字符串和 审核不过的理由

    private String applyTimeMonthKey;//记录按月份分组标识用，如：2014-05

    public String getApplyTimeMonthKey() {
        return applyTimeMonthKey;
    }

    public void setApplyTimeMonthKey(String applyTimeMonthKey) {
        this.applyTimeMonthKey = applyTimeMonthKey;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(String applyTime) {
        this.applyTime = applyTime;
    }

    public String getApplyName() {
        return applyName;
    }

    public void setApplyName(String applyName) {
        this.applyName = applyName;
    }

    public int getPoint() {
        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }


    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBankCardNum() {
        return bankCardNum;
    }

    public void setBankCardNum(String bankCardNum) {
        this.bankCardNum = bankCardNum;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public int getExamStatus() {
        return examStatus;
    }

    public void setExamStatus(int examStatus) {
        this.examStatus = examStatus;
    }

    public String getExamJobNum() {
        return examJobNum;
    }

    public void setExamJobNum(String examJobNum) {
        this.examJobNum = examJobNum;
    }

    public String getExamTime() {
        return examTime;
    }

    public void setExamTime(String examTime) {
        this.examTime = examTime;
    }

    public int getSettleStatus() {
        return settleStatus;
    }

    public void setSettleStatus(int settleStatus) {
        this.settleStatus = settleStatus;
    }

    public String getSettleTime() {
        return settleTime;
    }

    public void setSettleTime(String settleTime) {
        this.settleTime = settleTime;
    }

    public String getSettleJobNum() {
        return settleJobNum;
    }

    public void setSettleJobNum(String settleJobNum) {
        this.settleJobNum = settleJobNum;
    }

    public long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(long doctorId) {
        this.doctorId = doctorId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getExtraMoney() {
        return extraMoney;
    }

    public void setExtraMoney(int extraMoney) {
        this.extraMoney = extraMoney;
    }
}