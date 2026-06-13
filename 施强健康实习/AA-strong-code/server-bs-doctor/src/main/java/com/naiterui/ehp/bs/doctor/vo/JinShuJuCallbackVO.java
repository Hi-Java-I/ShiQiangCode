package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import com.alibaba.fastjson.annotation.JSONField;

/**
 * 金数据问卷回调VO
 * @author wangchuan
 * @since
 */
public class JinShuJuCallbackVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1214069971385188519L;

    /** 问卷调查表唯一标识 */
    private String form;

    /**
     * 问卷调查表名
     */
    @JSONField(name = "form_name")
    // @JsonProperty("form_name")
    private String formName;

    private JinShuJuEntry entry;

    public class JinShuJuEntry implements Serializable {
        /**
         * 字段或域定义：<code>serialVersionUID</code>
         */
        private static final long serialVersionUID = 2074226963328800944L;

        /** 扩展属性 */
        @JSONField(name = "x_field_1")
        // @JsonProperty("x_field_1")
        private String extendAttr;

        public String getExtendAttr() {
            return extendAttr;
        }

        public void setExtendAttr(String extendAttr) {
            this.extendAttr = extendAttr;
        }
        @Override
        public String toString() {
            return "JinShuJuEntry [extendAttr=" + extendAttr + "]";
        }
    }

    public String getForm() {
        return form;
    }

    public void setForm(String form) {
        this.form = form;
    }

    public JinShuJuEntry getEntry() {
        return entry;
    }

    public void setEntry(JinShuJuEntry entry) {
        this.entry = entry;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    @Override
    public String toString() {
        return "JinShuJuCallbackVO [form=" + form + ", formName=" + formName + ", entry=" + entry + "]";
    }
}
