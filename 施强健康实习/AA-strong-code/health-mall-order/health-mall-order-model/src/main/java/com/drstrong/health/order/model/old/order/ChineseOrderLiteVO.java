package com.drstrong.health.order.model.old.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.model.vo.OrderStoreProductsVO;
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
import java.util.Date;
import java.util.List;
import java.util.Optional;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ChineseOrderLiteVO", description = "兼容中药订单列表对象")
public class  ChineseOrderLiteVO implements Serializable {
    private static final long serialVersionUID = -6792536893864166352L;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;
    @ApiModelProperty(value = "是否需要请求拆单订单接口")
    private Boolean requestSpliteOrder = false;
    @ApiModelProperty(value = "订单号")
    private String orderSn;
    @ApiModelProperty(value = "parent 订单号")
    private String parentOrderSn;
    @ApiModelProperty(value = "订单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;
    @ApiModelProperty(value = "订单状态(1、待付款, 2、待发货, 3、已发货, 4、已完成, 5、已取消, 6、退货中, 6、已退货, 7、已关闭)")
    private Integer status;
    @ApiModelProperty("支付类型")
    private Integer payType;
    @ApiModelProperty(value = "支付状态：0-未支付 1-已支付")
    private Integer payStatus;
    @ApiModelProperty(value = "开正票状态 （2开票中 3开票成功 4开票失败）")
    private Integer invoiceStatus;
    @ApiModelProperty(value = "开红票状态 （2开票中 3开票成功 4开票失败）")
    private Integer invoiceRefundStatus;
    @ApiModelProperty(value = "订单状态描述")
    private String statusDescribe;
    @ApiModelProperty(value = "商品数")
    private Integer quantity;
    @ApiModelProperty(value = "实付总金额")
    private BigDecimal realPay;
    @ApiModelProperty(value = "商品列表")
    private List<OrderItemVO> items;
    @ApiModelProperty(value = "订单提示")
    private String tips;
    @ApiModelProperty(value = "运费")
    private BigDecimal freight;
    @ApiModelProperty(value = "贴数")
    private Integer postsNum;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "小计")
    private Summation summation;
    @ApiModelProperty(value = "是否隐藏开发票，1-隐藏，0-不隐藏")
    private Integer hideInvoice;
    @ApiModelProperty(value = "订单处方类型  1-西药 2-中药 3-辅助方")
    private Integer recomType;
    @ApiModelProperty(value = "true-有售后单 false-无售后单 ")
    private Boolean hasPostsale;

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

    public Integer getPostsNum() {
        return null != postsNum ? postsNum : 0;
    }

    public MyOrderVO convertChineseToMyOrderVO() {
        MyOrderVO myOrderVO = new MyOrderVO();
        myOrderVO.setOrderSn(this.getOrderSn());
        myOrderVO.setReviewContent(this.getReviewContent());
        myOrderVO.setParentOrderSn(this.getParentOrderSn());
        myOrderVO.setPayStatus(this.getPayStatus());
        myOrderVO.setOrderStatus(this.getStatus());
        myOrderVO.setInvoiceStatus(this.getInvoiceStatus());
        myOrderVO.setProductTotalNumber(this.getQuantity());
        myOrderVO.setTotalAmount(this.getRealPay());
        myOrderVO.setDeliveryAmount(getFreight());
        myOrderVO.setCreatedAt(this.getCreatedAt());
        List<OrderStoreProductsVO.ProductVO> productList = Lists.newArrayList();
        this.chineseList.forEach(x -> {
            if (CollUtil.isNotEmpty(x.getMedicineDetails())) {
                x.getMedicineDetails().forEach(medicineDetail -> {
                    OrderStoreProductsVO.ProductVO productVO = new OrderStoreProductsVO.ProductVO();
                    productVO.setSkuName(medicineDetail.getName());
                    productVO.setProductName(medicineDetail.getName());
                    productVO.setProductAmount(medicineDetail.getPrice());
                    productVO.setPayAmount(NumberUtil.round(NumberUtil.mul(medicineDetail.getPrice(), new BigDecimal(getPostsNum())), 2));
                    productList.add(productVO);
                });
            }

        });
        myOrderVO.setProductList(productList);
        myOrderVO.setProductTotalAmount(NumberUtil.round(NumberUtil.mul(Optional.ofNullable(summation).map(Summation::getPrices).orElse(BigDecimal.ZERO), getPostsNum()), 2));
        return myOrderVO;
    }
}
