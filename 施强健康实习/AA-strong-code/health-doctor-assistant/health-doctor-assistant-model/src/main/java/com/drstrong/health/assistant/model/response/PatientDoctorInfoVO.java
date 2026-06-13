package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PatientDoctorInfoVO {
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("患者ID")
    private Long patientId;
    @ApiModelProperty("患者姓名")
    private String patientName;
    @ApiModelProperty("患者年龄")
    private Integer age;
    @ApiModelProperty("患者性别：0.女 1.男")
    private Integer gender;
}
