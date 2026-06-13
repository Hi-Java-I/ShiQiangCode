package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class ActivityDetailVO {

    @ApiModelProperty(value = "患者信息")
    private PatientInfoVO patientInfo;

    @ApiModelProperty(value = "处方信息")
    private PrescriptionInfoVO prescriptionInfo;

    @ApiModelProperty(value = "临观信息")
    private ClinicalObservationInfoVO clinicalObservationInfo;

}
