package com.naiterui.ehp.bs.recommend.vo.mall;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author: zkp
 * @date: 2021/12/2
 */

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "MallPrescriptionDetailVO", description = "处方详情（健康商城使用）")
public class MallPrescriptionDetailVO {
    @ApiModelProperty(value = "购物车id")
    private Long cartItemId;
    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;
    @ApiModelProperty("skuId")
    private Long skuId;

    private Long medicineId;

    @ApiModelProperty("药品名称")
    private String name;
    @ApiModelProperty("购买数量")
    private Integer quantity;

    @ApiModelProperty("购买毫克")
    private Integer quantityMilliGram;
    @ApiModelProperty("商品价格 （分）")
    private Integer salePrice;
    @ApiModelProperty("商品价格 （元）")
    private BigDecimal salePriceF2Y;
    @ApiModelProperty("商品图片")
    private String imageUrl;

    private Integer agencyId;

    private Integer recomType;

    @ApiModelProperty("是否存在优惠单品套餐")
    private Boolean hasActivityPackage;

    @ApiModelProperty("单品套餐编码")
    private String activityPackageCode;

    public Boolean getHasActivityPackage() {
        return StrUtil.isNotBlank(activityPackageCode);
    }

    public Integer getQuantityMilliGram() {
        return quantity * 10;
    }

    public void setQuantityMilliGram(Integer quantityMilliGram) {
        this.quantityMilliGram = quantityMilliGram;
    }
}
