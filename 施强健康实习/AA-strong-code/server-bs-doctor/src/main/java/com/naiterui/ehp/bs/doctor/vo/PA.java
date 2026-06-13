package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

public class PA implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = 399239798826541069L;
	//id
	private long paId;
	//医生id
	private long doctorId;
	//助理名称
	private String paName;
	//助理图像
	private String paIcon;
	//助理工作时间
	private String workTime;
	//助理电话
	private String paTel;
	public long getPaId() {
		return paId;
	}
	public void setPaId(long paId) {
		this.paId = paId;
	}
	public long getDoctorId() {
		return doctorId;
	}
	public void setDoctorId(long doctorId) {
		this.doctorId = doctorId;
	}
	public String getPaName() {
		return paName;
	}
	public void setPaName(String paName) {
		this.paName = paName;
	}
	public String getPaIcon() {
		return paIcon;
	}
	public void setPaIcon(String paIcon) {
		this.paIcon = paIcon;
	}
	public String getWorkTime() {
        return workTime;
    }
    public void setWorkTime(String workTime) {
        this.workTime = workTime;
    }
    public String getPaTel() {
		return paTel;
	}
	public void setPaTel(String paTel) {
		this.paTel = paTel;
	}
	
}
