package com.drstrong.health.order.model.response.order;

import com.drstrong.health.order.constants.enums.DeliveryTypeEnum;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description OrderDetailResponse
 * @since 2023/11/21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("订单详情(待付款订单详情是虚拟父订单维度｜其他为子订单维度)")
public class OrderInfoDetailResponse implements Serializable {

    public static final String ORDER_AUTO_CANCEL_TIPS = "1小时内未付款,订单将自动取消";

    @ApiModelProperty("订单编号(待付款状态下为虚拟父订单)")
    private String orderSn;

    @ApiModelProperty("订单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @ApiModelProperty("订单收货地址")
    private OrderAddressVO orderAddressVO;

    @ApiModelProperty("医药费(订单商品实付价格)(元)")
    private BigDecimal productAmount;

    @ApiModelProperty("问诊费(元)")
    @Builder.Default
    private BigDecimal consultationFee = BigDecimal.ZERO;

    @ApiModelProperty("运费金额(元)")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("支付总金额(元)")
    private BigDecimal payTotalAmount;

    @Deprecated
    @ApiModelProperty("优惠金额(元)")
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单状态-中文")
    private String orderStatusStr;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("订单子状态-中文")
    private String orderSubStatusStr;

    @ApiModelProperty("支付类型")
    private Integer payType;

    @ApiModelProperty("配送方式")
    @Builder.Default
    private String deliveryMethod = DeliveryTypeEnum.LOGISTICS_DELIVERY.getName();

    @ApiModelProperty("支付方式")
    private String paymentMethod;

    @ApiModelProperty("是否有售后单")
    @Builder.Default
    private Boolean hasPostsale = Boolean.FALSE;

    @ApiModelProperty("是否展示发票按钮")
    @Builder.Default
    private Boolean hideInvoice = Boolean.TRUE;

    @ApiModelProperty("提示")
    private String tips;

    @ApiModelProperty("订单备注")
    private String remark;

    @ApiModelProperty("订单点评")
    private String reviewContent;

    @ApiModelProperty("订单列表详情信息")
    private List<OrderDetailInfo> orderDetailInfoList;

    @ApiModelProperty("是否展示修改地址按钮，默认不展示")
    @Builder.Default
    private Boolean showUpdateAddress = Boolean.FALSE;

    @ApiModelProperty("私聊群id")
    private String privateGroupId;

    @ApiModelProperty("医生信息")
    private DoctorVO doctorVO;

    @ApiModelProperty("患者信息")
    private PatientVO patientVO;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单列表详情信息")
    public static class OrderDetailInfo implements Serializable {

        @ApiModelProperty("供应商ID")
        private Long supplierId;

        @ApiModelProperty("订单类型")
        private Integer orderType;

        @ApiModelProperty("订单列表明细信息")
        private List<OrderDetailInfoVO> orderDetailInfoVOList;
    }
}
