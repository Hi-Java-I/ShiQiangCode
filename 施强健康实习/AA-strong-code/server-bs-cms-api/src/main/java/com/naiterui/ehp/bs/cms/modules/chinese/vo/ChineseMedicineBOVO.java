package com.naiterui.ehp.bs.cms.modules.chinese.vo;

import com.naiterui.ehp.bs.cms.common.json.DecimalConvert;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ChineseMedicineBOVO implements Serializable {

    private static final long serialVersionUID = -4799213352644733783L;
    @ApiModelProperty(value = "ID")
    private Long id;
    @ApiModelProperty(value = "编码")
    private String code;
    @ApiModelProperty(value = "药材名称")
    private String name;
    @ApiModelProperty("药材别名")
    private List<String> aliasList;
    @ApiModelProperty(value = "饮片每克价格")
    @DecimalConvert
    private BigDecimal gramPrice;
    @ApiModelProperty(value = "上下架状态（0 上架 1 下架）")
    private Integer invalid;
    @ApiModelProperty(value = "相反药材（0 无 1 有）")
    private Integer conflict = 0;
    @ApiModelProperty(value = "最大剂量值")
    @DecimalConvert
    private BigDecimal maxDosage;
}
