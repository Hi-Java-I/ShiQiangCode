package com.drstrong.health.order.model.old.order;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.model.vo.OrderStoreProductsVO;
import com.drstrong.health.ware.enums.SupplierEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.*;


/**
 * @Auther: lw
 * @Date: 2020/12/24
 * @Description:
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "SpliteOrderInfoVO", description = "订单详情VO")
public class SpliteOrderInfoVO {
    private static final long serialVersionUID = 2707251232277000349L;
    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ApiModelProperty(value = "下单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date orderTime;

    @ApiModelProperty(value = "订单状态")
    private Integer status;

    @ApiModelProperty(value = "订单状态名")
    private String statusName;

    @ApiModelProperty(value = "商品总额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "邮费")
    private BigDecimal freight;

    @ApiModelProperty(value = "优惠减免")
    private Integer couponPay;

    @ApiModelProperty(value = "实付金额")
    private BigDecimal realPay;

    @ApiModelProperty(value = "支付方式")
    private String payType;

    @ApiModelProperty(value = "支付方式")
    private Integer payTypeCode;

    @ApiModelProperty(value = "配送方式")
    private String carrier;

    @ApiModelProperty(value = "提示信息")
    private String tips;

    @ApiModelProperty(value = "收件人信息")
    private OrderReceiverVO receiverInfo;

    @ApiModelProperty(value = "订单备注")
    private String remark;
    
    @ApiModelProperty(value = "商品列表")
    private List<SpliteOrderDetailVO> items;
    /**
     * 商品数量
     */
    @ApiModelProperty(value = "商品数量")
    private Integer itemQuantity;
    @ApiModelProperty(value = "贴数")
    private Integer postsNum;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "小计")
    private Summation summation;
    @ApiModelProperty(value = "是否隐藏开发票，1-隐藏，0-不隐藏")
    private Integer hideInvoice;
    @ApiModelProperty("是否有售后单")
    private Boolean hasPostsale;

    @ApiModelProperty("支付状态：0未支付；1已支付；2部分退款；3全部退款（可以通过此字段判断是否有售后单）；4商品已全部退款，运费未退完")
    private Integer payStatus;

    @ApiModelProperty(value = "订单点评")
    private String reviewContent;

    @ApiModelProperty(value = "中药子订单")
    private List<SplitChineseOrderVO> chineseList;

    public BigDecimal getRealPay() {
        return null != realPay ? NumberUtil.div(String.valueOf(realPay), String.valueOf(100), 2) : null;
    }

    public BigDecimal getFreight() {
        return null != freight ? NumberUtil.div(String.valueOf(freight), String.valueOf(100), 2) : null;
    }

    public BigDecimal getTotalAmount() {
        return null != totalAmount ? NumberUtil.div(String.valueOf(totalAmount), String.valueOf(100), 2) : null;
    }

    public Integer getPostsNum() {
        return null != postsNum ? postsNum : 0;
    }

    public MyOrderVO convertChineseToMyOrderVO() {
        MyOrderVO myOrderVO = new MyOrderVO();
        myOrderVO.setOrderSn(this.getOrderSn());
        myOrderVO.setReviewContent(this.getReviewContent());
        myOrderVO.setPayStatus(this.getPayStatus());
        myOrderVO.setOrderStatus(this.getStatus());
        myOrderVO.setProductTotalNumber(Optional.ofNullable(summation).map(Summation::getNum).orElse(0));
        myOrderVO.setTotalAmount(this.getRealPay());
        myOrderVO.setDeliveryAmount(getFreight());
        myOrderVO.setCreatedAt(this.getOrderTime());
        List<OrderStoreProductsVO.ProductVO> productList = Lists.newArrayList();
        this.chineseList.forEach(x -> {
            if (CollUtil.isNotEmpty(x.getMedicineDetails())) {
                x.getMedicineDetails().forEach(medicineDetail -> {
                    OrderStoreProductsVO.ProductVO productVO = new OrderStoreProductsVO.ProductVO();
                    productVO.setSkuName(medicineDetail.getName());
                    productVO.setProductName(medicineDetail.getName());
                    productVO.setProductAmount(medicineDetail.getPrice());
                    productVO.setPayAmount(medicineDetail.getPrice().multiply(new BigDecimal(getPostsNum())));
                    productList.add(productVO);
                });
            }

        });
        OrderStoreProductsVO orderStoreProductsVO = new OrderStoreProductsVO();
//        orderStoreProductsVO.setSupplierId(SupplierEnum.TIANJIANG_SUPPLIER.getCode());
        orderStoreProductsVO.setStoreTotalAmount(getTotalAmount());
        orderStoreProductsVO.setProductList(productList);
        myOrderVO.setProductList(productList);
        myOrderVO.setProductGroupList(Collections.singletonList(orderStoreProductsVO));
        myOrderVO.setProductTotalAmount(getTotalAmount());
        return myOrderVO;
    }
}