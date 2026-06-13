package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultPayInfoDTO {

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单状态（1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款）")
    private Integer payStatus;

    @ApiModelProperty("应付金额")
    private Integer shouldPayAmount;

}
