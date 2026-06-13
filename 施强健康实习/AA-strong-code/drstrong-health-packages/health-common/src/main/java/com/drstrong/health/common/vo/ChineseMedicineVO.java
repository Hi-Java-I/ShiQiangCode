package com.drstrong.health.common.vo;

import com.drstrong.health.common.annotation.DecimalConvert;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "中药材对象")
public class ChineseMedicineVO implements Serializable {
    private static final long serialVersionUID = 7152707286448910747L;

    @ApiModelProperty(value = "中药材ID")
    private Long id;
    @ApiModelProperty(value = "中药材名称")
    private String name;
    @ApiModelProperty(value = "中药材别名")
    private String aliasName;
    @ApiModelProperty(value = "转化系数")
    @DecimalConvert
    private BigDecimal coefficient;
    @ApiModelProperty(value = "每克药价")
    @DecimalConvert
    private BigDecimal gramPrice;
    @ApiModelProperty(value = "最大计量值")
    @DecimalConvert
    private BigDecimal maxDosage;
    @ApiModelProperty("剂量类型 0-无限制 1-按倍数限制")
    private Integer dosageType;
    @ApiModelProperty("剂量倍数值")
    private Integer dosageValue;
    @ApiModelProperty("识别的克数")
    private BigDecimal ocrGram;
    @ApiModelProperty("是否识别成功")
    private Boolean ocrSuccess = Boolean.FALSE;
}
