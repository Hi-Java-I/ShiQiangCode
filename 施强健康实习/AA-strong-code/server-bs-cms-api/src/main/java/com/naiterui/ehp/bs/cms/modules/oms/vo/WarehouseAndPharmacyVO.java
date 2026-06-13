package com.naiterui.ehp.bs.cms.modules.oms.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/12/29
 * @Description: 内部药房和外部药店
 */
@Data
@ApiModel(description = "内部药房和外部药店")
public class WarehouseAndPharmacyVO {
    @ApiModelProperty(value = "药店或者药房id")
    private Long wpId;
    @ApiModelProperty(value = "类型：0药房，1药店")
    private Integer wpType;
    @ApiModelProperty(value = "药房/药店名字")
    private String wpName;
}