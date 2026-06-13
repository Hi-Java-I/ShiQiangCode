package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import com.google.common.base.MoreObjects;

/**
 * 备案医院VO
 * @author Amber 
 * @since 1.0.0
 */
public class RecordHospitalVO implements Serializable{

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -3347629714842740903L;

    /**
     * id：<code>id</code>
     */
    private Integer id;
    /**
     * 医院名：<code>name</code>
     */
    private String name;

    public RecordHospitalVO(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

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

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("id", id).add("name", name).toString();
    }
}
