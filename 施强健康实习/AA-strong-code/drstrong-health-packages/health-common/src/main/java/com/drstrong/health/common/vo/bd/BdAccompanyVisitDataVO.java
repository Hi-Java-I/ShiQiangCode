package com.drstrong.health.common.vo.bd;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BdAccompanyVisitDataVO {

    @ApiModelProperty("就诊患者数")
    private Integer visitCount;

    @ApiModelProperty("预病历数")
    private Integer advanceMedicalCount;

    @ApiModelProperty("占医生开方数")
    private String visitPrescriptionsRatio;

}
