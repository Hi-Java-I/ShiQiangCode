package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author zkp
 * @Date 2022/8/1 9:43
 **/
@ApiModel(value = "FreightVO", description = "邮费VO")
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FreightVO implements Serializable {

    private static final long serialVersionUID = -6303818796015370269L;


    @ApiModelProperty(value = "内部药房邮费（分）")
    private Integer warehouseFreight;

    @ApiModelProperty(value = "三方药店邮费（分）")
    private Integer pharmacyFreight;


    @ApiModelProperty(value = "最终邮费")
    private Integer freight;

}
