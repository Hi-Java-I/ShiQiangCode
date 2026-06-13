package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommunicatePatientsRequest {

    @ApiModelProperty(value = "患者id")
    private Long patientUcId;

    @ApiModelProperty(value = "业务id")
    private Long businessId;

}
