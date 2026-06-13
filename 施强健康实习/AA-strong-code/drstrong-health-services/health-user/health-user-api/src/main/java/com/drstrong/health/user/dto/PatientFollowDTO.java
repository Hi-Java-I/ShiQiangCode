package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 *PatientFollowDTO
 * @author wuheng
 */
@Data
public class PatientFollowDTO implements Serializable {

    private static final long serialVersionUID = 4635711844211412885L;

    @ApiModelProperty("医生id")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucUserId")
    private Long ucPatientId;



}
