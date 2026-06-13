package com.naiterui.ehp.bs.recommend.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Builder;
import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * 物流信息
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
public class ShippingInfoVO implements java.io.Serializable {

    private static final long serialVersionUID = 5416244794291404831L;
    @ApiModelProperty(value = "物流单号")
    private String number;

    @ApiModelProperty(value = "承运人")
    private String carrier;

    @ApiModelProperty(value = "订单状态")
    private String orderStatusName;

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "收货地址")
    private String address;

    @ApiModelProperty(value = "物流轨迹")
    private List<DeliveryTraceInfoVO> traces;

}
