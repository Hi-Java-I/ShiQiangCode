package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "小计")
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class SummationVO implements Serializable {

    private static final long serialVersionUID = 7568418886104789896L;

    @ApiModelProperty(value = "药品数量")
    private Integer num;

    @ApiModelProperty(value = "药品克数")
    private BigDecimal grams;

    @ApiModelProperty(value = "药品价格")
    private BigDecimal prices;
}
