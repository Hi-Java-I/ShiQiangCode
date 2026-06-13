package com.naiterui.ehp.bs.doctor.vo.medication;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 药品分类：二级目录VO

 * @date ：2016年7月27日 上午11:14:06
 * @version
 * @parameter
 * @since
 * @return
 */
@ApiModel(value = "MedicationSecCategoryVO", description = "药品二级份类VO")
public class MedicationSecCategoryVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7549680973669704481L;

    // 目录名称
    @ApiModelProperty(value = "目录名称")
    private String title;

    // 父级目录
    @ApiModelProperty(value = "父级目录")
    private String parent;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getParent() {
        return parent;
    }

    public void setParent(String parent) {
        this.parent = parent;
    }

}
