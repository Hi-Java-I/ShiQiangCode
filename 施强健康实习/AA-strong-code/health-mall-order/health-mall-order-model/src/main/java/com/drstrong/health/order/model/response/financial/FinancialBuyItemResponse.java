package com.drstrong.health.order.model.response.financial;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("财务报表商品购买明细")
public class FinancialBuyItemResponse extends FinancialResponse{
    @ApiModelProperty("sku编号")
    private String skuCode;
    @ApiModelProperty("sku名称")
    private String skuName;
    @ApiModelProperty("商品单价")
    private BigDecimal productAmount;
    @ApiModelProperty("实付单价")
    private BigDecimal oneSkuPayAmount;
    @ApiModelProperty("购买数量")
    private BigDecimal quantity;
    @ApiModelProperty("商品金额")
    private BigDecimal productTotalAmount;
    @ApiModelProperty("实付")
    private BigDecimal payAmount;
    @ApiModelProperty("发票编号")
    private String invoiceNum;
}
