package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductListInfoVO implements Serializable {

    private static final long serialVersionUID = 3791913589559446114L;

    /**
     * skuId
     */
    @ApiModelProperty(value = "skuId")
    private Long skuId;

    /**
     * sku编码
     */
    @ApiModelProperty(value = "sku编码")
    private String skuCode;

    /**
     * sku名称（商品名 通用名 规格）
     */
    @ApiModelProperty(value = "sku名称")
    private String skuName;

    /**
     * sku类型(0-商品，1-药品，2-中药,3-协定方)
     */
    @ApiModelProperty(value = "sku类型")
    private Integer skuType;

    /**
     * 上下架状态
     */
    @ApiModelProperty(value = "上下架状态:0-已下架,1-已上架")
    private Integer skuStatus;

    /**
     * 店铺ID
     */
    @ApiModelProperty("店铺ID")
    private Long storeId;

    /**
     * 店铺名称
     */
    @ApiModelProperty("店铺名称")
    private String storeName;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String company;

    /**
     * 售价
     */
    @ApiModelProperty(value = "售价(元)")
    private BigDecimal salePrice;

    /**
     * 库存数量
     */
    @ApiModelProperty(value = "库存数量")
    private Long quantity;

    /**
     * 安全类别：1-处方药,2-OTC药品
     */
    @ApiModelProperty(value = "药品类别：1-处方药,2-OTC药品")
    private Integer rx;

    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    private String spec;

    /**
     * 用法用量
     */
    @ApiModelProperty(value = "用法用量")
    private String usage;

    /**
     * 常用药标识：0，否；1，是
     */
    @ApiModelProperty(value = "常用药标识：0，否；1，是")
    private Integer boxTag;

    /**
     * 推荐药标识：0，否；1，是
     */
    @ApiModelProperty(value = "推荐药标识：0，否；1，是")
    private Integer recommendTag;

    /**
     * 商品关联的套餐信息
     */
    @ApiModelProperty(value = "商品关联的套餐信息")
    private List<PackageInfoVO> packageInfoVOList;

    /**
     * 政策信息
     */
    @ApiModelProperty("政策信息(包含icon)")
    private List<OrderSkuInfoExtendVO.SkuLabelInfo> skuLabelInfoList;

    /**
     * 商品图片
     */
    @ApiModelProperty(value = "商品图片")
    private List<String> imageUrlList;

    /**
     * 健康药品是否库存不足
     */
    @ApiModelProperty(value = "健康药品是否库存不足")
    private Boolean healthUnderstock;

    @ApiModelProperty(value = "商品排序")
    private Integer sort;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("sku政策信息")
    public static class SkuLabelInfo implements Serializable {

        @ApiModelProperty("标签名称")
        private String labelName;

        @ApiModelProperty("标签Icon")
        private String icon;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("sku套餐信息")
    public static class PackageInfoVO implements Serializable {

        @ApiModelProperty("套餐名称")
        private String activityPackageName;

        @ApiModelProperty("套餐编码")
        private String activityPackageCode;

        @ApiModelProperty("套餐价格(元)")
        private BigDecimal activityPackagePrice;

        @ApiModelProperty("最终套餐sku优惠的单个价格(元)")
        private BigDecimal skuPrice;

        @ApiModelProperty("活动套餐备注")
        private String activityPackageRemark;

        @ApiModelProperty("套餐商品编码")
        private String skuCode;

        @ApiModelProperty("活动套餐商品名称")
        private String skuName;

        @ApiModelProperty("套餐商品数量")
        private Integer amount;
    }

}
