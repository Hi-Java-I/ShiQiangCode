package com.naiterui.ehp.bs.cms.modules.oms.vo;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *      更新订单
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-07-08 14:15
 * @since 1.0.0
 */
@Data
public class UpdateOrderVO implements java.io.Serializable {
    private static final long serialVersionUID = 4100552763130483810L;
    /**
     * 订单ID
     */
    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    /**
     * 仓库ID
     */
    @ApiModelProperty(value = "仓库ID")
    private Long warehouseId;

    /**
     * 收货人
     */
    @ApiModelProperty(value = "收货人")
    private String receiver;

    /**
     * 城市ID
     */
    @ApiModelProperty(value = "城市ID")
    private Long cityId;

    /**
     * 详细地址
     */
    @ApiModelProperty(value = "详细地址")
    private String address;

    /**
     * 邮编
     */
    @ApiModelProperty(value = "邮编")
    private String zipcode;

    /**
     * 电话
     */
    @ApiModelProperty(value = "电话")
    private String phone;
}
