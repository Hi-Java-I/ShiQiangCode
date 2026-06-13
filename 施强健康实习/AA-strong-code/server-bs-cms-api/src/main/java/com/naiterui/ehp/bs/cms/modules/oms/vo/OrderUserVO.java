package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

@Data
public class OrderUserVO implements java.io.Serializable {
    private static final long serialVersionUID = 8034679065097479644L;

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
    // @SensitiveMobile
    @ApiModelProperty(value = "电话")
    private String phone;

}
