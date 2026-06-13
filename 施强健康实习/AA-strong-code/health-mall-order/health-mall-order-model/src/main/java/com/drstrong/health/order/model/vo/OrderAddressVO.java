package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName: OrderAddressVO
 * @Author:fant
 * @Description: 订单收货地址
 * @Date:Create in 15:47 2021/12/2
 * @version: v1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("订单收货地址")
public class OrderAddressVO implements Serializable {
    private static final long serialVersionUID = 128431976082586546L;

    @ApiModelProperty(value = "订单编号")
    private String orderSn;
    /**
     * 地址ID
     */
    @ApiModelProperty(value = "地址ID")
    private Long shippingInfoId;
    /**
     * 收货人姓名
     */
    @ApiModelProperty("收货人姓名")
    private String receiverName;
    /**
     * 收货人电话
     */
    @ApiModelProperty("收货人电话")
    private String phone;
    /**
     * 收货人邮编
     */
    @ApiModelProperty("收货人邮编")
    private String postCode;
    /**
     * 城市Id
     */
    @ApiModelProperty("城市Id")
    private Long cityId;
    /**
     * 收货人所在城市
     */
    @ApiModelProperty("收货人所在城市")
    private String city;
    /**
     * 收货人所在区县
     */
    @ApiModelProperty("收货人所在区县")
    private String county;
    /**
     * 收货人所在省份
     */
    @ApiModelProperty("收货人所在省份")
    private String province;
    /**
     * 收货人详细地址
     */
    @ApiModelProperty("收货人详细地址")
    private String detailAddress;
    /**
     * 完整地址
     */
    @ApiModelProperty("完整地址")
    private String fullAddress;

    @ApiModelProperty(value = "是否为老订单标识 0-新订单,1-老订单")
    private Integer oldOrderFlag;

    @ApiModelProperty(value = "操作人", hidden = true)
    private Long operatorId;

    @ApiModelProperty(value = "订单 id", hidden = true)
    private Long orderId;

    @ApiModelProperty(value = "默认地址(0:否, 1:是)")
    private Integer defaultAddr;

    public void setFullAddressByVO(OrderAddressVO orderAddressVO) {
        this.fullAddress = orderAddressVO.getProvince() + orderAddressVO.getCity() + orderAddressVO.getCounty() + orderAddressVO.getDetailAddress();
    }
}
