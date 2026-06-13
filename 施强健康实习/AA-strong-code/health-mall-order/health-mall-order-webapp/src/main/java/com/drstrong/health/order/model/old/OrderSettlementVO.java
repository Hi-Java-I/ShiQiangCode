package com.drstrong.health.order.model.old;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.drstrong.health.order.constants.enums.DeliveryTypeEnum;
import com.drstrong.health.order.model.dto.MallOrderConfirmDTO;
import com.drstrong.health.order.model.dto.MallSettlementChineseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author huangpeng
 * @description OrderSettlementVO
 * @since 2023/10/30
 */
@ApiModel(value = "SettlementHealthPharmacyVO", description = "供应链四期新增订单结算信息")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderSettlementVO implements Serializable {

    @ApiModelProperty(value = "西药信息 (按医生拆单，每个医生一个 Settlement)")
    private SettlementTripartitePharmacyVO westMedications;

    @ApiModelProperty(value = "中药信息")
    private List<MallSettlementChineseVO> chineseMedications;

    @ApiModelProperty(value = "健康辅助方信息")
    private SettlementTripartitePharmacyVO healthProducts;

    @ApiModelProperty(value = "药房、药店邮费信息")
    private FreightVO freightVO;

    @ApiModelProperty(value = "内部药房订单总金额（不含邮费）")
    @Builder.Default
    private Integer warehouseAmount = 0;

    @ApiModelProperty(value = "实付邮费(分)")
    @Fen2Yuan
    @Builder.Default
    private Integer realFreight = 0;

    @ApiModelProperty(value = "实付总金额分（包括邮费）（元）")
    @Fen2Yuan
    @Builder.Default
    private Integer realPay = 0;

    @ApiModelProperty(value = "实付总金额分（包括邮费）（分）")
    @Builder.Default
    private Integer realFenPay = 0;

    @ApiModelProperty(value = "商品总金额（分）")
    @Fen2Yuan
    @Builder.Default
    private Integer totalAmount = 0;

    @ApiModelProperty(value = "实名状态(0:未实名, 1:已实名)")
    private Integer realNameStatus;

    @ApiModelProperty(value = "配送地址信息")
    private ShippingInfoVO shippingInfo;

    @ApiModelProperty(value = "配送方式")
    @Builder.Default
    private String shippingMethod = DeliveryTypeEnum.LOGISTICS_DELIVERY.getName();

    @ApiModelProperty(value = "总共满多少包邮")
    @Fen2Yuan
    private Integer totalOrderShippingPrice;

    @ApiModelProperty(value = "不能提交订单")
    @Builder.Default
    private Boolean cannotSubmitOrder = false;

    @ApiModelProperty(value = "不可购买西药")
    List<CartProductVO> cannotWest;

    @ApiModelProperty(value = "不可购买健康辅助方")
    List<CartProductVO> cannotHealth;

    /**
     * v2.0新增字段：b2c订单总价(分)
     */
    @ApiModelProperty(value = "b2c订单总价(分)，包含b2c的运费")
    @Builder.Default
    private Integer b2cTotalAmount = 0;

    /**
     * v2.0新增字段：b2c订单总价(分)
     */
    @ApiModelProperty(value = "b2c订单商品总价(分)，不包含b2c的运费")
    @Builder.Default
    private Integer b2cProductTotalAmount = 0;

    /**
     * v2.0新增字段：b2c内部药房需要扣减的运费
     */
    @ApiModelProperty(value = "b2c内部药房需要扣减的运费（分）")
    @Builder.Default
    private Integer b2cDeductionDeliveryAmount = 0;
    /**
     * v2.0新增字段：购物车信息分组
     */
    @ApiModelProperty(value = "购物车信息",hidden = true)
    Map<Integer, Set<Long>> cartTypeAndCartIdsMap;
    /**
     * v2.0新增字段：商城确认订单信息
     */
    @ApiModelProperty(value = "商城确认订单信息",hidden = true)
    private MallOrderConfirmDTO mallOrderConfirmDTO;
    /**
     *  key:类型（西药、中药、辅助方）  value 处方、辅助方id
     */
    @ApiModelProperty(value = "处方类型与处方信息",hidden = true)
    private Map<Integer, Set<Long>> prescriptionInfo;


    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("是否支持医保支付:0-不支持,1-支持")
    @Builder.Default
    private Integer hisPayFlag = 0;

    @ApiModelProperty("医保支付提示")
    private String hisPayTip;

    @ApiModelProperty("医保支付错误信息")
    private String hisPayErrorMsg;
}
