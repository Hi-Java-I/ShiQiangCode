package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientNoticeRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("患者池id")
    private List<Long> projectPatientInfoIds;

}
