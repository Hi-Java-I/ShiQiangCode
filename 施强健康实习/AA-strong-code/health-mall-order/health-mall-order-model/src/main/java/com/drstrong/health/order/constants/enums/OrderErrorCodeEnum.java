package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码管理
 *
 * 错误码和错误信息定义类
 * 1. 错误码定义规则为5位数字
 * 2. 前两位表示业务场景，最后三位表示错误码。
 *    如：10001，10表示通用，001表示系统未知异常
 * 3. 维护错误码后需要维护错误描述，将他们定义为枚举形式
 * 错误码列表：
 * 10：通用
 *  001：参数格式校验失败
 * 11：商品
 * 12：订单
 * 13：购物车
 * 14：物流
 * 15：优惠券
 * 16：用户
 * 20：库存
 */
@Getter
@AllArgsConstructor
public enum OrderErrorCodeEnum {

    ORDER_INVOICE_AMOUNT_EXCEPTION("12001", "订单关联了售后单导致可开具发票金额异常，请联系平台客服手工开票");

    private final String code;

    private final String message;

}