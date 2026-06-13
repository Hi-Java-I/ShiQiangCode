package com.drstrong.health.assistant.model.response.subTask;

import com.drstrong.health.assistant.model.response.WorkOrderQualityProofVO;
import com.drstrong.health.common.vo.QualityInspectionRequireVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/28 17:51
 * @ClassName: WorkOrderSubTaskQualityInspectionResponse
 * @Description : 工单—子待办质检结果Response
 */
@Data
public class WorkOrderSubTaskQualityInspectionResponse {

    @ApiModelProperty("凭证记录详情")
    private WorkOrderQualityProofVO workOrderQualityProofVO;

    @ApiModelProperty("凭证痕迹/触达的要求")
    private List<QualityInspectionRequireVO> requireList;

    @ApiModelProperty("是否有工作要求，true有，false无（即补充诊疗记录）")
    private Boolean hasNeedMedicalRecords = Boolean.FALSE;

    @ApiModelProperty("额外的要求")
    private List<QualityInspectionRequireVO> supplementRequirementList;
}
