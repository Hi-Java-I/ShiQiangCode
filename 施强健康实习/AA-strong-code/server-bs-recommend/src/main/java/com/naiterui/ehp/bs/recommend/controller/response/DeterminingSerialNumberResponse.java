package com.naiterui.ehp.bs.recommend.controller.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class DeterminingSerialNumberResponse {

    @ApiModelProperty(value = "id")
    private Long followupId;

    @ApiModelProperty(value = "随访计划直接关联的处方编号")
    private String serialNumber;

    @ApiModelProperty(value = "随访计划上人工关联的处方编号")
    private List<String> followupRelationSerialNumbers;

    @ApiModelProperty(value = "需要判定的处方编号：筛选掉线下、未购买等不符合条件的处方后")
    private List<String> determinedSerialNumbers;

    @ApiModelProperty(value = "最终需要判定的处方编号：包括了同一天判定的")
    private List<String> finalDeterminedSerialNumbers;
}
