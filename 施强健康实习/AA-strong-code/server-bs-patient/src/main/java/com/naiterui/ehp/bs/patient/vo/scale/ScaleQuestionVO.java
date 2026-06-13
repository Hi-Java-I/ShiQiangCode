package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表问题详情VO
 */
@ApiModel(value = "ScaleQuestionVO", description = "量表问题详情VO")
public class ScaleQuestionVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6694058704284561909L;

    public static final int QUESTION_NOT_REQUIRED = 1;
    public static final int QUESTION_REQUIRED = 2;

    /**
     * question : 对阴茎勃起及维持勃起信心如何
     * index : 0
     * type : 1
     * required : 1
     * options :
     * [{"option":"无","index":0,"point":0},{"option":"很低","index":1,"point":1},{"option":"低","index":2,"point":2},{"option":"中等","index":3,"point":3},{"option":"高","index":4,"point":4},{"option":"很高","index":5,"point":5}]
     */

    @ApiModelProperty(value = "问题")
    private String question;
    @ApiModelProperty(value = "问题描述")
    private String desc;
    @ApiModelProperty(value = "索引")
    private int index;
    @ApiModelProperty(value = "问题类型：1-单选，2-多选")
    private int type;
    @ApiModelProperty(value = "是否必填：0-否，1-是")
    private int required;
    @ApiModelProperty(value = "是否特殊显示：0-否，1-是")
    private int specialShow;
    @ApiModelProperty(value = "选项")
    private List<ScaleOptionVO> options;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getRequired() {
        return required;
    }

    public void setRequired(int required) {
        this.required = required;
    }

    public List<ScaleOptionVO> getOptions() {
        return options;
    }

    public void setOptions(List<ScaleOptionVO> options) {
        this.options = options;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public int getSpecialShow() {
        return specialShow;
    }

    public void setSpecialShow(int specialShow) {
        this.specialShow = specialShow;
    }

}
