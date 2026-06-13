package com.drstrong.health.order.model.response;

import com.drstrong.health.order.constants.enums.DeliveryTypeEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayTypeEnum;
import com.drstrong.health.order.model.old.order.SpliteOrderInfoVO;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.model.vo.OrderAddressVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/16 20:12
 */
@Data
public class CombineMyOrderDetailResponse extends CombineMyOrderResponse {
    private static final long serialVersionUID = -6126057832468013563L;

    @ApiModelProperty("订单备注")
    private String remarks;

    @ApiModelProperty("配送方式")
    private String deliveryMethod;

    @ApiModelProperty("支付方式")
    private String paymentMethod;

    @ApiModelProperty("支付方式")
    private Integer payType;

    @ApiModelProperty("虚拟订单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @ApiModelProperty("订单收货地址")
    private OrderAddressVO orderAddressVO;

    @ApiModelProperty("西药详情")
    private SpliteOrderInfoVO spliteOrderInfoVO;

    @ApiModelProperty("医保支付提示")
    private String hisPayTip;

    public String getPaymentMethod() {
        return StringUtils.isEmpty(this.paymentMethod) ? PayTypeEnum.getNameByCode(payType) : this.paymentMethod;
    }

    public String getDeliveryMethod() {
        return DeliveryTypeEnum.LOGISTICS_DELIVERY.getName();
    }

    public String getRemarks() {
        return Optional.ofNullable(spliteOrderInfoVO).map(SpliteOrderInfoVO::getRemark).orElse(StringUtils.EMPTY) + Optional.ofNullable(getMyOrderVO()).map(MyOrderVO::getRemarks).orElse(StringUtils.EMPTY);
    }

    @Override
    public Integer getRecomType() {
        if (null != spliteOrderInfoVO) {
            return OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode();
        } else if (null != getMyOrderVO()) {
            return OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode();
        } else {
            return OrderTypeEnum.COMBINE_PARENT_ORDER_TYPE.getCode();
        }
    }

    public Date getCreatedAt() {
        if (null == createdAt) {
            if (null != getMyOrderVO()) {
                return getMyOrderVO().getCreatedAt();
            } else if (null != spliteOrderInfoVO) {
                return spliteOrderInfoVO.getOrderTime();
            }
        } else {
            return createdAt;
        }
        return null;
    }

    public static CombineMyOrderDetailResponse convertMyOrderVO(MyOrderVO myOrderVO) {
        CombineMyOrderDetailResponse combineMyOrderDetailResponse = new CombineMyOrderDetailResponse();
        combineMyOrderDetailResponse.setOrderSn(myOrderVO.getOrderSn());
        combineMyOrderDetailResponse.setDeliveryAmount(myOrderVO.getDeliveryAmount());
        combineMyOrderDetailResponse.setPayTotalAmount(myOrderVO.getTotalAmount());
        combineMyOrderDetailResponse.setOrderStatus(myOrderVO.getOrderStatus());
        combineMyOrderDetailResponse.setMyOrderVO(myOrderVO);
        return combineMyOrderDetailResponse;
    }

    public static CombineMyOrderDetailResponse convertSpliteOrderInfoVO(SpliteOrderInfoVO spliteOrderInfoVO) {
        CombineMyOrderDetailResponse combineMyOrderDetailResponse = new CombineMyOrderDetailResponse();
        combineMyOrderDetailResponse.setSpliteOrderInfoVO(spliteOrderInfoVO);
        combineMyOrderDetailResponse.setOrderSn(spliteOrderInfoVO.getOrderSn());
        combineMyOrderDetailResponse.setDeliveryAmount(spliteOrderInfoVO.getFreight());
        combineMyOrderDetailResponse.setPayTotalAmount(spliteOrderInfoVO.getRealPay());
        combineMyOrderDetailResponse.setOrderStatus(spliteOrderInfoVO.getStatus());
        return combineMyOrderDetailResponse;
    }
}
