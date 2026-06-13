package com.naiterui.ehp.bs.patient.prodocl.scale;

import java.util.List;

/**
 * 表格类型量表答案VO
 * @author wangchuan
 * @since V1.0.0
 */
public class TableAnswer {

    /** 列标题 */
    private List<String> columns;

    /** 行信息 */
    private List<AnswerResult> rows;

    public List<String> getColumns() {
        return columns;
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }

    public List<AnswerResult> getRows() {
        return rows;
    }

    public void setRows(List<AnswerResult> rows) {
        this.rows = rows;
    }

    @Override
    public String toString() {
        return "TableAnswer [columns=" + columns.toString() + ", rows=" + rows.toString() + "]";
    }

}