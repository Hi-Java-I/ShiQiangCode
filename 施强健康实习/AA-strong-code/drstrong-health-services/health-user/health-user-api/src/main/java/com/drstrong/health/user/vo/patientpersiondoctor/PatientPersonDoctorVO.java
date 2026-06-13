package com.drstrong.health.user.vo.patientpersiondoctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 患者绑定医生信息
 * @author wuheng
 */
@Data
public class PatientPersonDoctorVO {
    private static final long serialVersionUID = 1L;


    @ApiModelProperty("患者ucUserId")
    private Long ucPatientId;

    @ApiModelProperty("医生ucUserId")
    private Long ucDoctorId;

}
