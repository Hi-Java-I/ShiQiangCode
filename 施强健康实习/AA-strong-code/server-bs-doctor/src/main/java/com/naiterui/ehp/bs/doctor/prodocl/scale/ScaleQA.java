package com.naiterui.ehp.bs.doctor.prodocl.scale;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 量表VO
 * @author wangchuan
 * @since V1.0.0
 */
public class ScaleQA {

    /** 金数据field对应key */
    @JsonIgnore
    private String filed;

    /** 问题 */
    private String question;

    /** 问题类型:1.大标题 2.文本 3.文件/图片 4.矩阵 5.表格 */
    private int type;

    /** 普通答案 */
    private List<String> answers;

    /** 表格类型答案 */
    private TableAnswer table;

    /** 问题类型:1.大标题 2.文本 3.文件/图片 */
    public static final int QUESTION_TYPE_TITLE = 1;
    /** 问题类型:1.大标题 2.文本 3.文件/图片 */
    public static final int QUESTION_TYPE_TEXT = 2;
    /** 问题类型:1.大标题 2.文本 3.文件/图片 */
    public static final int QUESTION_TYPE_IMAGE = 3;
    /** 矩阵填空、矩阵单选 */
    public static final int QUESTION_TYPE_MATRIX = 4;
    /** 表格 */
    public static final int QUESTION_TYPE_TABLE = 5;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getAnswers() {
        return answers;
    }

    public void setAnswers(List<String> answers) {
        this.answers = answers;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getFiled() {
        return filed;
    }

    public void setFiled(String filed) {
        this.filed = filed;
    }

    public TableAnswer getTable() {
        return table;
    }

    public void setTable(TableAnswer table) {
        this.table = table;
    }
}
