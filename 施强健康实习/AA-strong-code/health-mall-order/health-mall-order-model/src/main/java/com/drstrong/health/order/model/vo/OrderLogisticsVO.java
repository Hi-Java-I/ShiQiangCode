package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: OrderLogisticsDetailVO
 * @Author:fant
 * @Description: 订单物流信息对象
 * @Date:Create in 20:27 2021/12/2
 * @version: v1.0
 */
@Accessors(chain = true)
@Data
@ApiModel("订单物流信息对象")
public class OrderLogisticsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("订单状态[旧业务使用]")
    private Integer orderStatus;

    @ApiModelProperty("物流公司")
    private String logisticsCompanyName;

    @ApiModelProperty("运单号码")
    private String deliveryId;

    @ApiModelProperty("收货地")
    private String address;

    @ApiModelProperty("物流路由列表")
    private List<DeliveryTraceInfoVO> traces;
}
