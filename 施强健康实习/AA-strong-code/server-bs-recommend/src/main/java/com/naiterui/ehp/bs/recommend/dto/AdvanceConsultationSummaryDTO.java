package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/30 16:46
 * @ClassName: AdvanceConsultationSummaryDTO
 * @Description : 保存预问诊小结DTO
 */
@Data
@Builder
@ApiModel("保存预问诊小结DTO")
public class AdvanceConsultationSummaryDTO {

    @ApiModelProperty("预病历ID")
    private Long advanceMedicalRecordId;

    /**
     * @see com.drstrong.health.common.enums.AdvanceConsultationSummaryMedicationStatusEnum
     */
    @ApiModelProperty("用药状态，0：未服用 1：服用中 2:疗程即将结束 3:疗程已结束")
    private Integer medicationStatus;

    @ApiModelProperty("用药清单")
    private List<String> medicationSituation;

    @ApiModelProperty("用药说明")
    private String medicationSupplementDescribe;

    /**
     * 不通过UserUtil.getUserId直接获取，后期不好维护
     */
    @ApiModelProperty("操作人")
    private Long ucBdId;

    @ApiModelProperty("是否无需填写，true需要填写，false无需填写")
    private Boolean requiredFillIn;
}
