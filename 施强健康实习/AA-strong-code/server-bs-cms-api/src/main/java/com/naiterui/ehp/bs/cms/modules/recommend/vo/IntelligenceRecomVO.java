package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "IntelligenceRecomVO", description = "智能处方分析结果")
public class IntelligenceRecomVO {

    @ApiModelProperty(value = "诊断id", hidden = true)
    private Long diagnosisId;

    @ApiModelProperty(value = "诊断名称")
    private String diagnosisName;

    @ApiModelProperty(value = "推荐处方id", hidden = true)
    private Long recomId;

    @ApiModelProperty(value = "推荐处方名称")
    private String recomName;

    @ApiModelProperty(value = "累计开具次数（总）")
    private Long recomNum;

    @ApiModelProperty(value = "累计开具次数（未修改）")
    private Long recomUnmodifyNum;

    @ApiModelProperty(value = "累计开具次数（有修改）")
    private Long recomModifyNum;

    @ApiModelProperty(value = "累计购买次数（总）")
    private Long recomBuyNum;

    @ApiModelProperty(value = "累计购买次数（未修改）")
    private Long recomBuyUnmodifyNum;

    @ApiModelProperty(value = "累计购买次数（有修改）")
    private Long recomBuyModifyNum;

    @ApiModelProperty(value = "累计开具金额（总）")
    private BigDecimal recomSale;

    @ApiModelProperty(value = "累计开具金额（未修改）")
    private BigDecimal recomUnmodifySale;

    @ApiModelProperty(value = "累计开具金额（有修改）")
    private BigDecimal recomModifySale;

    @ApiModelProperty(value = "累计购买金额（总）")
    private BigDecimal recomBuySale;

    @ApiModelProperty(value = "累计购买金额（未修改）")
    private BigDecimal recomBuyUnmodifySale;

    @ApiModelProperty(value = "累计购买金额（有修改）")
    private BigDecimal recomBuyModifySale;

}
