package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
import java.util.List;

public class InitConfigVo implements Serializable {
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = -8936055976683882548L;
    // 客服电话
    private String customerServPhone; // service numbe
    // 服药时间
    private String medicineEatTime;
    // 购药单位
    private String medicineUnit;
    // 用法
    private String medicineDirection;
    // 医生勿扰提示语
    private List<String> distrubList;
    // app分享主题
    private String appSpreadTitle;
    // app分享医生内容
    private String appSpreadDrContent;
    // app分享患者内容
    private String appSpreadPtContent;
    // 大白云诊客服时间
    private String serverTime;

    private String ptDisabledContent;// 患者账号禁用内容

    // 推荐用药默认有效期
    private Integer expirationDefault;
    // 推荐用药最大有效期
    private Integer expirationMax;
    // 推荐用药最小有效期
    private Integer expirationMin;





    public InitConfigVo(String customerServPhone, String medicineEatTime, String medicineUnit, String medicineDirection) {
        super();
        this.customerServPhone = customerServPhone;
        this.medicineEatTime = medicineEatTime;
        this.medicineUnit = medicineUnit;
        this.medicineDirection = medicineDirection;
    }

    public String getCustomerServPhone() {
        return customerServPhone;
    }

    public void setCustomerServPhone(String customerServPhone) {
        this.customerServPhone = customerServPhone;
    }

    public String getMedicineEatTime() {
        return medicineEatTime;
    }

    public void setMedicineEatTime(String medicineEatTime) {
        this.medicineEatTime = medicineEatTime;
    }

    public String getMedicineUnit() {
        return medicineUnit;
    }

    public void setMedicineUnit(String medicineUnit) {
        this.medicineUnit = medicineUnit;
    }

    public String getMedicineDirection() {
        return medicineDirection;
    }

    public void setMedicineDirection(String medicineDirection) {
        this.medicineDirection = medicineDirection;
    }

    public List<String> getDistrubList() {
        return distrubList;
    }

    public void setDistrubList(List<String> distrubList) {
        this.distrubList = distrubList;
    }

    public String getAppSpreadTitle() {
        return appSpreadTitle;
    }

    public void setAppSpreadTitle(String appSpreadTitle) {
        this.appSpreadTitle = appSpreadTitle;
    }

    public String getAppSpreadDrContent() {
        return appSpreadDrContent;
    }

    public void setAppSpreadDrContent(String appSpreadDrContent) {
        this.appSpreadDrContent = appSpreadDrContent;
    }

    public String getAppSpreadPtContent() {
        return appSpreadPtContent;
    }

    public void setAppSpreadPtContent(String appSpreadPtContent) {
        this.appSpreadPtContent = appSpreadPtContent;
    }

    public String getPtDisabledContent() {
        return ptDisabledContent;
    }

    public void setPtDisabledContent(String ptDisabledContent) {
        this.ptDisabledContent = ptDisabledContent;
    }

    /**
     * @return String 取得域 serverTime 的方法。
     */
    public String getServerTime() {
        return serverTime;
    }

    /**
     * @param serverTime 对域 serverTime 的设置方法.
     */
    public void setServerTime(String serverTime) {
        this.serverTime = serverTime;
    }

    /**
     * @return Integer 取得域 expirationDefault 的方法。
     */
    public Integer getExpirationDefault() {
        return expirationDefault;
    }

    /**
     * @param expirationDefault 对域 expirationDefault 的设置方法.
     */
    public void setExpirationDefault(Integer expirationDefault) {
        this.expirationDefault = expirationDefault;
    }

    /**
     * @return Integer 取得域 expirationMax 的方法。
     */
    public Integer getExpirationMax() {
        return expirationMax;
    }

    /**
     * @param expirationMax 对域 expirationMax 的设置方法.
     */
    public void setExpirationMax(Integer expirationMax) {
        this.expirationMax = expirationMax;
    }

    /**
     * @return Integer 取得域 expirationMin 的方法。
     */
    public Integer getExpirationMin() {
        return expirationMin;
    }

    /**
     * @param expirationMin 对域 expirationMin 的设置方法.
     */
    public void setExpirationMin(Integer expirationMin) {
        this.expirationMin = expirationMin;
    }

}
