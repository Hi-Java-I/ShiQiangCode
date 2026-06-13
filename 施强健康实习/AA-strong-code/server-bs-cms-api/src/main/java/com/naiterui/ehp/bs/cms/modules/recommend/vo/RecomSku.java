package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "处方药品")
@Builder
@Data
public class RecomSku {

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "skuNumber")
    private String skuNumber;

    @ApiModelProperty(value = "药品名称")
    private String name;

    @ApiModelProperty(value = "数量")
    private Integer quantity;

    @ApiModelProperty(value = "金额")
    private Integer sale;

    @ApiModelProperty(value = "数量单位")
    private String quantityUnit;

    @ApiModelProperty(value = "用法用量")
    private String usages;

    @ApiModelProperty(value = "备注")
    private String remark;

}
