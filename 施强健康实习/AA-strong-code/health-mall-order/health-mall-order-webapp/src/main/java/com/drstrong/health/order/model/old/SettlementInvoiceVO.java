package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@ApiModel(value = "SettlementInvoiceVO", description = "结算页发票信息" )
public class SettlementInvoiceVO {

    @ApiModelProperty(value = "发票类型(0:电子发票, 1:纸质发票)")
    private Integer type;

    @ApiModelProperty(value = "发票类型名称")
    private String name;

}
