package com.naiterui.ehp.bs.recommend.vo.health;

import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("健康辅助方商品列表")
public class SkuInfo {

	@ApiModelProperty(value = "商品ID", required = true)
    private Long productId;

	@ApiModelProperty(value = "skuId", required = true)
    private Long skuId;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "spuCode")
    private String spuCode;

	@ApiModelProperty(value = "SKU名称", required = true)
    private String skuName;

	@ApiModelProperty(value = "数量", required = true)
    private int quantity;

	@ApiModelProperty(value = "商品价格（单位分）", required = true)
    private Integer salePrice;

    @ApiModelProperty(value = "商品价格（单位元）", required = true)
    private BigDecimal healthPrice;

    @ApiModelProperty(value = "商品属性")
    private  Integer commAttribute;

    @ApiModelProperty(value = "商品属性图标")
    private  String url;

    @ApiModelProperty(value = "店铺id")
    private  Long storeId = 0L;

    @ApiModelProperty(value = "店铺名称")
    private String storeName;

    @ApiModelProperty(value = "套餐编码")
    private String activityCode;

    @ApiModelProperty(value = "套餐包含sku个数")
    private Integer activitySkuQuantity;

    @ApiModelProperty(value = "处方sku参与的活动标识 0-未参加活动 1-单品套餐")
    private Integer activityType;

    @ApiModelProperty(value = "sku政策标签信息")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;

    @ApiModelProperty("套餐编码")
    private String packageCode;
}
