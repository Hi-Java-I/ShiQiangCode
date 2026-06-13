package com.naiterui.ehp.bs.doctor.vo.medicine;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.naiterui.ehp.bp.utils.lang.ConfigUtil;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "MedicineCycleVO", description = "用药周期列表")
public class MedicineCycleVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用药周期字符串：3天、5周等")
    private String cycleStr;

    @ApiModelProperty(value = "周期数")
    private Integer dateNumber;

    @ApiModelProperty(value = "周期单位")
    private String cycleDateUnit;

    public String getCycleStr() {
        return this.cycleStr;
    }

    public void setCycleStr(String cycleStr) {
        this.cycleStr = cycleStr;
    }

    public Integer getDateNumber() {
        return this.dateNumber;
    }

    public void setDateNumber(Integer dateNumber) {
        this.dateNumber = dateNumber;
    }

    public String getCycleDateUnit() {
        return this.cycleDateUnit;
    }

    public void setCycleDateUnit(String cycleDateUnit) {
        this.cycleDateUnit = cycleDateUnit;
    }

    public static List<MedicineCycleVO> toVOList() {
        List<MedicineCycleVO> list = new ArrayList<>();
        String cycleList = ConfigUtil.getString("init.medicine.cycleList");
        String[] strArray = cycleList.split(",");
        for (String aStrArray : strArray) {
            MedicineCycleVO vo = new MedicineCycleVO();
            String[] str = aStrArray.split("-");
            vo.setCycleStr(str[0]);
            vo.setDateNumber(Integer.parseInt(str[1]));
            vo.setCycleDateUnit(str[2]);
            list.add(vo);
        }
        return list;
    }

}
