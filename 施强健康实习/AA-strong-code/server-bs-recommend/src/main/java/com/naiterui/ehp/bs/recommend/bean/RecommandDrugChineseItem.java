package com.naiterui.ehp.bs.recommend.bean;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RecommandDrugChineseItem implements Serializable {

    private static final long serialVersionUID = -3999067271339174555L;
    @ApiModelProperty(value = "药品ID")
    private Long id;
    @ApiModelProperty(value = "药材名称")
    private String name;
    @ApiModelProperty(value = "克数")
    private BigDecimal gram;
    @ApiModelProperty(value = "价格")
    private BigDecimal price;
}
