package com.drstrong.health.order.model.response;

import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.model.old.order.ChineseOrderLiteVO;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * @ClassName: CombineMyOrderResponse
 * @Author:fant
 * @Description: 订单列表返回对象
 * @Date:Create in 21:20 2022/8/2
 * @version: v2.0
 */
@Data
public class CombineMyOrderResponse implements Serializable {
    private static final long serialVersionUID = 4549522573580613422L;

    private static final String ORDER_AUTO_CANCEL_TIPS = "1小时内未付款，订单将自动取消";

    @ApiModelProperty("我的订单号（虚拟父订单号）")
    private String orderSn;

    @ApiModelProperty("商城订单对象,为空表示商城订单信息无")
    private MyOrderVO myOrderVO;

    @ApiModelProperty("B2C订单对象,为空表示B2C订单信息无")
    private ChineseOrderLiteVO chineseOrderLiteVO;

    @ApiModelProperty("支付总金额")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("商品总金额")
    private BigDecimal productAmount;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单状态-中文")
    private String orderStatusStr;
    /**
     * 运费金额
     */
    @ApiModelProperty("运费金额")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("商品总数")
    private Integer productCount;

    @ApiModelProperty("订单类型（前端要求：若中西药都有返回西药，反之西药返回西药，中药返回中药）")
    private Integer recomType;

    @ApiModelProperty("提示")
    private String tips;

    @ApiModelProperty("支付明细")
    private List<PaymentHisPayDetailResponse> paymentHisPayDetail;

    public Integer getRecomType() {
        if (null != chineseOrderLiteVO) {
            return OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode();
        } else if (null != myOrderVO) {
            return OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode();
        } else {
            return OrderTypeEnum.COMBINE_PARENT_ORDER_TYPE.getCode();
        }
    }

    public Integer getProductCount() {
        return Optional.ofNullable(chineseOrderLiteVO).map(ChineseOrderLiteVO::getQuantity).orElse(0) + Optional.ofNullable(myOrderVO).map(MyOrderVO::getProductTotalNumber).orElse(0);
    }

    public String getOrderStatusStr() {
        return OrderStatusEnum.getNameByCode(orderStatus);
    }

    public String getTips() {
        return OrderStatusEnum.isWaitPayment(orderStatus) ? ORDER_AUTO_CANCEL_TIPS : StringUtils.EMPTY;
    }

    public BigDecimal getProductAmount() {
        return NumberUtil.round(NumberUtil.sub(payTotalAmount, deliveryAmount), 2);
    }


    public BigDecimal getPayTotalAmount() {
        return null != payTotalAmount ? payTotalAmount : BigDecimal.ZERO;
    }

    public BigDecimal getDeliveryAmount() {
        return null != deliveryAmount ? deliveryAmount : BigDecimal.ZERO;
    }

    public static List<CombineMyOrderResponse> convertMyOrderVO(List<MyOrderVO> myOrderVOList) {
        List<CombineMyOrderResponse> resultList = Lists.newArrayList();
        myOrderVOList.forEach(x -> {
            CombineMyOrderResponse combineMyOrderResponse = new CombineMyOrderResponse();
            combineMyOrderResponse.setOrderSn(x.getOrderSn());
            combineMyOrderResponse.setDeliveryAmount(x.getDeliveryAmount());
            combineMyOrderResponse.setPayTotalAmount(x.getTotalAmount());
            combineMyOrderResponse.setProductAmount(x.getProductTotalAmount());
            combineMyOrderResponse.setOrderStatus(x.getOrderStatus());
            combineMyOrderResponse.setMyOrderVO(x);
            resultList.add(combineMyOrderResponse);
        });
        return resultList;
    }

    public static List<CombineMyOrderResponse> convertWesternOrderLiteVO(List<ChineseOrderLiteVO> chineseOrderLiteVOList) {
        List<CombineMyOrderResponse> resultList = Lists.newArrayList();
        chineseOrderLiteVOList.forEach(x -> {
            CombineMyOrderResponse combineMyOrderResponse = new CombineMyOrderResponse();
            combineMyOrderResponse.setChineseOrderLiteVO(x);
            combineMyOrderResponse.setOrderSn(x.getOrderSn());
            combineMyOrderResponse.setDeliveryAmount(x.getFreight());
            combineMyOrderResponse.setPayTotalAmount(x.getRealPay());
            combineMyOrderResponse.setOrderStatus(x.getStatus());
            resultList.add(combineMyOrderResponse);
        });
        return resultList;
    }
}

