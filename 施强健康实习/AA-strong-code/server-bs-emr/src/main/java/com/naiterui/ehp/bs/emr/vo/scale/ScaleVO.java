package com.naiterui.ehp.bs.emr.vo.scale;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表VO
 *
 * @author wangchuan
 * @since V1.0.0
 */
@ApiModel(value = "JinShuJuScaleVO", description = "金数据表单问题答案")
public class ScaleVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7605781448195126968L;

    /** 问题 */
    @ApiModelProperty(value = "问题")
    private String question;

    /**
     * 问题类型:1.大标题 2.文本 3.文件/图片 4.矩阵 5.表格
     */
    @ApiModelProperty(value = "问题类型:1.大标题 2.文本 3.文件/图片 4.矩阵 5.表格")
    private Integer type;

    /**
     * 普通答案
     */
    @ApiModelProperty(value = "普通答案")
    private List<String> answers;

    /**
     * 表格类型答案
     */
    @ApiModelProperty(value = "表格类型答案")
    private TableAnswerVO table;

    public String getQuestion() {
        return this.question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getAnswers() {
        return this.answers;
    }

    public void setAnswers(List<String> answers) {
        this.answers = answers;
    }

    public Integer getType() {
        return this.type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public TableAnswerVO getTable() {
        return this.table;
    }

    public void setTable(TableAnswerVO table) {
        this.table = table;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
