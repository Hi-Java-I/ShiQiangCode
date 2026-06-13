package com.drstrong.health.common.mq;

import lombok.Data;

@Data
public class ConsultNotifyPayQueryMsg extends BaseMessage{

    /**
     * 支付成功
     */
    public static final int PAY_SUCCESS = 0;

    /**
     * 支付失败
     */
    public static final int PAY_FAIL = 1;


    /**
     * <pre>
     * 字段名：商户订单号
     * 变量名：orderSn
     * 是否必填：是
     * 类型：String(32)
     * 示例值：1212321211201407033568112322
     * 描述：商户系统的订单号，与请求一致。
     * </pre>
     */
    private String orderSn;


    @Override
    public String getSerialNumber() {
        return String.valueOf(this.orderSn);
    }

}
