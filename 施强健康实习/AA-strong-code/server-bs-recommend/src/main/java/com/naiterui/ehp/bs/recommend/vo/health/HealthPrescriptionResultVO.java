package com.naiterui.ehp.bs.recommend.vo.health;

import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.vo.dto.IMSendResultDTO;

public class HealthPrescriptionResultVO extends DrHealthPrescription {

	private IMSendResultDTO resultVO;

	private String parentSn;
	
	public HealthPrescriptionResultVO() {}

	public IMSendResultDTO getResultVO() {
		return resultVO;
	}

	public void setResultVO(IMSendResultDTO resultVO) {
		this.resultVO = resultVO;
	}

	public String getParentSn() {
		return parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}
}
