package com.drstrong.health.eventcenter.feign.order;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.mq.model.event.*;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAddCartMqMsg;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAndCartUpdateMqMsg;
import com.drstrong.health.order.mq.model.prescription.PrescriptionInvalidMqMsg;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import com.drstrong.health.postsale.mq.model.*;
import com.drstrong.health.ware.mq.model.SupplierStatusChangeEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * @author zkp
 */
@FeignClient(name = ServiceNameConstants.ORDER, url = "${feign.url.order}")
public interface OrderFeignClient {

    /**
     * 处方作废
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/invalidPrescription")
    void invalidPrescription(@RequestBody PrescriptionInvalidMqMsg message);

    /**
     * 订单30min未支付发送公众号消息
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/order30MinNoPay")
    void order30MinNoPay(@RequestBody Order30MinNoPayEvent message);

    /**
     * 更新收货地址
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/updateOrderAddress")
    void updateOrderAddress(@RequestBody OrderAddressMongoEvent message);


    /**
     * 订单自动取消
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderAutoCancel")
    void orderAutoCancel(@RequestBody OrderAutoCancelEvent message);

    /**
     * 订单自动审核
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderAutoCheck")
    void orderAutoCheck(@RequestBody OrderAutoCheckEvent message);


    /**
     * 更新发票信息
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderInvoice")
    void orderInvoice(@RequestBody OrderInvoiceMongoEvent message);


    /**
     * 更新物流信息
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderLogistics")
    void orderLogistics(@RequestBody LogisticsOrderMongoEvent message);


    /**
     * 订单操作事件
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderOperate")
    void orderOperate(@RequestBody OrderOperateEvent message);

    /**
     * 订单支付回调
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderPayCallBack")
    void orderPayCallBack(@RequestBody PayNotifyBusinessMsg message);


    /**
     * 添加购物车
     * <p> 供应链四期之前，仅添加中药到mallOrder购物车，四期之后，中西药和健康辅助方都添加到mallOrder </>
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/addCart")
    void addCart(@RequestBody PrescriptionAddCartMqMsg message);


    /**
     * 更新处方、购物车信息
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderPrescriptionAndCartUpdate")
    void orderPrescriptionAndCartUpdate(@RequestBody PrescriptionAndCartUpdateMqMsg message);

    /**
     * 查询支付状态
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderQueryPay")
    void orderQueryPay(@RequestBody OrderAutoCheckEvent message);


    /**
     * 售后订单退款消息监听 维护支付状态
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderRefundCallBack")
    void orderRefundCallBack(@RequestBody RefundNotifyOrderMqEvent message);

    /**
     * 售后订单退货消息监听 全部退货的状态维护
     *
     * @param message
     */
    @PostMapping(value = "/inner/mq/order/orderRefundGoodsCallBack")
    void orderRefundGoodsCallBack(@RequestBody AllReceivedNotifyOrderMqEvent message);

    /**
     * 中宝中药处方上传
     *
     * @param message 处方上传参数
     * @author liuqiuyi
     * @date 2022/9/22 11:23
     */
    @PostMapping(value = "/inner/mq/order/sendChineseOrderDepositConsumerCallBack")
    void sendChineseOrderDepositConsumerCallBack(@RequestBody ThirdStoreOrderEvent message);

    /**
     * 同步订单更新售后信息
     *
     * @param message mongo售后信息 + orderSn
     */
    @PostMapping(value = "/inner/mq/order/sycPostsaleInfoToOrder")
    void sycPostsaleInfoToOrder(@RequestBody SycPostsaleInfoToOrderEvent message);

    /**
     * 处理供应商状态变更事件
     *
     * @author liuqiuyi
     * @date 2024/3/6 15:08
     */
    @PostMapping(value = "/inner/mq/order/supplierStatusChange")
    Result<Void> doSupplierStatusChange(@RequestBody SupplierStatusChangeEvent message);

    @PostMapping(value = "/inner/mq/order/dealPostSaleItemPolicy")
    Result<Void> dealPostSaleItemPolicy(@RequestBody DealPostSaleItemPolicyMqEvent message);
}
