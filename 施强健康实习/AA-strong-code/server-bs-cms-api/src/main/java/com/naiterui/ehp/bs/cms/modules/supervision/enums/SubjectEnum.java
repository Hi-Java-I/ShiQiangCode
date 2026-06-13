package com.naiterui.ehp.bs.cms.modules.supervision.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description: 诊疗科目
 */
public enum SubjectEnum {
    INTERNAL_MEDICINE("15","精神科"),
    OBSTETRICS_GYNECOLOGY("50","中医科"),
    CHINESE_MEDICINE("03","内科");
    
    private String code;
    private String name;

    SubjectEnum(String code, String name) {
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

    /**
     * 科目找科目名
     * @return
     */
    public static String codeByName(String name){
        for (SubjectEnum value : SubjectEnum.values()) {
            if(value.getName().equals(name)){
                return value.getCode();
            }
        }
        return "";
    }
    
}