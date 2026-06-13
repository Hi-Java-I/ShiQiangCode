package com.naiterui.ehp.bs.patient.vo.scale;

import java.io.Serializable;
import java.util.List;

/**
 * Created by mudou on 2017/6/18.
 */
public class ScaleReceiptVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 7435052738116938755L;

    /**
     * 问题类型：单选
     */
    public static final int ANSWER_TYPE_RADIO = 1;
    /**
     * 问题类型：多选
     */
    public static final int ANSWER_TYPE_CHECKBOX = 2;

    /**
     * 问题索引
     */
    private Integer index;
    /**
     * 问题类型，1-单选、2-多选
     */
    private Integer type;
    /**
     * 选择题选项
     */
    private List<Integer> selections;

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public List<Integer> getSelections() {
        return selections;
    }

    public void setSelections(List<Integer> selections) {
        this.selections = selections;
    }
}
