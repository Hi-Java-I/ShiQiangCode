package com.drstrong.health.common.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PatientDiseaseGetListRequest {


    @ApiModelProperty(value = "患者用户中心Id")
    private List<PatientDiseaseListRequest> listRequests;
}
