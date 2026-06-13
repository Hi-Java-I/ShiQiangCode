package com.drstrong.health.third.party.model.route.constant;

/**
 * @description 回调路由常量类
 * @author qiaojie
 **/
public class RouteConstant {

    public static final String ROUTE_MAPPING_KEY = "${callbackType}:${businessId}";

    public static final String CALLBACK_TYPE_NUONUO_INVOICE= "NuoNuoInvoice";

    public static final String CALLBACK_TYPE_MIDDLE_PLATFORM_PAY= "MiddlePlatformPay";

    public static final String CALLBACK_TYPE_ALI_PAY= "AliPay";

    public static final String CALLBACK_TYPE_MIDDLE_PLATFORM_REFUND= "MiddlePlatformRefund";

    public static final String ASIGN_CONTRACT_RECEIVE= "AsignContractReceive";

    /**
     * meike回调
     */
    public static final String MAYCUR_INVOICE_RECEIVE= "MaycurInvoiceReceive";

    public static final String CALLBACK_TYPE_TCCC_CDR= "TcccCdr";

    /**
     * HIS 下单 查询患者账户信息
     */
    public static final String CALLBACK_TYPE_HIS_PAY_QUERY_ACCOUNT = "AliHisPayQueryAccount";
    /**
     * HIS 下单 查询患者待缴费费用列表
     */
    public static final String CALLBACK_TYPE_HIS_PAY_QUERY_UNSETTLELIST = "AliHisPayQueryUnsettleList";
    /**
     * HIS 下单 查询订单sn
     */
    public static final String CALLBACK_TYPE_HIS_PAY_QUERY_TRADE_INFO = "AliHisPayQueryTradeInfo";
    /**
     * HIS 下单 查询订单的扩展信息
     */
    public static final String CALLBACK_TYPE_HIS_PAY_QUERY_ORDER_EXTEND = "AliHisPayQueryOrderExtend";
    /**
     * HIS 查询交易号
     */
    public static final String CALLBACK_TYPE_HIS_PAY_QUERY_BY_TRADESN = "AliHisPayQueryByTradeSn";
    /**
     * HIS 机构结算确认
     */
    public static final String CALLBACK_TYPE_HIS_PAY_RECHARGESETTLE = "AliHisPayRechargeSettle";
    /**
     * HIS 结算结果查询
     */
    public static final String CALLBACK_TYPE_HIS_PAY_QUERY_PAY_RESULT = "AliHisPayQueryPayResult";
    /**
     * HIS 退款
     */
    public static final String CALLBACK_TYPE_HIS_REFUND = "AliHisRefundConfirm";

    /**
     * GSP 取消订单
     */
    public static final String CALLBACK_TYPE_CANCEL_ORDER_DETAIL = "ZbReturnConfirmation";

    public static final String CALLBACK_TYPE_CANCEL_ORDER = "GspCancelOrderConfirm";

    public static final String CALLBACK_TYPE_HUAWEI_SMS_RESULT = "HuaweiSmsResult";

}
