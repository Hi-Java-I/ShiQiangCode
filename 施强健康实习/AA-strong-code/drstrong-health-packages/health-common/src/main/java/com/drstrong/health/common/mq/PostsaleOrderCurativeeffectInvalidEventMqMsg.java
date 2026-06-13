package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostsaleOrderCurativeeffectInvalidEventMqMsg extends CommonWorkOrderMqMsg {

    @ApiModelProperty("处方笺编号")
    private Set<String> serialNumberList;

    @ApiModelProperty("处方id")
    private Set<Long> recommIds;

    @ApiModelProperty("修改人")
    private Long changeAt;

    @ApiModelProperty("订单Sn")
    private String orderSn;

}
