package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * TODO
 *
 * @Description
 * @Author wxy
 * @Date 2025/11/6 16:28
 **/
@Data
public class ShippingInfoResponseVO {

    /**
     * 地址ID
     */
    @ApiModelProperty(value = "地址ID")
    private Long shippingInfoId;
    /**
     * 收货人
     */
    @ApiModelProperty(value = "收货人")
    private String receiver;
    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号")
    private String phone;
    /**
     * 省
     */
    @ApiModelProperty(value = "省")
    private String province;

    /**
     * 市
     */
    @ApiModelProperty(value = "市")
    private String city;

    /**
     * 区县
     */
    @ApiModelProperty(value = "区县")
    private String county;

    /**
     * 详细地址
     */
    @ApiModelProperty(value = "详细地址")
    private String addr;

    /**
     * 城市ID
     */
    @ApiModelProperty(value = "城市ID")
    private Long cityId;
    /**
     * 邮编
     */
    @ApiModelProperty(value = "邮编")
    private String zipcode;

    @ApiModelProperty("默认地址(0:否, 1:是)")
    private Integer defaultAddr;


    /**
     * 添加地址来源 0患者 1BD 2合作医院
     */
    @ApiModelProperty("添加地址来源 0患者 1BD 2合作医院")
    private Integer addSource;

    public String getFullAddress() {
        return this.province + this.city + this.county + this.addr;
    }
}
