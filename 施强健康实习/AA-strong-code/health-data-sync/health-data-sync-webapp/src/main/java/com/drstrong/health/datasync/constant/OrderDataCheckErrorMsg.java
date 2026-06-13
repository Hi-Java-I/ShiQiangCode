package com.drstrong.health.datasync.constant;

/**
 * 订单数据校验结果常量
 *
 * @author liuqiuyi
 * @date 2022/11/17 10:21
 */
public class OrderDataCheckErrorMsg {
	public static final String ZERO = "0";

	public static final String OMS_ORDER_NULL = "该订单在oms_order中不存在";

	public static final String E_ORDER_NULL = "该订单在e_order中不存在";

	public static final String DATA_TOTAL_NOT_EQUAL = "数据总条数不相等,请检查数据";

	public static final String BS_ORDER_DEPT_IS_NULL = "bs_order_dept中对应的数据不存在";

	public static final String E_ORDER_INVOICE_IS_NULL = "e_order_invoice中对应的数据不存在";

	public static final String ORDER_IS_NOT_WESTERN = "该笔订单不是西药订单,不处理";

	public static final String E_ORDER_LOG_IS_NULL = "e_order_log中对应的数据不存在";

	public static final String OLD_SKU_IS_NULL = "未查询到p_sku的信息";

	public static final String OLD_PRODUCT_IS_NULL = "未查询到p_product的信息";

	public static final String MEDICATION_IS_NULL = "未查询到dr_medication_recom的信息";

	public static final String E_ORDER_ITEM_IS_NULL = "e_order_item表中对应的数据不存在";

	public static final String PARENT_ORDER_IS_NULL = "oms_order表中不存在对应父订单信息";

	public static final String OMS_ORDER_PRESCRIPTION = "oms_order_prescription";
}
