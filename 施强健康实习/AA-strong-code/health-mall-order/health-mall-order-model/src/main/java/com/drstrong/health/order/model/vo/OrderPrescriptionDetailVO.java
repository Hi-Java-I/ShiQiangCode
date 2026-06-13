package com.drstrong.health.order.model.vo;

import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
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

/**
 * @author liuqiuyi
 * @date 2023/10/31 15:03
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("创建订单的处方详情,包含sku等信息")
public class OrderPrescriptionDetailVO implements Serializable {
    private static final long serialVersionUID = -1777915707553160948L;

    @ApiModelProperty("购物车id")
    private Long cartItemId;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("联合处方编号")
    private String serialNumber;

    @ApiModelProperty("子处方笺编号")
    private String recommendSerialNumber;

    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ApiModelProperty("协定方名称")
    private String prescriptionName;

    @ApiModelProperty("【协定方】政策ID")
    private Long policyId;

    @ApiModelProperty("新版政策值")
    private String policyValueInfo;

    @ApiModelProperty("政策值额外信息 存科室医院等信息")
    private String policyExtendInfo;

    @Deprecated
    @ApiModelProperty("【协定方】政策详情")
    private SkuPolicyDetailVO skuPolicyDetailVO;

    @ApiModelProperty("【协定方】协定方类型(1-平台,2-合作)")
    private Integer agreementType;

    @ApiModelProperty("【协定方】权属人")
    private Long agreementProprietor;

    @ApiModelProperty("处方类型")
    private Integer recommendType;

    @ApiModelProperty("处方剂型:1-颗粒剂,2-丸剂")
    private Integer dosageType;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者ucid")
    private Long ucPatientId;

    @ApiModelProperty("互联网医院id")
    private Long agencyId;

    @ApiModelProperty("店铺id")
    private Long storeId;

    @ApiModelProperty("【协定方】购买数量")
    private Integer quantity;

    @ApiModelProperty("【协定方】实例原单价(分)")
    private Long agreementOriginalPrice;

    /**
     * 【新收费模式】
     * agreementTotalPrice = medicineFee + policyFee + serviceRoundOffFee + doctorSelfSetFee - policyPreferentialFee
     */
    @ApiModelProperty("【协定方】实例实付单价(分)")
    private Long agreementPrice;

    @ApiModelProperty("【协定方】新药费单价(分)")
    private Long agreementMedicineFee;

    /**
     * agreementOriginalPrice * quantity
     */
    @ApiModelProperty("【协定方】实例原单价(分)")
    private Long agreementOriginalTotalPrice;

    /**
     * 【新收费模式】
     * agreementTotalPrice = agreementPrice * quantity
     */
    @ApiModelProperty("协定方实例单价(分) * 贴数")
    private Long agreementTotalPrice;

    @ApiModelProperty("sku详情")
    private List<OrderSkuDetailInfo> skuDetailDTOList;

    @ApiModelProperty("虚拟商品详情")
    private List<OrderSkuDetailInfo> virtualGoodsInfoList;

    @ApiModelProperty("协定方政策费用信息")
    private SaleFeeInfo saleFeeInfo;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("创建订单的SKU详情")
    public static class OrderSkuDetailInfo implements Serializable {

        private static final long serialVersionUID = -5260189694725565492L;

        @ApiModelProperty("skuId,业务中推荐使用 skuCode")
        private Long skuId;

        @ApiModelProperty("sku编码,业务中推荐使用")
        private String skuCode;

        @ApiModelProperty("规格编码")
        private String specCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("商品库medicineId")
        private Long medicineId;

        @ApiModelProperty("商品库medicineName")
        private String medicineName;

        @ApiModelProperty("后台分类ID")
        private Long backstageCategoryId;

        @ApiModelProperty("购买数量")
        private Integer quantity;

        @ApiModelProperty("商品类型")
        private Integer productType;

        @ApiModelProperty("店铺最新价格(优惠前)(分)")
        private Long storeLatestPrice;

        @ApiModelProperty("店铺最新优惠价格(优惠后)(分)")
        private Long productPreferentialPrice;

        @ApiModelProperty("新药费单价(分)")
        private Long medicineFee;

        /**
         * 【新收费模式】
         * finalPrice = medicineFee + policyFee + serviceRoundOffFee + doctorSelfSetFee - policyPreferentialFee
         */
        @ApiModelProperty("sku最终实付价格(分)")
        private Long finalPrice;

        @ApiModelProperty("商品是否命中套餐")
        private Boolean packageFlag;

        /**
         * totalFinalPrice = finalPrice * quantity
         */
        @ApiModelProperty("商品最终购买总价格(单位分")
        private Long totalFinalPrice;

        @ApiModelProperty("商品店铺最新总价格(不包含活动价)(分)")
        private Long totalStoreLatestPrice;

        @ApiModelProperty("sku状态")
        private Integer skuStatus;

        @ApiModelProperty("库存不足")
        @Builder.Default
        private Boolean stockLackFlag = Boolean.FALSE;

        @ApiModelProperty("sku是否存在")
        @Builder.Default
        private Boolean existFlag = Boolean.TRUE;

        @ApiModelProperty("处方药标识 1-处方药 2-OTC")
        private Integer rx;

        @ApiModelProperty("商品规格")
        private String specName;

        @ApiModelProperty("sku关联供应商信息")
        private List<Long> supplierInfo;

        @ApiModelProperty("商品图片")
        private List<String> imageUrlList;

        @ApiModelProperty("商品库存信息(供应商库存大于sku购买数量的供应商库存信息)")
        private List<SkuInventoryInfo> skuCanStockList;

        @ApiModelProperty("sku活动信息")
        private SkuActivityInfo skuActivityInfo;

        @ApiModelProperty("西药sku政策信息(优先级排序后,包含icon)")
        private List<SkuLabelInfo> skuLabelInfoList;

        @ApiModelProperty("商品收入政策信息")
        private List<SkuIncentivePolicyInfo> skuIncentivePolicyInfoList;

    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("西药sku标签信息")
    public static class SkuLabelInfo implements Serializable {

        private static final long serialVersionUID = -2220783287775038055L;

        @ApiModelProperty("标签ID")
        private Long id;

        @ApiModelProperty("政策名称")
        private String labelName;

        @ApiModelProperty("政策Icon")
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

        private static final long serialVersionUID = -6220783287775038055L;

        @ApiModelProperty("套餐ID")
        private Long id;

        @ApiModelProperty("sku编码")
        private String skuCode;

        @ApiModelProperty("sku活动套餐名称")
        private String activityPackageName;

        @ApiModelProperty("sku活动编码")
        private String activityPackageCode;

        @ApiModelProperty("套餐价格(分)")
        private Long activityPackagePrice;

        @ApiModelProperty("套餐包含商品数量")
        private Integer activityAmount;

        @ApiModelProperty("最终套餐sku优惠的单个价格(分)")
        private Long skuPrice;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("sku可用库存返回值")
    public static class SkuInventoryInfo implements Serializable {
        private static final long serialVersionUID = -6220783287775038055L;

        @ApiModelProperty("sku编码")
        private String skuCode;

        @ApiModelProperty("供应商ID")
        private Long supplierId;

        @ApiModelProperty("供应商名称")
        private String supplierName;

        @ApiModelProperty("可销库存(中药未毫克，其余为个数)")
        private Long availableQuantity;

        @ApiModelProperty("成本价格(分)")
        private Long costPrice;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("西药sku政策信息(来源)")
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

        @ApiModelProperty("新版政策值")
        private String policyValueInfo;

        @ApiModelProperty("政策值额外信息 存科室医院等信息")
        private String policyExtendInfo;

        @ApiModelProperty("商品政策费用信息")
        private SaleFeeInfo saleFeeInfo;
    }

    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("销售费用明细(分)")
    public static class SaleFeeInfo implements Serializable {

        @ApiModelProperty("新药费")
        private BigDecimal medicineFee;

        @ApiModelProperty("政策费用")
        private BigDecimal policyFee;

        @ApiModelProperty("服务取整费用")
        private BigDecimal serviceRoundOffFee;

        @ApiModelProperty("政策优惠费用")
        private BigDecimal policyPreferentialFee;

        @ApiModelProperty("医生自设费用")
        private BigDecimal doctorSelfSetFee;

        @ApiModelProperty("产权费")
        private BigDecimal propertyFee;

        @ApiModelProperty("结算政策")
        private List<Long> policyInfoOwnerIds;

        @ApiModelProperty("结算政策指标")
        private String calculationDimensions;

        @ApiModelProperty("产权收益人ID")
        private Long propertyOwnerId;

        @ApiModelProperty("销售受益人ID")
        private Long ucDoctorId;

        @ApiModelProperty("医院ID")
        private Long hospitalId;

        @ApiModelProperty("科室ID")
        private Long departmentId;

        @ApiModelProperty("医生团队ID")
        private Long doctorTeamId;

        @ApiModelProperty("平摊比例 * 数量")
        private BigDecimal recommendPackageQuantity;
    }
}
