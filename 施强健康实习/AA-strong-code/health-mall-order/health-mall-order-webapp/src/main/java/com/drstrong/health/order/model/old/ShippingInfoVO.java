package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "ShippingInfoVO", description = "配送地址信息")
public class ShippingInfoVO {

    @ApiModelProperty(value = "用户收获地址Id")
    private Long shippingInfoId;

    @ApiModelProperty(value = "完整的收获地址信息")
    private String fullAddress;

    @ApiModelProperty(value = "收货人")
    private String receiver;

    @ApiModelProperty(value = "收货人电话")
    private String phone;
    
    @ApiModelProperty(value = "省份")
    private String province;

}