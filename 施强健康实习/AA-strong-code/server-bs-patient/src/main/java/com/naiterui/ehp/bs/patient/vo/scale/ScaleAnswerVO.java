package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 量表回执详情
 * Created by mudou on 2017/6/17.
 */
@ApiModel(value = "ScaleAnswerVO", description = "量表回执")
public class ScaleAnswerVO implements Serializable {

    /**
     * 是否特殊展示,0:否
     */
    public static final int NOT_SPECIAL_SHOW = 0;
    /**
     * 是否特殊展示,1:是
     */
    public static final int SPECIAL_SHOW = 1;

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6200631907465501568L;
    /**
     * 问题
     */
    @ApiModelProperty(value = "问题文案")
    private String question;
    /**
     * 索引
     */
    @ApiModelProperty(value = "索引")
    private int index;
    /**
     * 答案
     */
    @ApiModelProperty(value = "问题答案")
    private String answer;
    /**
     * 是否特殊展示(0:否，1:是)
     */
    @ApiModelProperty(value = "是否特殊展示,0:否，1:是")
    private Integer specialShow;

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

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public Integer getSpecialShow() {
        return specialShow;
    }

    public void setSpecialShow(Integer specialShow) {
        this.specialShow = specialShow;
    }

}
