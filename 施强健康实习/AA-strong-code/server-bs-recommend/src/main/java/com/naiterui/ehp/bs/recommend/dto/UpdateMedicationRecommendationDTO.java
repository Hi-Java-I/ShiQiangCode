package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/5/27 11:53
 * @ClassName: UpdateMedicationRecommendationDTO
 * @Description : 修改用药建议DTO
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "作废用药建议DTO")
public class UpdateMedicationRecommendationDTO {

    @ApiModelProperty("用药建议ID")
    private Long medicationRecommendationId;

    /**
     * @see com.drstrong.health.common.enums.AdvanceMedicalRecordStateEnum
     */
    @ApiModelProperty("修改状态")
    private Integer medicationStatus;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;
}
