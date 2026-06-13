package com.naiterui.ehp.bs.doctor.request;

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
@ApiModel(value = "HospitalMappingRequest", description = "医生映射入参")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HospitalMappingRequest implements Serializable {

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
