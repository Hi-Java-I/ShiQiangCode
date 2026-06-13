package com.naiterui.ehp.bs.recommend.vo.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RecommendCureParamVO implements Serializable {

    private static final long serialVersionUID = 9207537832013355886L;

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("问诊(价格) (元)")
    private BigDecimal payAmountYuan;

}
