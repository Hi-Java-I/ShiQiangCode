package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 线下用药周期计划请求参数
 */
@Data
@Accessors(chain = true)
public class MedicationCyclePlanOfflineReq {

    @ApiModelProperty("处方笺编号：目前售后传该参数")
    private String serialNumber;

    @ApiModelProperty("线下病例ID")
    private String patientDiseaseId;

    @ApiModelProperty("临观活动组ID")
    private Long observationGroupId;

    @ApiModelProperty("入组药品")
    private List<String> inGroupMedicationNames;

    @ApiModelProperty("未入组药品")
    private List<String> outGroupMedicationNames;

}
