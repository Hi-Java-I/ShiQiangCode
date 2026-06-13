package com.naiterui.ehp.bs.jinshuju.bean;

import java.util.List;

import lombok.Data;

/**
 * 表格列
 */
@Data
public class JinshujuTableItem {

    public static final int CHOICE_CHOOSE_NO = 0;
    public static final int CHOICE_CHOOSE_YES = 1;

    /**
     * 行标题
     */
    private String title;

    /**
     * 表格值
     */
    private List<String> value;

}