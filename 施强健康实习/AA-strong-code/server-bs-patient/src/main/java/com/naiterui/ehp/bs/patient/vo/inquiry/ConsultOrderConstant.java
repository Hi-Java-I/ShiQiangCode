package com.naiterui.ehp.bs.patient.vo.inquiry;

/**
 * @author: zkp
 * @Date: 2021/7/2
 */
public class ConsultOrderConstant {

    /**
     * 问诊状态 0：待支付 1：进行中 2:已结束 3：已取消 4：已删除
     */
    public static final Integer TO_PAY_STATUS = 0;
    public static final Integer DOING_STATUS = 1;
    public static final Integer OVER_STATUS = 2;
    public static final Integer CANCEL_STATUS = 3;
    public static final Integer DEL_STATUS = 4;


    /*
    * 取消的付费问诊订单  支付状态设为8、免费问诊问诊状态设为7
     */
    public static final Integer FERR_PAY_STATUS = 7;
    public static final Integer CANCLE_PAY_STATUS = 8;


    /**
     * 自动关单分钟
     */
    public final static Integer AUTO_CLOSE_ORDER_MINUTE = 30;
}
