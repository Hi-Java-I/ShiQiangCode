package com.naiterui.ehp.bs.recommend.vo;


import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wanglin
 * @date 2018/11/22
 * @since 3.5.0
 */
@ApiModel(value = "DrCommonPrescriptionInfoVO", description = "医生常用处方VO")
public class DrCommonPrescriptionInfoVO implements Serializable {


    /**
     * 自动清除非标准诊断提示
     */
    @ApiModelProperty(value = "自动清除非标准诊断提示")
    private String diagnoseDeleteTip;

    @ApiModelProperty(value = "标准诊断列表")
    private List<String> diagnosis;

    @ApiModelProperty(value = "药品列表")
    private List<DrCommonPrescriptionDetailInfoVO> items;

    public List<DrCommonPrescriptionDetailInfoVO> getItems() {
        return items;
    }

    public void setItems(List<DrCommonPrescriptionDetailInfoVO> items) {
        this.items = items;
    }

    public List<String> getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(List<String> diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getDiagnoseDeleteTip() {
        return diagnoseDeleteTip;
    }

    public void setDiagnoseDeleteTip(String diagnoseDeleteTip) {
        this.diagnoseDeleteTip = diagnoseDeleteTip;
    }


    @Override
    public String toString() {
        return "DrCommonPrescriptionInfoVO{" +
                "diagnoseDeleteTip='" + diagnoseDeleteTip + '\'' +
                ", diagnosis=" + diagnosis +
                ", items=" + items +
                '}';
    }
}
