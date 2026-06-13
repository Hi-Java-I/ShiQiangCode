package com.naiterui.ehp.bs.cms.modules.supervision.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/18
 * @Description:
 */
public enum UnitSubjectEnum {
    INTERNAL_MEDICINE("03","内科"),
    OBSTETRICS_GYNECOLOGY("05","妇产科"),
    CHINESE_MEDICINE("50","中医科"),
    SURGICAL("04","外科"),
    PSYCHIATRY("15","精神科");

    private String code;
    private String name;

    UnitSubjectEnum(String code, String name) {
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

    /**
     * 获取所有科目
     * @return
     */
    public static List<SubjectEnum> allCodeAndName(){
        List<SubjectEnum> stringList = new ArrayList<>();
        for (SubjectEnum value : SubjectEnum.values()) {
            stringList.add(value);
        }
        return stringList;
    }
}