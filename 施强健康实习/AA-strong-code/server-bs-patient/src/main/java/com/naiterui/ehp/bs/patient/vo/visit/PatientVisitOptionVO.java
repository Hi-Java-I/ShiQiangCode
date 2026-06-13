package com.naiterui.ehp.bs.patient.vo.visit;

/**
 * 随访答案选项

 * @version 2016年11月10日 下午3:17:06
 */
public class PatientVisitOptionVO {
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
        return this.option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public Integer getOptionIndex() {
        return this.optionIndex;
    }

    public void setOptionIndex(Integer optionIndex) {
        this.optionIndex = optionIndex;
    }

    public Integer getSelected() {
        return this.selected;
    }

    public void setSelected(Integer selected) {
        this.selected = selected;
    }

    @Override
    public String toString() {
        return "PatientVisitOptionVO{" + "option='" + this.option + '\'' + ", optionIndex=" + this.optionIndex + ", selected=" + this.selected + '}';
    }
}
