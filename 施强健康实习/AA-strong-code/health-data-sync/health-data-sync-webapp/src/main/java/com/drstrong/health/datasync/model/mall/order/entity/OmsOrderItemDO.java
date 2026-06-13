package com.drstrong.health.datasync.model.mall.order.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.order.handler.OrderDiscountInfoTypeHandler;
import com.drstrong.health.order.handler.SkuIncentivePolicyInfoTypeHandler;
import com.drstrong.health.order.handler.SkuLabelInfoTypeHandler;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("oms_order_item")
public class OmsOrderItemDO implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;
    /**
     * 订单编号
     */
    private String orderSn;
    /**
     * 0：健康辅助方；1：处方；2：自主购买
     */
    @Builder.Default
    private Integer buyWay = 0;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 店铺id
     */
    @Builder.Default
    private Long storeId = 0L;
    /**
     * 供应商id
     */
    @Builder.Default
    private Long supplierId = 0L;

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
    @Builder.Default
    private String masterImageUrl = "";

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
    @Builder.Default
    private Long productAmount = 0L;
    /**
     * 不含运费，商品经过优惠后(目前没有优惠券，就是售价)的实付价格（分）,中药——数量*每克单价；西药——数量*单价
     */
    @Builder.Default
    private Long payAmount = 0L;
    /**
     * 西药：单个sku实付价格（扣除优惠）；中药：每克单价 （分）
     */
    @Builder.Default
    private Long oneSkuPayAmount = 0L;
    /**
     * 商品规格
     */
    private String packValue;

    /**
     * 是否有积分或者优惠券抵扣？1是：0：否
     */
    private Boolean hasDiscount = Boolean.FALSE;
    /**
     * 购买数量，中药=贴数*每贴数量，西药=西药购买数量
     */
    private Integer quantity;

    /**
     * 三方药店商品进货价(分)
     */
    @Builder.Default
    private Long purchasePrice = 0L;
    /**
     * 商品分类id
     */
    private Long productCategoryId;

    private Long eOrderItemId;
    /**
     * 商品属性 0-主推  1-常规
     */
    @Builder.Default
    private Integer commAttribute = 0;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 处方药标识 1：处方药；2：OTC
     */
    @Builder.Default
    private Integer rx = 0;

    /**
     * 药品属性，1常用药，2特效药
     */
    @Builder.Default
    private Integer medicineAttributeId = 0;

    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;

    /**
     * 商品政策信息
     */
    @TableField(value = "label_detail", typeHandler = SkuLabelInfoTypeHandler.class)
    private List<OrderItemDO.SkuLabelInfo> labelDetail;

    private Long businessId;

    /**
     * 商品活动信息
     */
    @TableField(value = "discount_info", typeHandler = OrderDiscountInfoTypeHandler.class)
    private OrderItemDO.OrderDiscountInfo discountInfo;

    @TableField(value = "incentive_policy_info", typeHandler = SkuIncentivePolicyInfoTypeHandler.class)
    private List<OrderItemDO.SkuIncentivePolicyInfo> incentivePolicyInfo;

    /**
     * 【新收费模式新增】单个商品优惠后的店铺价格(分)
     */
    private Integer productPreferentialPrice;

    /**
     * 【新收费模式新增】新药费单价(分)
     */
    private Integer medicineFee;
}
