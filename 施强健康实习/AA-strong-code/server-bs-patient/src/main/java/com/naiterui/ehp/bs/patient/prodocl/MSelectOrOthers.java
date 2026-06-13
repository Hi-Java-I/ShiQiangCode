package com.naiterui.ehp.bs.patient.prodocl;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.annotation.Transient;

/**
 * 可选择类档案：过敏药物、既往病史、遗传病、酒类
 * @Description 概述

 * @version 2015年7月20日 下午12:03:04 by Amber
 */
public class MSelectOrOthers {

    /**
     * <状态：0无；1有>
     */
    private Short status;
    /**
     * <选中疾病，逗号分隔>
     */
    private String defaultSelect = "";
    /**
     * <其他（手动输入）>
     */
    private String others = "";

    @Transient
    private String defaultNames = "";

    public String getDefaultNames() {
        if (StringUtils.isEmpty(this.defaultSelect) && StringUtils.isEmpty(this.others)) {
            return "";
        } else if (StringUtils.isEmpty(this.defaultSelect)) {
            this.defaultNames = this.others;
        } else if (StringUtils.isEmpty(this.others)) {
            this.defaultNames = this.defaultSelect;
        } else {
            this.defaultNames = this.defaultSelect + "," + this.others;
        }
        return this.defaultNames;
    }

    public void setDefaultNames(String defaultNames) {
        this.defaultNames = defaultNames;
    }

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
        if (StringUtils.isNotEmpty(this.defaultSelect) && StringUtils.isNotEmpty(this.others) && this.defaultSelect.contains(this.others)) {// 选择默认项与输入其它冲突，过滤其它
            this.others = "";
        }
        return this.others;
    }

    public void setOthers(String others) {
        this.others = others;
    }

    public boolean validate() {
        return !(StringUtils.isEmpty(this.defaultSelect) && StringUtils.isEmpty(this.others));
    }

    @Override
    public String toString() {
        return "MSelectOrOthers{" + "status=" + this.status + ", defaultSelect='" + this.defaultSelect + '\'' + ", others='" + this.others + '\''
                + ", defaultNames='" + this.defaultNames + '\'' + '}';
    }
}
