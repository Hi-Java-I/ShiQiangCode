package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/5/26 14:20
 * @ClassName: AdvanceMedicationRecommendationDTO
 * @Description : 保存用药建议DTO
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "保存用药建议DTO")
public class AdvanceMedicationRecommendationDTO {

    @ApiModelProperty(value = "预病历类型1：西药联合，2：配方颗粒，3：用药建议", required = true)
    private Integer medicalRecordType;

    @ApiModelProperty(value = "西药联合处方开方参数")
    private RecomParamVO recomParamVO;

    @ApiModelProperty(value = "用户中心ID（token）")
    private Long ucUserId;
}
