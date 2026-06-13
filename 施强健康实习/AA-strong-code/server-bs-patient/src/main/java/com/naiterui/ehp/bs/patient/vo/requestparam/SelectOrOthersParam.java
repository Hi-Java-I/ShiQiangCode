package com.naiterui.ehp.bs.patient.vo.requestparam;

import org.apache.commons.lang3.StringUtils;

/**
 * 选中默认或手动输入参数

 * @version 2015年6月25日 下午11:49:29 by Amber
 */
public class SelectOrOthersParam {
    /**
     * <状态：0无；1有>
     */
    private Short status;
    /**
     * <选中疾病，逗号分隔>
     */
    private String defaultSelect;
    /**
     * <其他（手动输入）>
     */
    private String others;

    public Short getStatus() {
        return this.status;
    }

    public void setStatus(Short status) {
        this.status = status;
    }

    public String getDefaultSelect() {
        return this.defaultSelect;
    }

    public void setDefaultSelect(String defaultSelect) {
        this.defaultSelect = defaultSelect;
    }

    public String getOthers() {
        return this.others;
    }

    public void setOthers(String others) {
        this.others = others;
    }

    public boolean validate() {
        if (StringUtils.isEmpty(this.defaultSelect) && StringUtils.isEmpty(this.others)) {
            return false;
        }
        return true;
    }
}
