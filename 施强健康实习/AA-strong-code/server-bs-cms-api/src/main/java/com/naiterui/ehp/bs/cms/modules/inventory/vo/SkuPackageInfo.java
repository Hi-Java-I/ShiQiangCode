package com.naiterui.ehp.bs.cms.modules.inventory.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description SkuPackageInfo
 * @since 2023/9/11
 */
@Data
public class SkuPackageInfo implements Serializable {

    @ApiModelProperty(value = "skuID")
    private Long skuId;

    @ApiModelProperty(value = "套餐数量")
    private Integer count;
}
