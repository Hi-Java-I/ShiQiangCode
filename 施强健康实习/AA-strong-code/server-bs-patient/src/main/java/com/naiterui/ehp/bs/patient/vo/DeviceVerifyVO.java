/**
 * 
 */
package com.naiterui.ehp.bs.patient.vo;

import java.util.Date;

/**
 * 设备信息
 * @author guoyongxiang
 * @since 1.0.0
 */
public class DeviceVerifyVO {

    private boolean logout;
    private Date loginTime;
    private String model;
    private String loginAddr;

    /**
     * 构造函数
     */
    public DeviceVerifyVO() {
        this.logout = true;
        this.loginTime = new Date();
        this.model = "";
        this.loginAddr = "";
    }

    /**
     * 构造函数
     * @param logout
     * @param loginTime
     * @param model
     * @param loginAddr
     */
    public DeviceVerifyVO(boolean logout, Date loginTime, String model, String loginAddr) {
        super();
        this.logout = logout;
        this.loginTime = loginTime;
        this.model = model;
        this.loginAddr = loginAddr;
    }

    /**
     * @return boolean 取得域 logout 的方法。
     */
    public boolean isLogout() {
        return logout;
    }

    /**
     * @param logout 对域 logout 的设置方法.
     */
    public void setLogout(boolean logout) {
        this.logout = logout;
    }

    /**
     * @return Date 取得域 loginTime 的方法。
     */
    public Date getLoginTime() {
        return loginTime;
    }

    /**
     * @param loginTime 对域 loginTime 的设置方法.
     */
    public void setLoginTime(Date loginTime) {
        this.loginTime = loginTime;
    }

    /**
     * @return String 取得域 model 的方法。
     */
    public String getModel() {
        return model;
    }

    /**
     * @param model 对域 model 的设置方法.
     */
    public void setModel(String model) {
        this.model = model;
    }

    /**
     * @return String 取得域 loginAddr 的方法。
     */
    public String getLoginAddr() {
        return loginAddr;
    }

    /**
     * @param loginAddr 对域 loginAddr 的设置方法.
     */
    public void setLoginAddr(String loginAddr) {
        this.loginAddr = loginAddr;
    }
}
