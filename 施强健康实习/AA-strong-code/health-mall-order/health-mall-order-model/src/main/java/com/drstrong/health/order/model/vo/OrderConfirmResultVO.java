package com.drstrong.health.order.model.vo;

import com.drstrong.health.order.constants.enums.DeliveryTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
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
 * @date 2023/10/31 16:08
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("订单结算VO")
public class OrderConfirmResultVO implements Serializable {

    private static final long serialVersionUID = 4214100247298337339L;

    /**
     * 购物车处方详情
     * 备注:只用于后台订单创建【不做前端数据展示】
     */
    @ApiModelProperty("购物车处方详情")
    private List<OrderPrescriptionDetailVO> orderPrescriptionDetailVOList;

    /**
     * 拆单结果(供应商维度)
     * 备注:只用于后台订单创建【不做前端数据展示】
     */
    @ApiModelProperty("拆单结果(供应商维度)")
    private List<SupplierOrderInfo> supplierOrderInfoList;

    @Deprecated
    private List<SupplierOrderSkuInfo> supplierOrderSkuInfoList;

    /**
     * 治疗方案药品信息 【仅做前端数据展示】
     */
    @ApiModelProperty("治疗方案药品信息")
    private List<TreatmentPlanDetailInfo> treatmentPlanDetailInfoList;

    /**
     * 库房商品信息(异常)
     */
    @ApiModelProperty("库房商品信息")
    @Builder.Default
    private List<OrderAbnormalSkuInfo> orderAbnormalSkuInfoList = Lists.newArrayList();

    /**
     * 订单价格详情
     * 备注:只做做前端数据展示
     */
    @ApiModelProperty("订单价格详情")
    private OrderPriceInfo orderPriceInfo;

    @ApiModelProperty("邮费")
    private OrderPostageDetailVO orderPostageDetailVO;

    @ApiModelProperty("商品实付总价 + 邮费(分)")
    @Builder.Default
    private BigDecimal payTotalAmount = BigDecimal.ZERO;

    @ApiModelProperty("商品总价(包含问诊费)(分)")
    @Builder.Default
    private BigDecimal productTotalAmount = BigDecimal.ZERO;

    @Deprecated
    @ApiModelProperty("优惠金额(分)")
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @ApiModelProperty("是否有地址信息")
    @Builder.Default
    private Boolean hasAddress = Boolean.FALSE;

    @ApiModelProperty("地址信息")
    private OrderAddressVO address;

    @ApiModelProperty("收货地址的区域id")
    private Long cityId;

    @ApiModelProperty("支付方式:1-微信支付,3-支付宝支付")
    private Integer payType;

    @ApiModelProperty("是否允许医保支付")
    @Builder.Default
    private Boolean hisPayFlag = Boolean.FALSE;

    @ApiModelProperty("医保支付提示")
    private String hisPayTip;

    @ApiModelProperty("医保支付错误信息")
    private String hisPayErrorMsg;

    @ApiModelProperty("患者是否实名认证")
    @Builder.Default
    private Boolean realNameAuthenticationFlag = Boolean.TRUE;

    @ApiModelProperty("是否能够提交订单")
    @Builder.Default
    private Boolean canSubmitOrder = Boolean.FALSE;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单价格详情(单位元,用作前端展示)")
    public static class OrderPriceInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("总的问诊费(元)")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal totalConsultationFee = BigDecimal.ZERO;

        @ApiModelProperty("总的医药费(元)")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal totalMedicineFee = BigDecimal.ZERO;

        /**
         * productTotalAmount = totalConsultationFee + totalMedicineFee
         */
        @ApiModelProperty("商品实付总价(元)")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal productTotalAmount = BigDecimal.ZERO;

        @ApiModelProperty("订单总邮费(元)")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal totalSupplierPostageAmount = BigDecimal.ZERO;

        /**
         * payTotalAmount = productTotalAmount + totalSupplierPostageAmount
         */
        @ApiModelProperty("商品总价 + 邮费(元)")
        @Builder.Default
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal payTotalAmount = BigDecimal.ZERO;

        @ApiModelProperty("优惠金额(元)")
        @Builder.Default
        @Deprecated
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        private BigDecimal discountAmount = BigDecimal.ZERO;

        @ApiModelProperty("配送方式")
        @Builder.Default
        private String shippingMethod = DeliveryTypeEnum.LOGISTICS_DELIVERY.getName();
    }

}
