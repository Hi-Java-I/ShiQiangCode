package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表VO
 * @author jiaozhenchao
 * @since V2.7.1
 */
@ApiModel(value = "JinShuJuScaleVO", description = "金数据表单问题答案")
public class ScaleVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7605781448195126968L;

    @ApiModelProperty(value = "问题")
    /** 问题 */
    private String question;

    @ApiModelProperty(value = "问题类型:1.大标题 2.文本 3.文件/图片 4.矩阵 5.表格")
    /** 问题类型:1.大标题 2.文本 3.文件/图片 4.矩阵 5.表格 */
    private int type;

    @ApiModelProperty(value = "普通答案")
    /** 普通答案 */
    private List<String> answers;

    @ApiModelProperty(value = "表格类型答案")
    /** 表格类型答案 */
    private TableAnswerVO table;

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

    public TableAnswerVO getTable() {
        return table;
    }

    public void setTable(TableAnswerVO table) {
        this.table = table;
    }

}
