package com.drstrong.health.user.dto.request.patient;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: zsy
 * @Date: 2025/3/15 10:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LastUseDoctorRequest {

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("用户中心的医生用户id")
    private Long ucDoctorId;

}
