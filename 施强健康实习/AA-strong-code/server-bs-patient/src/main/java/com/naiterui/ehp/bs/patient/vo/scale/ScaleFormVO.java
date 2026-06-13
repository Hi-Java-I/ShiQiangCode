package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.List;

/**
 * 金数据表单结构VO
 * @author wangchuan
 * @since V2.19.0
 */
public class ScaleFormVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 3528479138476121902L;

    /**
     * 表单唯一标识
     */
    private String form;

    /**
     * 表单名
     */
    private String name;

    /**
     * 表单描述
     */
    private String description;

    /**
     * 表单问题列表
     */
    List<Object> fields;

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Object> getFields() {
        return fields;
    }

    public void setFields(List<Object> fields) {
        this.fields = fields;
    }
}
