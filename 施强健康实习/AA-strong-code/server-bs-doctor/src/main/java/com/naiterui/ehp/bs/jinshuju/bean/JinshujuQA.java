package com.naiterui.ehp.bs.jinshuju.bean;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

/**
 * 金数据表单问答信息
 */
@Data
public class JinshujuQA {

    /**
     * 金数据field对应key
     */
    @JsonIgnore
    private String filed;

    /**
     * 问题
     */
    private String question;

    /**
     * 问题类型:1.单选框，2.复选框，3.下拉框，4.日期，5.Email，6.数字，7.电话，8.多行文本，9.单行文本
     */
    private int type;

    /**
     * 普通答案
     */
    private List<String> answers;

    /**
     * 表格类型答案
     */
    private JinshujuTable table;

    public JinshujuQA(String filed, String question) {
        this.filed = filed;
        this.question = question;
    }

}
