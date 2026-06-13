package com.drstrong.health.common.vo.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "处方药品VO")
@JsonIgnoreProperties(value = {"check"})
public class PrescriptionSkuVO {

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "sku类型 1:西药 2:中药")
    private Integer skuType;

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "skuCODE")
    private String skuCode;

    @ApiModelProperty(value = "sku名称")
    private String skuName;

    @ApiModelProperty(value = "sku数量(西药数量,中药为克)")
    private BigDecimal skuNum;

    @ApiModelProperty(value = "sku上下架状态")
    private Integer skuState;

    @ApiModelProperty("是否可见:0-不可见,1-可见")
    private Integer visibleFlag;

}
