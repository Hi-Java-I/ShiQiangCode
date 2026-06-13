package com.naiterui.ehp.bs.patient.utils;

import java.util.Map;

import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.payment.RefundRequestBO;
import com.naiterui.ehp.bp.bo.payment.UnifiedOrderRequestBO;
import com.naiterui.ehp.bp.bo.payment.UnifiedOrderResultBO;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;

/**
 * 支付功能相关HTTP接口：包括统一下单，查询订单，关闭订单，退款
 *
 * @author 王泽浩
 * @since 1.0.0
 */
public class OrderUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderUtils.class);

    /**
     * 支付域名
     */
    private static final String PAYMENT_URL = ConfigKeyUtil.getString("payment.url");

    private OrderUtils() {
    }

    /**
     * 获取订单号
     *
     * @param orderType 订单类型
     *
     * @return 该类型对应的订单号
     */
    public static String getOrderSn(Integer orderType) throws Exception {
        //String data = HttpRequestUtils.doGet(PAYMENT_URL + "/order/sn/" + orderType);
        String data = RpcHttpUtils.syncCallGet(PAYMENT_URL + "/order/sn/" + orderType).getData();
        JsonNode jsonNode = JacksonMapper.toNode(data);
        return jsonNode.get("data").get(0).get("orderSn").asText();
    }

    /**
     * <pre>
     * 统一下单接口
     * 在发起支付前，需要调用统一下单接口，获取"预支付交易会话标识"
     * 如果此接口调用成功，那么将会将预支付信息存入MySQL，并且记录预支付生成的渠道,期间如果有人在调用，那么直接返回预支付信息，
     * 如果预支付信息过期，那么重新调用统一下单接口，并且将之前的预支付信息设置失效,
     * 如果三方接口不能使用的话，那么系统会根据内置的支付策略来切换支付渠道，这里必须保证order_pre_payment_info
     * 表中只能有一个可以使用的预支付信息，不能存在多个渠道可以使用的预支付信息，因为如果支付渠道是多个的话，无法确定此订单使用哪个渠道支付，后面的查询订单和退款功能将会出现使用问题
     * </pre>
     *
     * @param request 请求对象，注意一些参数如notifyUrl等不用设置，方法内会自动从配置对象中获取到（前提是对应配置中已经设置）
     *
     * @return 返回预支付信息
     *
     * @throws Exception 支付异常
     * @Date 2017年09月09日
     * @since 1.0.0
     */
    public static UnifiedOrderResultBO pay(UnifiedOrderRequestBO request) throws Exception {
        HttpClientUtil.HttpVO httpVO = RpcHttpUtils.syncCallPost(PAYMENT_URL + "/order/pay", BeanUtils.describe(request));
        JsonNode jsonNode = JacksonMapper.toNode(httpVO.getData());
        return JacksonMapper.toObj(jsonNode.get("data").get(0), UnifiedOrderResultBO.class);
    }

    /**
     * <pre>
     * 查询订单
     * 该接口提供所有微信支付订单的查询，商户可以通过查询订单接口主动查询订单状态，完成下一步的业务逻辑。
     * 需要调用查询接口的情况：
     * ◆ 当商户后台、网络、服务器等出现异常，商户系统最终未接收到支付通知；
     * ◆ 调用支付接口后，返回系统错误或未知交易状态情况；
     * ◆ 调用被扫支付API，返回USERPAYING的状态；
     * ◆ 调用关单或撤销接口API之前，需确认支付状态；
     * </pre>
     *
     * @param orderSn 商户系统内部的订单号 不能为空
     *
     * @return 支付状态
     *
     * @throws Exception 支付异常
     * @Date 2017年09月09日
     * @since 1.0.0
     */
    public static Integer query(String orderSn) throws Exception {
        Map<String, String> request = Maps.newHashMap();
        request.put("orderSn", orderSn);
        HttpClientUtil.HttpVO httpVO = RpcHttpUtils.syncCallPost(PAYMENT_URL + "/order/query", request);
        JsonNode jsonNode = JacksonMapper.toNode(httpVO.getData());
        return jsonNode.get("data").get(0).get("orderSn").asInt();
    }

    /**
     * 退款接口
     *
     * @param request 退款信息
     *
     * @throws Exception 异常信息
     */
    public static void refund(RefundRequestBO request) throws Exception {
        RpcHttpUtils.syncCallPost(PAYMENT_URL + "/order/refund", BeanUtils.describe(request));
    }

}
