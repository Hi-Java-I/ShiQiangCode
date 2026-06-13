package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/16
 */
@Data
public class OrderPrescriptionVo {

    /**
     * 订单ID
     */
    private Long orderId;
    /**
     * 订单编号
     */
    private String orderSn;
    /**
     * 父订单编号
     */
    private String orderParentSn;
    /**
     * 订单状态，1：待支付，2：待发货；3.待收货；4:已完成；5：已取消；默认为1待付款
     */
    private Integer orderStatus;
    /**
     * 医院id 1-海南，2-桐庐
     */
    private Integer hospitalId;
    /**
     * 中药处方/西药处方/健康辅助方id
     */
    private Long businessId;

}
