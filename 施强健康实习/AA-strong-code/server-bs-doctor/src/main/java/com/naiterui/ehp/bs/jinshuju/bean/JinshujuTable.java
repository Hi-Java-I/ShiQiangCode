package com.naiterui.ehp.bs.jinshuju.bean;

import java.util.List;

import lombok.Data;

/**
 * 金数据表格类问答信息
 */
@Data
public class JinshujuTable {

    /**
     * 列标题
     */
    private List<String> columns;

    /**
     * 行信息
     */
    private List<JinshujuTableItem> rows;

}