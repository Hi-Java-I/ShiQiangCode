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
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单商品信息")
public class OrderSkuInfoExtendVO implements Serializable {

    private static final long serialVersionUID = -649475999294664079L;

    @ApiModelProperty("skuId")
    private Long skuId;

    @ApiModelProperty("sku所在的处方ID")
    private Long recommendId;

    @ApiModelProperty("sku所在的处方编号")
    private String serialNumber;

    @ApiModelProperty("skuCode")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("spu编码")
    private String spuCode;

    /**
     * 中药表示每克单价
     */
    @ApiModelProperty("店铺最新价格(不包含活动价)(分)")
    private Long storeLatestPrice;

    /**
     * 如果sku享受套餐优惠  finalPrice！= storeLatestPrice
     */
    @ApiModelProperty("sku最终价格(分)")
    private Long finalPrice;

    @ApiModelProperty("商品零售建议价格(分)")
    private Long suggestedRetailPrice;

    @ApiModelProperty("【开方时】商品是否命中套餐(购买数量大于套餐数量即命中)")
    @Builder.Default
    private Boolean packageFlag = Boolean.FALSE;

    /**
     * 中药: finalPrice * ( quantity /1000 )
     * 西药:未命中套餐 = finalPrice * quantity)
     * 西药: 命中套餐 = ( quantity / count ) * packagePrice + ( quantity % count ) * finalPrice
     */
    @ApiModelProperty("商品最终购买总价格(单位分")
    private Long totalFinalPrice;

    @ApiModelProperty("商品店铺最新总价格(不包含活动价)(分)")
    private Long totalStoreLatestPrice;

    @ApiModelProperty("后台分类ID")
    private Long backstageCategoryId;

    @ApiModelProperty("sku类型")
    private Integer skuType;

    @ApiModelProperty("sku状态")
    private Integer skuStatus;

    /**
     * 中药存储:  pms_chinese_sku_info.id
     * 非中药存储: pms_western_medicine_specifications.id
     */
    @ApiModelProperty("商品库规格Id")
    private Long medicineId;

    @ApiModelProperty("商品库medicineName")
    private String medicineName;

    /**
     * 中药mg
     */
    @ApiModelProperty("sku购买数量")
    private Integer quantity;

    @ApiModelProperty("商品规格")
    private String specName;

    @ApiModelProperty("处方药标识 1-处方药 2-OTC")
    @Builder.Default
    private Integer rx = 1;

    @ApiModelProperty("商品图片")
    private List<String> imageUrlList;

    @ApiModelProperty("库存不足")
    @Builder.Default
    private Boolean stockLackFlag = Boolean.FALSE;

    @ApiModelProperty("sku是否存在")
    @Builder.Default
    private Boolean existFlag = Boolean.TRUE;

    @ApiModelProperty("库存信息(供应商库存大于sku购买数量的供应商库存信息)")
    private List<SkuCanStockDTO> stockInfoVOList;

    @ApiModelProperty("西药sku政策信息")
    private List<SkuLabelInfo> skuLabelInfoList;

    @ApiModelProperty("sku活动信息")
    private SkuActivityInfo skuActivityInfo;

    @ApiModelProperty("sku关联供应商信息")
    private List<Long> supplierInfo;


    @ApiModelProperty("商品政策明细信息")
    private List<SkuIncentivePolicyInfo> skuIncentivePolicyInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("西药sku政策信息")
    public static class SkuIncentivePolicyInfo implements Serializable {

        @ApiModelProperty("业务类型 0:平台中药方,1:协定方,4:推荐处方,5:健康用品,6:推荐套餐,7:单药品")
        private Integer sourceType;

        @ApiModelProperty("sku来源所属业务编码:协定方编码/推荐处方编码/活动套餐编码")
        private String sourceCode;

        @ApiModelProperty("【协定方/推荐处方/活动套餐】购买数量(活动套餐可能存在小数)")
        private BigDecimal quantity;

        @ApiModelProperty("sku数量")
        private Integer skuNum;

        @ApiModelProperty("政策ID")
        private Long policyId;

    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("西药sku政策信息")
    public static class SkuLabelInfo implements Serializable {

        private static final long serialVersionUID = -8606641589997118731L;

        @ApiModelProperty("标签ID")
        private Long id;

        @ApiModelProperty("标签名称")
        private String labelName;

        @ApiModelProperty("标签Icon")
        private String icon;

        @ApiModelProperty("是否为系统默认标签：1-系统默认值，2-自定义 @see SystemFlagEnum")
        private Integer systemFlag;

        @ApiModelProperty("systemFlag的中文值，1-系统默认值，2-自定义")
        private String systemFlagValue;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("sku最优活动信息")
    public static class SkuActivityInfo implements Serializable {

        private static final long serialVersionUID = -4935444381387218816L;

        @ApiModelProperty("套餐ID")
        private Long id;

        @ApiModelProperty("sku编码")
        private String skuCode;

        @ApiModelProperty("活动套餐名称")
        private String activityPackageName;

        @ApiModelProperty("活动套餐编码")
        private String activityPackageCode;

        @ApiModelProperty("单个套餐价格(分)")
        private Long activityPackagePrice;

        @ApiModelProperty("最终套餐sku优惠的单个价格(分)")
        private Long skuPrice;

        @ApiModelProperty("套餐包含商品数量")
        private Integer activityAmount;
    }
}
