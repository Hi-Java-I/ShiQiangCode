package com.drstrong.health.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/9/4 17:22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class HospitalShippingAddressDTO implements Serializable {
    private Long hospitalId;
    @ApiModelProperty(value = "收货地址-省份Id", name = "addressProvinceId")
    private Long addressProvinceId;
    @ApiModelProperty(value = "收货地址-市id", name = "addressCityId")
    private Long addressCityId;
    @ApiModelProperty(value = "收货地址-区id", name = "addressAreaId")
    private Long addressAreaId;
    @ApiModelProperty(value = "收货人", name = "receiver")
    private String receiver;
    @ApiModelProperty(value = "详细地址", name = "addr")
    private String addr;
    @ApiModelProperty(value = "电话", name = "addressPhone")
    private String addressPhone;
}
