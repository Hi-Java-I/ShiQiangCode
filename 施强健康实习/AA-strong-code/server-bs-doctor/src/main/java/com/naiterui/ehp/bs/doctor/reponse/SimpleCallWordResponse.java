package com.naiterui.ehp.bs.doctor.reponse;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SimpleCallWordResponse {

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "name")
    private String name;

    @ApiModelProperty(value = "commonName")
    private String commonName;

}
