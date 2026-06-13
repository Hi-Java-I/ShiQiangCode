package com.drstrong.health.order.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/3/3 15:00
 * @ClassName: UpdateOrderAddressRequest
 * @Description : 修改收货地址Req
 */
@Data
@ApiModel("修改收货地址Req")
public class UpdateOrderAddressRequest {

    @ApiModelProperty("虚拟父订单SN / 子订单SN")
    private String orderSn;

    @ApiModelProperty("修改的地址ID")
    private Long shippingInfoId;
}
