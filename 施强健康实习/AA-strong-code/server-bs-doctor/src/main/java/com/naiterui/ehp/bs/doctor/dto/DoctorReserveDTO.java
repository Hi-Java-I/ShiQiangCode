package com.naiterui.ehp.bs.doctor.dto;

/**
 * @author zhangyh
 * @date 2018/6/4
 */
public class DoctorReserveDTO {
    private Long id;
    private String photo;
    private String name;
    private Integer titleId;
    private String hospital;
    private String hospitalCust;
    private String department;
    private String departmentCust;
    private String expertise;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTitleId() {
        return titleId;
    }

    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getHospitalCust() {
        return hospitalCust;
    }

    public void setHospitalCust(String hospitalCust) {
        this.hospitalCust = hospitalCust;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDepartmentCust() {
        return departmentCust;
    }

    public void setDepartmentCust(String departmentCust) {
        this.departmentCust = departmentCust;
    }

    public String getExpertise() {
        return expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }
}
