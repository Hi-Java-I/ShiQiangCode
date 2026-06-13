package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;
/**
 * 医生推广
 * @author chenlin
 *
 */
public class SpreadDoctorVo implements Serializable  {
	/**
	 * 
	 */
	private static final long serialVersionUID = 9103390722527041279L;
	/**
	 * 医生推广二维码
	 */
	private String qrUrl;
	/**
	 * 医生邀请码
	 */
	private String spreadCode;
	public String getQrUrl() {
		return qrUrl;
	}
	public void setQrUrl(String qrUrl) {
		this.qrUrl = qrUrl;
	}
	public String getSpreadCode() {
		return spreadCode;
	}
	public void setSpreadCode(String spreadCode) {
		this.spreadCode = spreadCode;
	}
	
}
