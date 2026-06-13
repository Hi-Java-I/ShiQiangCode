package com.drstrong.health.order.model.entity;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.drstrong.health.order.handler.OrderDiscountInfoTypeHandler;
import com.drstrong.health.order.handler.SkuIncentivePolicyInfoTypeHandler;
import com.drstrong.health.order.handler.SkuLabelInfoTypeHandler;
import com.drstrong.health.order.model.old.order.MedicineDetail;
import com.drstrong.health.order.model.vo.OrderStoreProductsVO;
import com.drstrong.health.order.model.vo.VirtualGoodsVO;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.drstrong.health.product.model.response.product.ConsultFeeResponse;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 订单中的单个商品明细表，保存下单商品快照信息
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName(value = "oms_order_item", autoResultMap = true)
public class OrderItemDO {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 0：健康辅助方；1：处方；2：自主购买
     */
    private Integer buyWay;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 店铺id
     */
    private Long storeId;

    /**
     * 供应商id
     */
    private Long supplierId;

    /**
     * 商品skuId
     */
    private Long skuId;

    /**
     * 商品code
     */
    private String skuCode;

    /**
     * 商品skuName
     */
    private String skuName;

    /**
     * sku的类型：0商品，1药品；2中药
     */
    private Integer productType;

    /**
     * 商品主图
     */
    private String masterImageUrl;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * spu编码
     */
    private String spuCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 售价
     */
    private Integer productAmount;

    /**
     * 不含运费，商品经过优惠后(目前没有优惠券，就是售价)的实付价格（分）,中药——数量*每克单价；西药——数量*单价
     */
    private Integer payAmount;

    /**
     * 西药:单个sku实付价格（扣除优惠）；中药：每克单价 （分）
     */
    private Integer oneSkuPayAmount;

    /**
     * 商品优惠后的店铺价格(分)
     */
    private Integer productPreferentialPrice;

    /**
     * 新药费单价(分)
     */
    private Integer medicineFee;

    /**
     * 商品规格
     */
    private String packValue;

    /**
     * 是否有积分或者优惠券抵扣？1是：0：否
     */
    @Builder.Default
    private Boolean hasDiscount = Boolean.FALSE;

    /**
     * 购买数量:中药mg西药=西药购买数量
     */
    private Integer quantity;

    /**
     * 三方药店商品进货价(分)
     */
    private Integer purchasePrice;

    /**
     * 商品分类id
     */
    private Long productCategoryId;

    /**
     * 商品属性 0-主推  1-常规
     */
    @Builder.Default
    private Integer commAttribute = 0;

    /**
     * 商品政策信息
     */
    @TableField(value = "label_detail", typeHandler = SkuLabelInfoTypeHandler.class)
    private List<SkuLabelInfo> labelDetail;

    /**
     * 商品活动信息
     */
    @TableField(value = "discount_info", typeHandler = OrderDiscountInfoTypeHandler.class)
    private OrderDiscountInfo discountInfo;

    /**
     * 废弃[阳光化结算项目]
     */
    @Deprecated
    @TableField(value = "incentive_policy_info", typeHandler = SkuIncentivePolicyInfoTypeHandler.class)
    private List<SkuIncentivePolicyInfo> incentivePolicyInfo;

    private Integer rx;

    private Integer medicineAttributeId;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @TableField(value = "changed_by", fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    @Builder.Default
    private Boolean delFlag = Boolean.FALSE;

    private Long businessId;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单明细优惠信息")
    public static class OrderDiscountInfo implements Serializable {

        private static final long serialVersionUID = -6220783287775038055L;

        @ApiModelProperty("优惠明细信息")
        private List<DiscountDeatilInfo> discountDeatilInfoList;

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        @JsonIgnoreProperties(ignoreUnknown = true)
        @ApiModel("订单明细优惠信息")
        public static class DiscountDeatilInfo implements Serializable {

            @ApiModelProperty("优惠类型")
            private Integer type;

            @ApiModelProperty("优惠ID")
            private Long id;

            @ApiModelProperty("优惠编码")
            private String code;
        }
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单明细政策信息")
    public static class SkuIncentivePolicyInfo implements Serializable {

        private static final long serialVersionUID = -6220783287775038055L;

        @ApiModelProperty("政策类型")
        private Integer policyType;

        @ApiModelProperty("政策值")
        private BigDecimal policyValue;

        @ApiModelProperty("政策收益人")
        private Long policyConfigId;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("sku政策信息")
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

    /**
     * 创建订单明细对象
     *
     * @param orderSubSn             子订单编号
     * @param userId                 用户id
     * @param buyWay                 购买方式
     * @param storeId                店铺id
     * @param supplierId             供应商id
     * @param medicineDetail         中药价格等相关明细数据
     * @param chineseSkuInfoExtendVO 中药产品信息
     */
    public void createByChineseMedicine(String orderSubSn, Long userId, BuyWayEnum buyWay, Long storeId, Long supplierId, MedicineDetail medicineDetail, ChineseSkuInfoExtendVO chineseSkuInfoExtendVO) {
        this.orderSn = orderSubSn;
        this.buyWay = buyWay.getCode();
        this.doctorId = medicineDetail.getDoctorId();
        this.storeId = storeId;
        this.supplierId = supplierId;
        //todo skuId
        //this.skuId = chineseSkuInfoExtendVO.ge
        this.skuCode = chineseSkuInfoExtendVO.getSkuCode();
        this.skuName = chineseSkuInfoExtendVO.getSkuName();
        this.productType = chineseSkuInfoExtendVO.getProductType();
        this.productId = chineseSkuInfoExtendVO.getMedicineId();
        //todo spuCode
        //this.spuCode = chineseSkuInfoExtendVO.getSpuCode;
        this.productName = chineseSkuInfoExtendVO.getMedicineName();
        this.productAmount = chineseSkuInfoExtendVO.getPrice().intValue();
        //每件商品均摊运费,由于目前以店铺为单位拆分子订单，所以一个店铺的商品子订单的运费公用
        //todo 后期添加优惠券相关的业务逻辑
        if (!hasDiscount) {
            this.payAmount = medicineDetail.getPrice().intValue();
        }
        this.oneSkuPayAmount = chineseSkuInfoExtendVO.getPrice().intValue();
        this.hasDiscount = Boolean.FALSE;
        this.quantity = medicineDetail.getQuantity();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = Boolean.FALSE;
    }

    public void createByVirtualGoods(String orderSubSn, Long userId, BuyWayEnum buyWay, ConsultFeeResponse consultFeeResponse, PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO, VirtualGoodsVO virtualGoodsDTO) {

        List<Long> supplierInfo = consultFeeResponse.getMallOrderConsultFee().getSupplierInfo();
        Long supplierId = CollUtil.isNotEmpty(supplierInfo) ? supplierInfo.get(0) : 0L;
        this.orderSn = orderSubSn;
        this.buyWay = buyWay.getCode();
        this.doctorId = prescriptionSimpleInstanceBO.getDoctorId();
        this.storeId = consultFeeResponse.getMallOrderConsultFee().getStoreId();
        this.supplierId = supplierId;
        this.skuCode = consultFeeResponse.getMallOrderConsultFee().getSkuCode();
        this.skuName = consultFeeResponse.getMallOrderConsultFee().getSkuName();
        this.productType = ProductTypeEnum.VIRTUAL_GOODS.getCode();
        this.productId = consultFeeResponse.getMallOrderConsultFee().getId();
        this.productName = consultFeeResponse.getMallOrderConsultFee().getSkuName();
        this.productAmount = consultFeeResponse.getMallOrderConsultFee().getPrice().intValue();
        //每件商品均摊运费,由于目前以店铺为单位拆分子订单，所以一个店铺的商品子订单的运费公用
        this.oneSkuPayAmount = consultFeeResponse.getMallOrderConsultFee().getPrice().intValue();
        this.hasDiscount = Boolean.FALSE;
        if (!hasDiscount) {
            this.payAmount = virtualGoodsDTO.getTotalPay().intValue();
        }
        this.quantity = virtualGoodsDTO.getQuantity();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = Boolean.FALSE;
    }

    public void createByProduct(String orderSubSn, Long userId, BuyWayEnum buyWay, Long storeId, OrderStoreProductsVO.ProductVO productVO) {
        this.orderSn = orderSubSn;
        this.buyWay = buyWay.getCode();
        this.storeId = storeId;
        this.skuId = productVO.getSkuId();
        this.skuCode = productVO.getSkuCode();
        this.skuName = productVO.getSkuName();
        this.masterImageUrl = productVO.getMasterImageUrl();
        this.productId = productVO.getProductId();
        this.spuCode = productVO.getSpuCode();
        this.productName = productVO.getProductName();
        this.productAmount = NumberUtils.bigDecimalYuanToIntegerCents(productVO.getProductAmount());
        this.purchasePrice = NumberUtils.bigDecimalYuanToIntegerCents(productVO.getPurchasePrice());
        //每件商品均摊运费,由于目前以店铺为单位拆分子订单，所以一个店铺的商品子订单的运费公用
        this.payAmount = NumberUtils.bigDecimalYuanToIntegerCents(productVO.getProductAmount());
        this.packValue = productVO.getPackValue();
        //todo 后期添加优惠券相关的业务逻辑
        this.hasDiscount = Boolean.FALSE;
        if (!hasDiscount) {
            this.payAmount = productAmount;
        }
        this.quantity = productVO.getQuantity();
        this.productCategoryId = productVO.getProductCategoryId();
        this.commAttribute = productVO.getCommAttribute();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = Boolean.FALSE;
    }
}
