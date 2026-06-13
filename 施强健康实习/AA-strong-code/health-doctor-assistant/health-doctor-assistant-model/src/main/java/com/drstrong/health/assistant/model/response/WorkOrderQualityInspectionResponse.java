package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/26 13:46
 * @ClassName: WorkOrderQualityInspectionResponse
 * @Description : 工单质检response
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderQualityInspectionResponse {

    @ApiModelProperty("处理详情（行为）")
    private String dealDetail;

    @ApiModelProperty("痕迹/触达要求")
    private List<String> traceOrReachRule;

    @ApiModelProperty("是否有工作要求（是否需要补充诊疗记录）")
    private Boolean hasJobRequirement = Boolean.FALSE;

    @ApiModelProperty("凭证详情")
    private WorkOrderQualityProofResponse workOrderQualityProof;

    @ApiModelProperty("补充说明")
    private List<String> supplementExplanation;

}
