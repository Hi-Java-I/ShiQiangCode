package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

/**
 * 首页周统计信息
 * @author chenlin
 *
 */
public class WeekCountVo implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -759530157005883370L;
	//咨询量
	private long consult;
	//粉丝量
	private long fans;
	//时间
	private long time;
	public long getConsult() {
		return consult;
	}
	public void setConsult(long consult) {
		this.consult = consult;
	}
	public long getFans() {
		return fans;
	}
	public void setFans(long fans) {
		this.fans = fans;
	}
	public long getTime() {
		return time;
	}
	public void setTime(long time) {
		this.time = time;
	}
	
}
