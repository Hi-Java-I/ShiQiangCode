package com.drstrong.health.order.model.order;

import com.drstrong.health.order.model.dto.SubOrdersAndItemsCombineDTO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.vo.OrderConfirmResultVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description SubmitOrderDTO
 * @since 2023/11/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmitOrderDTO implements Serializable {

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "店铺id")
    private Long storeId;

    @ApiModelProperty("商品总价(分)")
    private Integer productTotalAmount;

    @ApiModelProperty("邮费总价(分)")
    private Integer deliveryAmount;

    @ApiModelProperty("商品总价+邮费(分)")
    private Integer payTotalAmount;

    @ApiModelProperty("支付方式")
    private Integer payType;

    @ApiModelProperty("订单确认信息")
    private OrderConfirmResultVO orderConfirmResultVO;

    @ApiModelProperty("订单备注")
    private String remark;

    @ApiModelProperty("虚拟订单信息")
    private OrderCombineDO orderCombineDO;

    @ApiModelProperty("虚拟订单编号")
    private String combineOrderSn;

    @ApiModelProperty("父订单信息")
    private OrderDO parentOrder;

    @ApiModelProperty("子订单信息")
    private List<OrderDO> subOrderDOList;

    @ApiModelProperty("订单明细信息")
    private List<OrderItemDO> orderItemDOList;

    @ApiModelProperty("订单明细处方信息")
    private List<OrderItemPrescriptionDO> orderItemPrescriptionList;

    @ApiModelProperty("收货人信息")
    private OrderReceiverDO orderReceiverDO;

    @ApiModelProperty("订单处方信息")
    private List<OrderPrescriptionDO> orderPrescriptionDOList;

    @ApiModelProperty("子订单信息")
    private SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO;

    @ApiModelProperty("订单商品政策信息")
    private List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList;
}
