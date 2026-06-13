package com.naiterui.ehp.bs.recommend.vo;

import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 医生常用处方VO
 */
@ApiModel(value = "DrCommonPrescriptionVO", description = "医生常用处方VO")
public class DrCommonPrescriptionVO {

    /**
     * 常用处方单id
     */
    @ApiModelProperty(value = "常用处方单id")
    private Long id;

    /**
     * 临床诊断
     */
    @ApiModelProperty(value = "临床诊断名称")
    private List<String> diagnosis;

    /**
     * 处方药
     */
    @ApiModelProperty(value = "处方药")
    private List<DrCommonPrescriptionDetailVO> predcriptionDetailList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<DrCommonPrescriptionDetailVO> getPredcriptionDetailList() {
        return predcriptionDetailList;
    }

    public void setPredcriptionDetailList(List<DrCommonPrescriptionDetailVO> predcriptionDetailList) {
        this.predcriptionDetailList = predcriptionDetailList;
    }

    public List<String> getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(List<String> diagnosis) {
        this.diagnosis = diagnosis;
    }

}
