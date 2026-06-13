package com.drstrong.health.third.party.his.constant;

/**
 * @author liuqiuyi
 * @date 2023/2/9 14:27
 */
public class HisApiUriConstant {
	/**
	 * 4.1.1 疾病与诊断目录
	 */
	public static final String DIAGNOSIS_SYNC = "/api/diagnosis/sync";

	/**
	 * 4.1.2 药品目录
	 */
	public static final String DRUG_SYNC = "/api/drug/sync";

	/**
	 * 4.1.6 科室信息
	 */
	public static final String DEPARTMENT_SYNC = "/api/department/sync";

	/**
	 * 4.1.7 频次信息
	 */
	public static final String FREQUENCY_SYNC = "/api/frequency/sync";

	/**
	 * 4.1.8 支付下单
	 */
	public static final String API_ORDER = "/api/order";

	/**
	 * 4.1.12 退款申请
	 */
	public static final String API_REFUND = "/api/refund";

	/**
	 * 4.1.13 查询退款结果
	 */
	public static final String API_QUERY_REFUND_RESULT = "/api/queryRefundResult";

	/**
	 * 4.1.15 订单支付结果查询
	 */
	public static final String API_QUERY_PAY_RESULT = "/api/queryPayResult";

	/**
	 * 4.1.17 费用结算对总账
	 */
	public static final String API_CHECK_TRADE = "/api/checkTrade";

	/**
	 * 4.1.18 费用结算对明细账
	 */
	public static final String API_CHECK_TRADE_DET = "/api/checkTradeDet";

	/**
	 * 4.1.20 药品耗材收费项目对照查询
	 */
	public static final String API_QUERY_ITEM_MATCH = "/api/queryItemMatch";
}
