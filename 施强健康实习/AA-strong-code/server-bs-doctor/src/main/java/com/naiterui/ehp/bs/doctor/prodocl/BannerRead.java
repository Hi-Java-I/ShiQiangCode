package com.naiterui.ehp.bs.doctor.prodocl;
import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 
 * @author YongYang
 * @since 1.0.0
 */
public class BannerRead {
	
    @Id
    @JsonInclude(Include.NON_NULL)
    private String id;
    
    private Long bannerId;
    
    private Long doctorId;

    private String lastReadTime;

 
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

	public Long getBannerId() {
		return bannerId;
	}

	public void setBannerId(Long bannerId) {
		this.bannerId = bannerId;
	}

	public Long getDoctorId() {
		return doctorId;
	}

	public void setDoctorId(Long doctorId) {
		this.doctorId = doctorId;
	}

	public String getLastReadTime() {
		return lastReadTime;
	}

	public void setLastReadTime(String lastReadTime) {
		this.lastReadTime = lastReadTime;
	}
    
}
