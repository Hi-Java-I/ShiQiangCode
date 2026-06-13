package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@ApiModel("团队数据所有指标汇总")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TeamIndicatorsAllResponse {

    @ApiModelProperty("团队ID")
    private Long teamId = 0L;

    @ApiModelProperty("患者数")
    private BigDecimal patientCnt = BigDecimal.ZERO;

    @ApiModelProperty("问诊数")
    private BigDecimal interviewCnt = BigDecimal.ZERO;

    @ApiModelProperty("处方数")
    private BigDecimal recomCnt = BigDecimal.ZERO;

    @ApiModelProperty("问卷收集数")
    private BigDecimal scaleRecordCnt = BigDecimal.ZERO;

    @ApiModelProperty("复诊预约数")
    private BigDecimal reserveCnt = BigDecimal.ZERO;

    @ApiModelProperty("服务患者数")
    private BigDecimal servicePatientCnt = BigDecimal.ZERO;

    @ApiModelProperty("案例分享数")
    private BigDecimal shareCaseCnt = BigDecimal.ZERO;

    @ApiModelProperty("平均患者满意度")
    private BigDecimal patientSatisfaction = BigDecimal.ZERO;

    @ApiModelProperty("锦旗数")
    private BigDecimal pennantCnt = BigDecimal.ZERO;

}
