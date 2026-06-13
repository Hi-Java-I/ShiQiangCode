/**
 *
 */
package com.naiterui.ehp.bs.emr.vo.patient;

import org.apache.commons.lang3.builder.ToStringBuilder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**

 * @since 2.16
 */
@ApiModel(value = "DocumentResultVO", description = "基本病情返回结果VO")
public class DocumentResultVO {
    @ApiModelProperty(value = "病例ID")
    private String caseId;
    @ApiModelProperty(value = "关注医生数")
    private Integer doctorCount;
    @ApiModelProperty(value = "只有一个关联医生时，返回doctorId")
    private Long doctorId;

    public String getCaseId() {
        return this.caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Integer getDoctorCount() {
        return this.doctorCount;
    }

    public void setDoctorCount(Integer doctorCount) {
        this.doctorCount = doctorCount;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
