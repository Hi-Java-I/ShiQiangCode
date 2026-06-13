package com.drstrong.health.common.request;

import com.drstrong.health.common.vo.recom.DiagnosisDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("诊断合理化查询")
public class QueryDiagnosisRationalityReq implements Serializable {

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ucId")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者Id")
    private Long patientId;

    @ApiModelProperty(value = "患者性别")
    private Integer patientGender;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisDTO> diagnosisList;

}
