package com.drstrong.health.order.model.old.order;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "Summation", description = "中药小计")
public class Summation implements Serializable {
    private static final long serialVersionUID = 8211243019560893785L;
    @ApiModelProperty(value = "药品数量")
    @NotNull(message = "药品数量不能为空")
    private Integer num;
    @ApiModelProperty(value = "药品克数")
    @NotNull(message = "药品克数不能为空")
    private BigDecimal grams;
    @ApiModelProperty(value = "药品价格")
    @NotNull(message = "药品价格不能为空")
    private BigDecimal prices;
}
