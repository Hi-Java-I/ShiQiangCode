package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EffectiveRateVO {

    @ApiModelProperty("诊断id")
    private Long diagnosisId;

    @ApiModelProperty("诊断类型 1诊断 2证型")
    private Integer diagnosisType;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("业务类型1-推荐方，2-协定方，3-药品，4-父处方，5-子处方")
    private Integer businessType;

    @ApiModelProperty("业务编码")
    private String businessCode;


    @ApiModelProperty("有效率")
    private BigDecimal validRate;

    @ApiModelProperty("治愈率")
    private BigDecimal cureRate;

    @ApiModelProperty("有效率百分比str")
    private String validRateStr;


    @ApiModelProperty("治愈率百分比str")
    private String cureRateStr;


    @ApiModelProperty("调整有效率")
    private BigDecimal validAdjustRate;


    @ApiModelProperty("调整治愈率")
    private BigDecimal cureAdjustRate;


    @ApiModelProperty("调整有效率百分比str")
    private String validAdjustRateStr;


    @ApiModelProperty("调整治愈率百分比str")
    private String cureAdjustRateStr;


}
