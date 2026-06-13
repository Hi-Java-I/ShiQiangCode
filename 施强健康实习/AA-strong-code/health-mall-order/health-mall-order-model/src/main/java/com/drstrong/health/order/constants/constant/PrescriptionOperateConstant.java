package com.drstrong.health.order.constants.constant;


/**
 * 处方操作状态常量
 *
 * @author zkp
 * @date 2022/08/11 10:06
 */
public class PrescriptionOperateConstant {

    /**
     * 提交订单：清空购物车，修改处方状态为待付款
     */
    public static final int TO_PAY = 2;

    /**
     * 支付回调（已付款）：不处理购物车，修改处方状态为已购买
     */
    public static final int BUY = 1;

    /**
     * 自动、用户手动取消：加回购物车，修改处方状态为未购买
     */
    public static final int CANCEL = 0;


    /**
     * 处方状态
     */

    /**
     * 未购
     */
    public static final int NO_BUY =0;

    /**
     * 全部购买
     */
    public static final int ALL_BUY =1;

    /**
     * 待付款
     */
    public static final int WAIT_PAY =2;

    /**
     *部分购买（暂未使用）
     */
    public static final int PART_BUY =3;

    /**
     * 已取消
     */
    public static final int CANCELED =4;

    /**
     * 已删除（仅辅助方使用）
     */
    public static final int DELETE =5;


}
