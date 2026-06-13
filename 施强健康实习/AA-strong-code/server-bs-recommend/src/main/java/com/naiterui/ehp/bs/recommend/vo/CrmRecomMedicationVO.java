package com.naiterui.ehp.bs.recommend.vo;

import java.util.List;

import io.swagger.annotations.ApiModelProperty;


public class CrmRecomMedicationVO {
	
	//推荐ID
    @ApiModelProperty(value = "推荐ID")
	private Long recommandId;
	
	//处方单号
    @ApiModelProperty(value = "处方单号")
	private String serialNumber;
	
	//诊断信息
    @ApiModelProperty(value = "诊断信息")
	private String diagnosis;

	//推荐药品信息
    @ApiModelProperty(value = "推荐药品信息")
	private List<CrmRecomMedicationDetailVO> items;
	
	public Long getRecommandId() {
		return recommandId;
	}

	public void setRecommandId(Long recommandId) {
		this.recommandId = recommandId;
	}

	public String getSerialNumber() {
		return serialNumber;
	}

	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}

	public String getDiagnosis() {
		return diagnosis;
	}

	public void setDiagnosis(String diagnosis) {
		this.diagnosis = diagnosis;
	}

	public List<CrmRecomMedicationDetailVO> getItems() {
		return items;
	}

	public void setItems(List<CrmRecomMedicationDetailVO> items) {
		this.items = items;
	}
	
	

}
