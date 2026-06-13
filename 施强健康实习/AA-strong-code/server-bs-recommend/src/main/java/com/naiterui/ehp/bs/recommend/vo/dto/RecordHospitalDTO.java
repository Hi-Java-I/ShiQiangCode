package com.naiterui.ehp.bs.recommend.vo.dto;

/**
 * 备案医院VO
 * @author Amber 
 * @since 1.0.0
 */
public class RecordHospitalDTO {

    /**
     * id：<code>id</code>
     */
    private Integer id;
    /**
     * 医院名：<code>name</code>
     */
    private String name;

    /**
     * @return Integer 取得域 id 的方法。
     */
    public Integer getId() {
        return id;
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
        return name;
    }

    /**
     * @param name 对域 name 的设置方法.
     */
    public void setName(String name) {
        this.name = name;
    }
}
