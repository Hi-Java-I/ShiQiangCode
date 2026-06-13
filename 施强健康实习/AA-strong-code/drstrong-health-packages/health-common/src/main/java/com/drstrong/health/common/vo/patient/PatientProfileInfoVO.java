package com.drstrong.health.common.vo.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@ApiModel("健管端就诊人列表信息响应体")
public class PatientProfileInfoVO {

    @ApiModelProperty("就诊人ID")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者协同备注")
    private String patientRemark;

    @ApiModelProperty("0-无   1-本次就诊人")
    private Integer selected;

}