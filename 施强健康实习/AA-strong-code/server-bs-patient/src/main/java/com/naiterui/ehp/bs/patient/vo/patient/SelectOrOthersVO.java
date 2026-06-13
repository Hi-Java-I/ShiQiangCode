package com.naiterui.ehp.bs.patient.vo.patient;

import java.io.Serializable;

/**
 * 选中或手动输入VO

 * @version 2015年6月25日 下午11:49:29 by Amber
 */
public class SelectOrOthersVO implements Serializable {
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = 8885679451937049934L;
    private String defaultSelect;
    private String others;
    private String defaultNames;

    public String getDefaultNames() {
        return this.defaultNames == null ? "" : this.defaultNames;
    }

    public void setDefaultNames(String defaultNames) {
        this.defaultNames = defaultNames;
    }

    public String getDefaultSelect() {
        return this.defaultSelect == null ? "" : this.defaultSelect;
    }

    public void setDefaultSelect(String defaultSelect) {
        this.defaultSelect = defaultSelect;
    }

    public String getOthers() {
        return this.others == null ? "" : this.others;
    }

    public void setOthers(String others) {
        this.others = others;
    }

}
