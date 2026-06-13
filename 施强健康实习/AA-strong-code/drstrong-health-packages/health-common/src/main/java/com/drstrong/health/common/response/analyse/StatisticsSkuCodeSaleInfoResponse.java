package com.drstrong.health.common.response.analyse;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticsSkuCodeSaleInfoResponse {

    @ApiModelProperty("skuCodes")
    private String skuCode;

    @ApiModelProperty("总销量")
    private BigDecimal saleCntTotal;
            
}
