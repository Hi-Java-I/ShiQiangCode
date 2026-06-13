package com.naiterui.ehp.bs.cms.modules.supervision.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description: 业务类型
 */
public enum BusinessTypeEnum {
    GRA_CONSULTATION("1","图文咨询"),
    ONLINE_REFERRAL("4","在线复诊"),
    ONLINE_PRESCRIPTION("5","在线处方");
    
    private String code;
    private String name;

    BusinessTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public static List<String> allCode(){
        List<String> stringList = new ArrayList<>();
        for (BusinessTypeEnum value : BusinessTypeEnum.values()) {
            stringList.add(value.getCode());
        }
        return stringList;
    }
}