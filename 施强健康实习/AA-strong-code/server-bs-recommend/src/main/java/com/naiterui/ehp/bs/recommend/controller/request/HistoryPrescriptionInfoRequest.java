package com.naiterui.ehp.bs.recommend.controller.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistoryPrescriptionInfoRequest {

    @ApiModelProperty("父处方实例编号")
    private String parentInstanceSn;

    @ApiModelProperty("父处方实例ID")
    private Long parentInstanceId;

    @ApiModelProperty("ucDoctorId")
    private Long ucDoctorId;

    private Long instanceId;

}
