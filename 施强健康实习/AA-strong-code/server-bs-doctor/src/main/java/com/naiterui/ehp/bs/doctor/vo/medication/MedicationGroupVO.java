package com.naiterui.ehp.bs.doctor.vo.medication;

import java.util.Date;

public class MedicationGroupVO implements java.io.Serializable {

    private static final long serialVersionUID = -8431849129122831032L;
    private Long id;
	private Long doctorId;
	private String name;
	private String medicationIds;
	private Date createdAt;
	private Date changedAt;
	
	
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getDoctorId() {
        return doctorId;
    }
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getMedicationIds() {
        return medicationIds;
    }
    public void setMedicationIds(String medicationIds) {
        this.medicationIds = medicationIds;
    }
    public Date getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    public Date getChangedAt() {
        return changedAt;
    }
    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }
}