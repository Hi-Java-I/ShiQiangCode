package com.drstrong.health.order.model.response.financial;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("中药运费收入明细")
public class FinancialBuyFreightResponse extends FinancialResponse{
    @ApiModelProperty("运费")
    private BigDecimal freight;
}
