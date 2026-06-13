package com.naiterui.ehp.bs.patient.vo.common;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bs.patient.vo.doctor.ServiceVo;

public class InitDataVO implements Serializable {

    public static final String SERVER_TIME_NAME = "serverTime";
    public static final String CANCEL_DETAIL_LIST_NAME = "cancelDetailList";
    public static final String CUSTOMER_SERV_PHONE_NAME = "customerServPhone";

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1636376826381029607L;

    private LimitValueVO limitValue;

    private String customerServPhone;

    private String serverTime;

    private List<Map<String, Object>> cancelDetailList;

    private List<ServiceVo> service;

    private Map<String, Object> defaultReq;

    public LimitValueVO getLimitValue() {
        return this.limitValue;
    }

    public void setLimitValue(LimitValueVO limitValue) {
        this.limitValue = limitValue;
    }

    public String getCustomerServPhone() {
        return this.customerServPhone;
    }

    public void setCustomerServPhone(String customerServPhone) {
        this.customerServPhone = customerServPhone;
    }

    public String getServerTime() {
        return this.serverTime;
    }

    public void setServerTime(String serverTime) {
        this.serverTime = serverTime;
    }

    public List<Map<String, Object>> getCancelDetailList() {
        return this.cancelDetailList;
    }

    public void setCancelDetailList(List<Map<String, Object>> cancelDetailList) {
        this.cancelDetailList = cancelDetailList;
    }

    public List<ServiceVo> getService() {
        return this.service;
    }

    public void setService(List<ServiceVo> service) {
        this.service = service;
    }

    public Map<String, Object> getDefaultReq() {
        return this.defaultReq;
    }

    public void setDefaultReq(Map<String, Object> defaultReq) {
        this.defaultReq = defaultReq;
    }

}
