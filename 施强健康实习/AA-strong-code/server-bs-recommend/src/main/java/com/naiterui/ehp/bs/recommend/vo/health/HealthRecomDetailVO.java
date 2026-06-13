package com.naiterui.ehp.bs.recommend.vo.health;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Auther: zkp
 * @Date: 2021/7/10
 */

@Data
public class HealthRecomDetailVO {

    private Long id;

    @ApiModelProperty(value = "健康辅助方ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "skuID")
    private Long skuId;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "商品名")
    private String skuName;

    private String name;

    @ApiModelProperty(value = "商品数量")
    private Integer quantity;

    @ApiModelProperty(value = "sku 售价")
    private Integer salePrice;

    @ApiModelProperty(value = "sku 售价(元)")
    private BigDecimal salePriceF2Y;

    private Date createdAt;

    @ApiModelProperty(value = "店铺id")
    private Long storeId;

    @ApiModelProperty("是否存在优惠单品套餐")
    private Boolean hasActivityPackage;

    @ApiModelProperty("单品套餐编码")
    private String activityPackageCode;

    public Boolean getHasActivityPackage() {
        return StrUtil.isNotBlank(activityPackageCode);
    }
}
