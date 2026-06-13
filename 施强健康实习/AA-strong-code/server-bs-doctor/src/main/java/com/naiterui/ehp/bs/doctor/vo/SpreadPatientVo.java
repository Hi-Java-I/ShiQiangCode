package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

public class SpreadPatientVo implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -2466772632621459123L;
	//医生推广二维码url
	private String qrUrl;

	private Long invalidTime;

	private String miniQrUrl;

	public String getQrUrl() {
		return qrUrl;
	}

	public void setQrUrl(String qrUrl) {
		this.qrUrl = qrUrl;
	}

	public Long getInvalidTime() {
		return invalidTime;
	}

	public void setInvalidTime(Long invalidTime) {
		this.invalidTime = invalidTime;
	}

	public String getMiniQrUrl() {
		return miniQrUrl;
	}

	public void setMiniQrUrl(String miniQrUrl) {
		this.miniQrUrl = miniQrUrl;
	}
}
