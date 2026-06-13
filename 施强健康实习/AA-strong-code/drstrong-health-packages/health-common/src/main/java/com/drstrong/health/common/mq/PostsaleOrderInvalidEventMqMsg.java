package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostsaleOrderInvalidEventMqMsg extends CommonWorkOrderMqMsg {

    @ApiModelProperty("处方笺编号")
    private String serialNumber;

    @ApiModelProperty("失效类型 1在线确认收货 2线上退款 3线下退款 4中宝取消订单回调")
    private Integer invalidType;
}
