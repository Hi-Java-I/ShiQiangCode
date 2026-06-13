package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * 医生his病历
 * @author wuheng
 */
@Data
public class HospitalMedicalRecordResult {
    @ApiModelProperty(value = "门诊病历信息")
    private List<HospitalMedicalRecordResponse> medicalRecords;
    @ApiModelProperty(value = "返回信息")
    private HospitalResult result;
}
