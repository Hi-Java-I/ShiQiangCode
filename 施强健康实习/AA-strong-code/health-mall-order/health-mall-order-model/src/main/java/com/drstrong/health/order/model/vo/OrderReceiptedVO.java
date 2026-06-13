package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderReceiptedVO {

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("子处方编码")
    private String instanceSn;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("收货时间")
    private Date receiverTime;

    @ApiModelProperty("父处方编码(无数据)不可直接取该值")
    private String parentInstanceSn;
}
