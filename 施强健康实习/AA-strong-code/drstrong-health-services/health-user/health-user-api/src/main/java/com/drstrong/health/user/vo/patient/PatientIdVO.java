package com.drstrong.health.user.vo.patient;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lx
 * @date 2021/11/29 19:01
 */
@Data
public class PatientIdVO {
    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("1海南，2桐庐")
    private Integer agencyId;
}
