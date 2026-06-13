package com.naiterui.ehp.bs.cms.modules.dataCenter.po;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/3/25
 * @Description:
 */
@Data
public class CurrentPeriodOrderPO {
    private Long doctorId;
    //订单号
    private Long orderId;
    //父订单号
    private String parentOrderSn;
    //取消原因(0:未取消,1:未支付取消,2:支付后取消3:确认后取消,4:测试订单)
    private Integer cancelReason;
    private Long recomId;
    //是否退货（0/null：未退货 1：退货中 2：退货成功）
    private Integer returned;
    //订单销售额
    private String sales;
}