package com.drstrong.health.order.model.old.order;

import com.drstrong.health.order.model.vo.OrderStoreProductsVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/12/24
 * @Description:
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "PaymentByOthersDetailInfoVO", description = "他人代付查看订单详情")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentByOthersDetailInfoVO {
    @ApiModelProperty(value = "订单ID")
    private Long orderId;
    @ApiModelProperty(value = "患者ID")
    private Long ucPatientId;
    @ApiModelProperty(value = "发起人")
    private String createdBy;
    /**
     * 头像地址
     */
    @ApiModelProperty(value = "头像地址")
    private String headUrl;
    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ApiModelProperty(value = "下单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;

    @ApiModelProperty(value = "订单状态 1 待付款  2 待发货  3 待收货 4 已完成 5 已取消 ")
    private Integer status;

    @ApiModelProperty(value = "是否支付 true-已支付 false-未支付")
    private Boolean payStatus;

    @ApiModelProperty(value = "订单状态名")
    private String statusName;

    @ApiModelProperty(value = "实付金额")
    private BigDecimal realPay;

    @ApiModelProperty(value = "配送费")
    private BigDecimal deliveryAmount;

    @ApiModelProperty(value = "剩余时间 单位秒 为负表示已超时")
    private Long timeLeft;

    @ApiModelProperty(value = "西药商品列表")
    private List<OrderItemVO> items;
    /**
     * 商品数量
     */
    @ApiModelProperty(value = "商品数量")
    private Integer itemQuantity;
    @ApiModelProperty(value = "贴数")
    private Integer postsNum;
    @ApiModelProperty(value = "中药药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "小计")
    private Summation summation;

    @ApiModelProperty(value = "中药子订单")
    private List<SplitChineseOrderVO> chineseList;
    @ApiModelProperty(value = "支付相关信息")
    private OrderPayInfoVO orderPayInfoVO;
    @ApiModelProperty(value = "中药药品")
    private List<OrderStoreProductsVO.ProductExtraVO> productExtraVOList;
}