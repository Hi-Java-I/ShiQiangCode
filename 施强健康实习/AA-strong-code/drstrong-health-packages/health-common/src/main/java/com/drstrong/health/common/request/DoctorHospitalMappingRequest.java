package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * @author wuheng
 */
@Data
@ApiModel(value = "DoctorHospitalMappingRequest", description = "医生映射入参")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorHospitalMappingRequest implements Serializable {

    private static final long serialVersionUID = -2244682844132777906L;
    @ApiModelProperty(value = "医生ID")
    private String doctorId;

    @ApiModelProperty(value = "分院id")
    private String subBranchId;

    @ApiModelProperty(value = "医生ucUserId")
    private String ucDoctorId;

    @ApiModelProperty(value = "医院ID")
    private Long hospitalId;


}
