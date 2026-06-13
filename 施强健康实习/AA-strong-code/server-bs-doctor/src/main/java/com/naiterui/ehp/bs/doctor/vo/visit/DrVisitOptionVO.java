package com.naiterui.ehp.bs.doctor.vo.visit;

public class DrVisitOptionVO {

    /**
     * 0.未选中
     */
    public static final Integer OPTION_SELECT_STATUS_UNSELECTED = 0;

    /**
     * 1. 选中
     */
    public static final Integer OPTION_SELECT_STATUS_SELECTED = 1;

    private String option;
    private Integer optionIndex;
    private Integer selected = OPTION_SELECT_STATUS_UNSELECTED;  // 是否选中：0.未选中 1.选中

    public String getOption() {
        return option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public Integer getOptionIndex() {
        return optionIndex;
    }

    public void setOptionIndex(Integer optionIndex) {
        this.optionIndex = optionIndex;
    }

    public Integer getSelected() {
        return selected;
    }

    public void setSelected(Integer selected) {
        this.selected = selected;
    }
}
