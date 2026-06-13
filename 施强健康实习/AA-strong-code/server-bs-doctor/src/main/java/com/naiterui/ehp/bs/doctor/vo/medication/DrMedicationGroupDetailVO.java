package com.naiterui.ehp.bs.doctor.vo.medication;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * 药品分组详情
 * @author : linhf
 * @Date : 2017年6月11日 下午5:47:46
 */
public class DrMedicationGroupDetailVO {

    /** 主键 */
    @ApiModelProperty(value = "药品分组序列ID")
    private Long id;
    /** 分组ID */
    @ApiModelProperty(value = "药品分组ID")
    private Long groupId;
    /** 医生ID */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    /** 患者ID */
    @ApiModelProperty(value = "药品ID")
    private String medicationId;
    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    private String createdBy;
    /** 修改时间 */
    @ApiModelProperty(value = "变更时间")
    private Date changedAt;
    /** 修改人 */
    @ApiModelProperty(value = "变更人")
    private String changedBy;
    /** 乐观锁 */
    @ApiModelProperty(value = "版本号")
    private Integer version;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }


    public String getMedicationId() {
        return medicationId;
    }

    public void setMedicationId(String medicationId) {
        this.medicationId = medicationId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }


}
