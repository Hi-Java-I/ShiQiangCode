package com.drstrong.health.common.request.bd;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BdSupplementMedicalRecordVO {

    @ApiModelProperty("线下病历id")
    private String patientDiseaseId;

    @ApiModelProperty("复诊预约单ID")
    private Long reserveId;

    @ApiModelProperty("线下处方id")
    private Long recommendId;

    @ApiModelProperty("处方笺编号")
    private String serialNumber;
}
