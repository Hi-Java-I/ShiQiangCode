package com.drstrong.health.order.mq.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.mq.model.event.*;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAddCartMqMsg;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAndCartUpdateMqMsg;
import com.drstrong.health.order.mq.model.prescription.PrescriptionInvalidMqMsg;
import com.drstrong.health.order.remote.old.IPatientFeignClient;
import com.drstrong.health.order.remote.outer.plus.PayRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.third.supplier.IOrderSupplierOperate;
import com.drstrong.health.payment.model.response.inner.PayQueryResultBO;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import com.drstrong.health.postsale.model.result.BusinessException;
import com.drstrong.health.postsale.mq.model.*;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.drstrong.health.ware.mq.model.SupplierStatusChangeEvent;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 事件中心回调Controller
 *
 * @author zkp
 * @date 2022/9/6
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/order")
public class MqController {

    @Resource
    private IOrderInvalidPrescriptionService orderInvalidPrescriptionService;

    @Resource
    private IPatientFeignClient patientFeignClient;

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private IShopCartFacade shopCartFacade;

    @Resource
    private PayRemotePlusService payRemotePlusService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    @Resource
    private IDepositBusinessService depositBusinessService;

    @Resource
    private OrderInfoMongoService orderInfoMongoService;

    @Resource
    private SupplierRemotePlusService supplierRemotePlusService;

    /**
     * 处方作废
     */
    @PostMapping(value = "/invalidPrescription")
    public void invalidPrescription(@RequestBody PrescriptionInvalidMqMsg message) {
        log.info("【{}】---【事件中心回调】---【处方作废发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderInvalidPrescriptionService.invalidPrescription(message);
        log.info("【{}】---【事件中心回调处理成功】---处方作废处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 订单30min未支付发送公众号消息
     */
    @PostMapping(value = "/order30MinNoPay")
    public void order30MinNoPay(@RequestBody Order30MinNoPayEvent message) {
        log.info("【{}】---【事件中心回调】---【订单30min未支付公众号消息发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        String orderSn = message.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.info("Order30MinNoPayConsumer onMessage orderSn is blank");
            return;
        }
        OrderCombineDO orderCombine = orderCombineService.findByOrderSn(orderSn);
        //判断订单是否是待支付状态
        if (!Objects.equals(OrderStatusEnum.WAIT_PAYMENT.getCode(), orderCombine.getOrderStatus())) {
            return;
        }
        List<SimplePatientVO> data = ucUserFacade.ucId2Patient(orderCombine.getUserId()).getData();
        if (data == null) {
            log.error("根据用户中心id获取到的用户id为null");
            return;
        }
        Long patientId = 0L;
        if (data.size() > 1) {
            for (SimplePatientVO vo : data) {
                if (vo.getAgencyId() == 2) {
                    patientId = vo.getPatientId();
                    break;
                }
            }
        } else {
            SimplePatientVO patientVO = data.get(0);
            patientId = patientVO.getPatientId();
        }
        Map<String, Object> paramMap = new HashMap<>(16);
        paramMap.put("id", orderCombine.getId());
        paramMap.put("orderSn", orderSn);
        paramMap.put("patientId", patientId);
        try {
            patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.ORDER_NO_BUY, JSON.toJSONString(paramMap));
            log.info("发送订单未购提醒,参数:{}", JSON.toJSONString(paramMap));
        } catch (Exception e) {
            log.error("订单半小时未购提醒推送异常!", e);
        }
        log.info("【{}】---【事件中心回调处理成功】---订单30min未支付公众号消息处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 更新收货地址
     */
    @PostMapping(value = "/updateOrderAddress")
    public void updateOrderAddress(@RequestBody OrderAddressMongoEvent message) {
        log.info("【{}】---【事件中心回调】---【更新收货地址发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderInfoMongoDAO.updateOrderReceiverMongoDO(message.getOrderReceiverDO());
        log.info("【{}】---【事件中心回调处理成功】---更新收货地址处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 订单自动取消
     */
    @PostMapping(value = "/orderAutoCancel")
    public void orderAutoCancel(@RequestBody OrderAutoCancelEvent message) {
        log.info("【{}】---【事件中心回调】---【订单自动取消发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (null == message) {
            log.error("autoCheckEvent is null");
            return;
        }
        String combineOrderSn = message.getCombineOrderSn();
        if (StringUtils.isBlank(combineOrderSn)) {
            log.error("combineOrderSn is blank,combineOrderSn:{}", combineOrderSn);
            return;
        }
        //系统自动取消
        orderCombineService.combineAutoCancel(combineOrderSn, null);
        log.info("【{}】---【事件中心回调处理成功】---订单自动取消处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 订单自动审核
     */
    @PostMapping(value = "/orderAutoCheck")
    public void orderAutoCheck(@RequestBody OrderAutoCheckEvent message) {
        log.info("【{}】---【事件中心回调】---【订单自动审核发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (null == message) {
            log.error("autoCheckEvent:ConsultMqMsg is null");
            return;
        }
        //系统自动审核
        orderService.autoCheck(message.getOrderSn(), null);
        log.info("【{}】---【事件中心回调处理成功】---订单自动审核处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 更新发票信息
     *
     * @param message
     */
    @PostMapping(value = "/orderInvoice")
    public void orderInvoice(@RequestBody OrderInvoiceMongoEvent message) {
        log.info("【{}】---【事件中心回调】---【订单更新发票信息发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderInfoMongoDAO.updateOrderInvoiceMongoDO(message.getOrderInvoiceDO());
        log.info("【{}】---【事件中心回调处理成功】---订单更新发票信息处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 更新Mongo订单物流信息
     *
     * @param message
     */
    @PostMapping(value = "/orderLogistics")
    public void orderLogistics(@RequestBody LogisticsOrderMongoEvent message) {
        log.info("【{}】---【事件中心回调】---【订单更新物流信息发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderInfoMongoDAO.updateLogisticsOrderMongoDO(message.getLogisticsOrderDO());
        log.info("【{}】---【事件中心回调处理成功】---订单更新物流信息处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 订单操作事件
     *
     * @param message
     */
    @PostMapping(value = "/orderOperate")
    public void orderOperate(@RequestBody OrderOperateEvent message) {
        log.info("【{}】---【事件中心回调】---【订单操作事件发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (Objects.isNull(message) || CollectionUtils.isEmpty(message.getOrderOperateDTOList())) {
            return;
        }
        // 1.获取订单信息
        List<String> orderSnList = message.getOrderOperateDTOList().stream().map(OrderOperateEvent.OrderOperateDTO::getOrderSn).collect(Collectors.toList());
        Map<String, OrderDO> orderSnOrderDoMap = orderService.findByOrderSnList(orderSnList).stream().collect(Collectors.toMap(OrderDO::getOrderSn, dto -> dto, (v1, v2) -> v1));
        // 2.组装数据
        List<OrderOperateHistoryDO> operateHistoryDOList = Lists.newArrayListWithCapacity(message.getOrderOperateDTOList().size());
        for (OrderOperateEvent.OrderOperateDTO orderOperateDTO : message.getOrderOperateDTOList()) {
            OrderOperateHistoryDO historyDO = new OrderOperateHistoryDO();
            BeanUtils.copyProperties(orderOperateDTO, historyDO);

            Integer orderType = null;
            if (Objects.nonNull(orderOperateDTO.getOrderSn()) && orderOperateDTO.getOrderSn().startsWith("09")) {
                orderType = OrderTypeEnum.COMBINE_PARENT_ORDER_TYPE.getCode();
            } else {
                orderType = Optional.ofNullable(orderSnOrderDoMap.get(orderOperateDTO.getOrderSn())).map(OrderDO::getOrderType).orElse(-1);
            }

            historyDO.setOrderType(orderType);
            long operateUserId = Objects.isNull(orderOperateDTO.getOperateUserId()) ? 0L : orderOperateDTO.getOperateUserId();
            historyDO.setOperateType(orderOperateDTO.getOperateUserType());
            historyDO.setOperateUserId(operateUserId);
            historyDO.setCreatedBy(operateUserId);
            historyDO.setChangedBy(operateUserId);
            historyDO.setRemark(orderOperateDTO.getContent());
            LocalDateTime dateTime = LocalDateTime.now();
            historyDO.setCreatedAt(dateTime);
            historyDO.setChangedAt(dateTime);
            historyDO.setDelFlag(Boolean.FALSE);
            operateHistoryDOList.add(historyDO);
        }
        orderOperateHistoryService.saveBatch(operateHistoryDOList);
        log.info("【{}】---【事件中心回调处理成功】---订单操作事件处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 订单支付回调
     *
     * @param message
     */
    @PostMapping(value = "/orderPayCallBack")
    public void orderPayCallBack(@RequestBody PayNotifyBusinessMsg message) {
        log.info("【{}】---【事件中心回调】---【订单支付回调发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (null == message) {
            log.error("autoCheckEvent:PayNotifyBusinessMsg is null");
            return;
        }
        String combineOrderSn = message.getOrderSn();
        if (StringUtils.isBlank(combineOrderSn)) {
            log.error("combineOrderSn is blank,combineOrderSn:{}", combineOrderSn);
            return;
        }
        orderCombineService.combinePayCallBack(message);
        log.info("【{}】---【事件中心回调处理成功】---订单支付回调处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 处方添加购物车
     *
     * @param message
     */
    @PostMapping(value = "/addCart")
    public void addCart(@RequestBody PrescriptionAddCartMqMsg message) {
        log.info("【{}】---【事件中心回调】---【处方添加购物车发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        shopCartFacade.addChineseMedicationCart(BeanUtil.copyProperties(message, AddChineseMedicationCartRequest.class));
        log.info("【{}】---【事件中心回调处理成功】---处方添加购物车处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 更新处方、购物车信息
     *
     * @param message
     */
    @PostMapping(value = "/orderPrescriptionAndCartUpdate")
    public void orderPrescriptionAndCartUpdate(@RequestBody PrescriptionAndCartUpdateMqMsg message) {
        log.info("【{}】---【事件中心回调】---【更新处方、购物车信息发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (Objects.isNull(message.getPrescriptionInfo()) || Objects.isNull(message.getOperateType())) {
            log.info("OrderPrescriptionAndCartUpdateConsumer message is null msg={}", message);
            return;
        }
        PrescriptionAndCartUpdateMqMsg.PrescriptionInfo prescriptionInfo = message.getPrescriptionInfo();
        Map<Integer, Set<Long>> prescriptionInfoMap = new HashMap<>();
        prescriptionInfoMap.put(prescriptionInfo.getType(), prescriptionInfo.getPrescriptionIds());
        shopCartFacade.clearCartAndUpdatePrescription(prescriptionInfoMap, message.getOperateType());
        log.info("【{}】---【事件中心回调处理成功】---更新处方、购物车信息处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 查询支付状态
     *
     * @param message
     */
    @PostMapping(value = "/orderQueryPay")
    public void orderQueryPay(@RequestBody OrderAutoCheckEvent message) {
        log.info("【{}】---【事件中心回调】---【查询支付状态发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (null == message) {
            log.error("orderAutoCheckEvent is null");
            return;
        }
        String orderSn = message.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.error("orderSn is blank,orderSn:{}", orderSn);
            return;
        }
        //只有待支付采取重新查询
        OrderCombineDO orderCombineDO = orderCombineService.findByOrderSn(orderSn);
        if (OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderCombineDO.getOrderStatus())) {
            PayQueryResultBO payQueryResultBO = payRemotePlusService.payQuery(message.getOrderSn());
            PayNotifyBusinessMsg payNotifyBusinessMsg = new PayNotifyBusinessMsg();
            BeanUtils.copyProperties(payQueryResultBO, payNotifyBusinessMsg);
            orderCombineService.combinePayCallBack(payNotifyBusinessMsg);
        }
        log.info("【{}】---【事件中心回调处理成功】---查询支付状态处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 售后订单退款消息监听维护支付状态
     *
     * @param message
     */
    @PostMapping(value = "/orderRefundCallBack")
    public void orderRefundCallBack(@RequestBody RefundNotifyOrderMqEvent message) {
        log.info("【{}】---【事件中心回调】---【售后订单退款消息监听 维护支付状态发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (null == message) {
            log.error("orderRefundCallBack message is null");
            return;
        }
        String orderSn = message.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.error("orderSn is blank,orderSn:{}", orderSn);
            return;
        }
        orderService.refundCallBack(message);
        log.info("【{}】---【事件中心回调处理成功】---售后订单退款消息监听 维护支付状态处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 售后订单退货消息监听
     *
     * @param message
     */
    @PostMapping(value = "/orderRefundGoodsCallBack")
    public void orderRefundGoodsCallBack(@RequestBody AllReceivedNotifyOrderMqEvent message) {
        log.info("【{}】---【事件中心回调】---【售后订单退货消息监听 全部退货的状态维护发送mq数据】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        if (null == message) {
            log.error("autoCheckEvent:endPostsaleNotifyMqEvent is null");
            return;
        }
        String orderSn = message.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.error("orderSn is blank,orderSn:{}", orderSn);
            return;
        }
        orderService.refundGoodsCallBack(orderSn, message.getOperateType(), message.getUserId(), message.getReturnedStatus(), message.getAllReturnedFlag());
        log.info("【{}】---【事件中心回调处理成功】---售后订单退货消息监听 全部退货的状态维护处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 处方订单推送供应商
     * 兼容：中药 + 西药 +健康辅助方
     */
    @PostMapping(value = "/sendChineseOrderDepositConsumerCallBack")
    public void sendChineseOrderDepositConsumerCallBack(@RequestBody ThirdStoreOrderEvent message) {
        log.info("【{}】---【事件中心回调】---【处方订单推送供应商】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        List<String> orderSns = message.getOrderSns();
        //获取子订单信息,按照供应商分组
        Map<Long, List<OrderDO>> orderByOrderParentSnToMap = orderSupplierOperateFactory.getOrderByOrderSnToMap(orderSns);
        // 获取供应商编码
        Map<Long, String> supplierIdCodeMap = supplierRemotePlusService.getSupplierCodeToMap(orderByOrderParentSnToMap.keySet());
        orderByOrderParentSnToMap.forEach((supplierId, orderDOList) -> {
            try {
                // 获取供应商并判断供应商状态
                IOrderSupplierOperate orderSupplierOperate = orderSupplierOperateFactory.getOrderSupplierOperateAndCheckStatus(supplierIdCodeMap.get(supplierId));
                if (Objects.isNull(orderSupplierOperate)) {
                    log.warn("当前供应商为暂停派单状态,不推送订单,供应商id为:{}", supplierId);
                    return;
                }
                // 推送订单
                orderSupplierOperate.uploadOrder(orderDOList);
            } catch (Exception e) {
                log.error("处方订单推送供应商,调用供应商上传订单信息失败!!,订单编号为:{},供应商id为:{},异常信息为:{}", orderSns, supplierId, e);
            }
        });
        log.info("【{}】---【事件中心回调处理成功】---处方订单推送供应商处理成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 同步订单更新售后信息[售后服务MQ]
     *
     * @param message
     */
    @PostMapping(value = "/sycPostsaleInfoToOrder")
    public void sycPostsaleInfoToOrder(@RequestBody SycPostsaleInfoToOrderEvent message) {
        Assert.isFalse(message == null, () -> new BusinessException("sycPostsaleInfoToOrder message is null"));
        log.info("【{}】---【事件中心回调】---【同步订单更新售后信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        Assert.isFalse(StringUtils.isBlank(message.getOrderSn()), () -> new BusinessException("sycPostsaleInfoToOrder message orderSn is blank"));
        orderInfoMongoService.updatePostsaleOrderInfoToMongo(message.getOrderInfoMongoDO(), message.getOrderSn());
        log.info("【{}】---【事件中心回调处理成功】---同步订单更新售后信息成功！message={}", message.getMessageId(), JSON.toJSONString(message));
    }

    /**
     * 处理供应商状态变更事件
     *
     * @author liuqiuyi
     * @date 2024/3/6 15:08
     */
    @PostMapping(value = "/supplierStatusChange")
    public Result<Void> doSupplierStatusChange(@RequestBody SupplierStatusChangeEvent message) {
        log.info("【{}】---【事件中心回调】---【供应商状态变更】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        depositBusinessService.doSupplierStatusChange(message);
        log.info("【{}】---【事件中心回调处理成功】---供应商状态变更！message={}", message.getMessageId(), JSON.toJSONString(message));
        return Result.success();
    }

    /**
     * 更新售后明细政策信息
     *
     * @param message
     * @return
     */
    @PostMapping(value = "/dealPostSaleItemPolicy")
    public Result<Void> dealPostSaleItemPolicy(@RequestBody DealPostSaleItemPolicyMqEvent message) {
        log.info("【{}】---【事件中心回调】---【更新售后明细政策信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        orderService.dealPostSaleItemPolicy(message);
        log.info("【{}】---【事件中心回调处理成功】---更新售后明细政策信息！message={}", message.getMessageId(), JSON.toJSONString(message));
        return Result.success();
    }

}
