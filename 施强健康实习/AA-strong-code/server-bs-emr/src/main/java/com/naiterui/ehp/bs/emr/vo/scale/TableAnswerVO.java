package com.naiterui.ehp.bs.emr.vo.scale;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 表格类型量表答案VO
 *
 * @author wangchuan
 * @since V1.0.0
 */
@ApiModel(value = "JinShuJuScaleAnswerVO", description = "表格信息")
public class TableAnswerVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -1262456248913868520L;

    @ApiModelProperty(value = "列标题")
    /** 列标题 */
    private List<String> columns;

    @ApiModelProperty(value = "行信息")
    private List<AnswerResultVO> rows;

    public List<String> getColumns() {
        return this.columns;
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }

    public List<AnswerResultVO> getRows() {
        return this.rows;
    }

    public void setRows(List<AnswerResultVO> rows) {
        this.rows = rows;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}