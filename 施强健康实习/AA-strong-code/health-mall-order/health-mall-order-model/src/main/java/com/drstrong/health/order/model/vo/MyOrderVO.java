package com.drstrong.health.order.model.vo;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.drstrong.health.order.constants.enums.PayStatusEnum;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: MyOrderVO
 * @Author:fant
 * @Description: 我的各个状态订单列表页的子对象
 * @Date:Create in 20:01 2021/12/2
 * @version: v1.0
 */
@Data
@ApiModel("我的订单页面订单列表子对象")
public class MyOrderVO implements Serializable {
    private static final long serialVersionUID = -4240878819408370634L;

    @ApiModelProperty("我的订单号")
    private String orderSn;

    @ApiModelProperty("商城父订单编号")
    private String parentOrderSn;

    @ApiModelProperty("我的订单状态")
    private Integer orderStatus;

    @ApiModelProperty("支付状态：0未支付；1已支付；2部分退款；3全部退款（可以通过此字段判断是否有售后单）；4商品已全部退款，运费未退完")
    private Integer payStatus;

    @ApiModelProperty("支付状态：0未支付；1已支付；2部分退款；3全部退款（可以通过此字段判断是否有售后单）；4商品已全部退款，运费未退完")
    private String payStatusStr;

    @ApiModelProperty("开票状态(0:不可开票,1:待开票,2:开票中,3:开票成功,4开票失败)")
    private Integer invoiceStatus;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty(value = "是否隐藏开发票，1-隐藏，0-不隐藏")
    private Integer hideInvoice = 1;

    @ApiModelProperty("我的订单中的商品列表")
    private List<OrderStoreProductsVO.ProductVO> productList;

    @ApiModelProperty("我的订单中的商品列表")
    private List<OrderStoreProductsVO.ProductExtraVO> productExtraVOList;

    @ApiModelProperty("商品分组商品列表")
    private List<OrderStoreProductsVO> productGroupList;

    @ApiModelProperty("商品数量")
    private Integer productTotalNumber;

    @ApiModelProperty("商品金额")
    private BigDecimal productTotalAmount;

    @ApiModelProperty("订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty("配送费")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("是否有售后单")
    private Boolean hasPostsale;

    @ApiModelProperty("订单备注")
    private String remarks;

    @ApiModelProperty(value = "订单点评")
    private String reviewContent;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("支付类型")
    private Integer payType;

    public List<OrderStoreProductsVO.ProductExtraVO> getProductExtraVOList() {
        if (CollUtil.isNotEmpty(productList)) {
            Map<Integer, List<OrderStoreProductsVO.ProductVO>> map = productList.stream().filter(x -> null != x.getBuyWay()).collect(Collectors.groupingBy(OrderStoreProductsVO.ProductVO::getBuyWay));

            List<OrderStoreProductsVO.ProductExtraVO> result = Lists.newArrayList();
            if (MapUtil.isNotEmpty(map)) {
                map.keySet().forEach(key -> {
                    OrderStoreProductsVO.ProductExtraVO productExtraVO = new OrderStoreProductsVO.ProductExtraVO();
                    productExtraVO.setProductType(Objects.requireNonNull(BuyWayEnum.getByCode(key)).getProductType());
                    productExtraVO.setProductList(map.get(key));
                    result.add(productExtraVO);
                });
            }
            return result;
        }
        return Lists.newArrayList();
    }
    public String getPayStatusStr() {
        return Optional.ofNullable(PayStatusEnum.getDescriptionByValue(payStatus)).orElse(StringUtils.EMPTY);
    }

    public BigDecimal getProductTotalAmount() {
        return null != productTotalAmount ? productTotalAmount : BigDecimal.ZERO;
    }

    public BigDecimal getDeliveryAmount() {
        return null != deliveryAmount ? deliveryAmount : BigDecimal.ZERO;
    }
}
