package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 线上用药周期计划请求参数
 */
@Data
@Accessors(chain = true)
public class MedicationCyclePlanOnlineReq {

    @ApiModelProperty("处方笺编号")
    private String serialNumber;

    @ApiModelProperty("入组药品skuCode")
    private String skuCode;

    @ApiModelProperty("是否入组")
    private Integer inGroupFlag;

    @ApiModelProperty("临观活动组ID")
    private Long observationGroupId;

}
