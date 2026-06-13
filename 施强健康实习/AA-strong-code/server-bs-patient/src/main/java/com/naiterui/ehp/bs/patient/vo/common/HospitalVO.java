package com.naiterui.ehp.bs.patient.vo.common;

/**
 * 医院信息VO
 * <P>File name : HospitalVO.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年9月11日 </P>
 */
public class HospitalVO {
    private Integer id;
    private String name;

    /**
     * @return Integer 取得域 id 的方法。
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return String 取得域 name 的方法。
     */
    public String getName() {
        return this.name;
    }

    /**
     * @param name 对域 name 的设置方法.
     */
    public void setName(String name) {
        this.name = name;
    }

}
