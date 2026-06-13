package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.naiterui.ehp.bp.utils.sort.ABCUtil.ABCVO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 我的患者列表（普通患者+特别关心）
 *

 * @version 2017年6月10日 by wangchuan
 * @Description
 */
@ApiModel(value = "我的患者列表（普通患者+特别关心）", description = "我的患者列表（普通患者+特别关心）")
public class MyPatientVO {
    /**
     * 普通患者abc列表
     */
    @ApiModelProperty(value = "普通患者abc列表")
    private List<ABCVO<PatientVo>> abcList;

    /**
     * 特别关心患者列表
     */
    @ApiModelProperty(value = "特别关心患者列表")
    private List<PatientVo> specList;

    public List<ABCVO<PatientVo>> getAbcList() {
        return this.abcList;
    }

    public void setAbcList(List<ABCVO<PatientVo>> abcList) {
        this.abcList = abcList;
    }

    public List<PatientVo> getSpecList() {
        return this.specList;
    }

    public void setSpecList(List<PatientVo> specList) {
        this.specList = specList;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
