package com.drstrong.health.assistant.dto;

import com.drstrong.health.assistant.entity.WorkOrderQualityProof;
import com.drstrong.health.common.vo.QualityInspectionRequireVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/25 9:02
 * @ClassName: WorkOrderQualityProofContentDTO
 * @Description : 复诊提醒工单质检凭证内容DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderQualityProofContentDTO {

    @ApiModelProperty("凭证记录详情")
    private WorkOrderQualityProof workOrderQualityProof;

    @ApiModelProperty("凭证痕迹/触达的要求")
    private List<QualityInspectionRequireVO> requireList;

    @ApiModelProperty("是否有工作要求，true有，false无（即补充诊疗记录）")
    private Boolean hasNeedMedicalRecords = Boolean.FALSE;
}
