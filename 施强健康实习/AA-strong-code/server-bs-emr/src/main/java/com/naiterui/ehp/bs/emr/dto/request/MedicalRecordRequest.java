package com.naiterui.ehp.bs.emr.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 获取门诊入参
 * @author wuheng
 */
@Data
@Accessors(chain = true)
public class MedicalRecordRequest {
    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
    @ApiModelProperty("医院id")
    private Long hospitalId;
}
