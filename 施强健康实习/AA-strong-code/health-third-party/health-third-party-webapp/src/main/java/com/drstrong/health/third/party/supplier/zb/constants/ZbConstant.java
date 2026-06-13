package com.drstrong.health.third.party.supplier.zb.constants;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/25 10:33
 */
@Data
public class ZbConstant implements Serializable {
    /** 1：同步药品列表 */
    public static final int sync_medicine = 1;
    /** 2：同步药品库存 */
    public static final int sync_inventory = 2;
    /** 3：开订单处方 */
    public static final int send_order = 3;
    /** 4：同步订单状态 */
    public static final int sync_order_status = 4;
    /** 5：取消订单 */
    public static final int cancel_order = 5;

    public static final int get_order_detail = 6;

    /** 7: 推送三方订单 */
    public static final int send_third_order = 7;

    /** 7: 推送三方售后订单 */
    public static final int send_third_postSale_order = 8;

    /** 14：推送中宝售后明细 */
    public static final int cancel_order_detail = 14;
}
