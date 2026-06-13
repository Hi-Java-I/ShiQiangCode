package com.naiterui.ehp.bs.recommend.vo.chinese.req.sub;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.json.DecimalConvert;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "小计")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Summation implements Serializable {
    private static final long serialVersionUID = 8211243019560893785L;
    @ApiModelProperty(value = "药品数量")
    @NotNull(message = "药品数量不能为空")
    @Min(1)
    private Integer num;
    @ApiModelProperty(value = "药品克数")
    @NotNull(message = "药品克数不能为空")
    @DecimalMin("0.01")
    @DecimalConvert
    private BigDecimal grams;
    @ApiModelProperty(value = "药品价格")
    @NotNull(message = "药品价格不能为空")
    @DecimalMin("0.01")
    @DecimalConvert
    private BigDecimal prices;
}
