package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 表格列
 * @author jiaozhenchao
 * @since V2.7.1
 */
@ApiModel(value = "JinShuJuAnswerResultVO", description = "表格答案")
public class AnswerResultVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 2395438666310981114L;

    @ApiModelProperty(value = "行标题")
    /** 行标题 */
    private String title;

    @ApiModelProperty(value = "表格值")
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

}