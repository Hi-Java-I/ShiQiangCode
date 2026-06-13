package com.naiterui.ehp.bs.patient.prodocl.scale;

import java.util.List;

/**
 * 表格列
 * @author wangchuan
 * @since V1.0.0
 */
public class AnswerResult {

    public static final int CHOICE_CHOOSE_NO = 0;
    public static final int CHOICE_CHOOSE_YES = 1;

    /** 行标题 */
    private String title;

    /** 表格值 */
    private List<String> value;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getValue() {
        return value;
    }

    public void setValue(List<String> value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "AnswerResult [title=" + title + ", value=" + value + "]";
    }
}