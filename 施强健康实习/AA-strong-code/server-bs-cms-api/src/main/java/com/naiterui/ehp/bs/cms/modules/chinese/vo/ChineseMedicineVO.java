package com.naiterui.ehp.bs.cms.modules.chinese.vo;

import com.naiterui.ehp.bs.cms.common.json.DecimalConvert;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "中药材列表对象")
public class ChineseMedicineVO implements Serializable {
    private static final long serialVersionUID = -2314922954404176492L;
    @ApiModelProperty(value = "编码")
    private String code;
    @ApiModelProperty(value = "药材名称")
    private String name;
    @ApiModelProperty(value = "颗粒/饮片转化系数")
    @DecimalConvert
    private BigDecimal coefficient;
    @ApiModelProperty(value = "每克价格")
    @DecimalConvert
    private BigDecimal gramPrice;
}
