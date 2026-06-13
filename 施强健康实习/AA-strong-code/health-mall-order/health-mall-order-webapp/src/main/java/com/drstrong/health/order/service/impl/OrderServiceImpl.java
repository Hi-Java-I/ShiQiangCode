package com.drstrong.health.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Page;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.PrescriptionRelationBusinessTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.SettlementDataRequest;
import com.drstrong.health.common.request.prescription.MallPrescriptionReq;
import com.drstrong.health.common.response.SettlementDataResponse;
import com.drstrong.health.common.response.prescription.MallPrescriptionResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.cure.SyncCureOrderRequest;
import com.drstrong.health.common.vo.prescription.MallPrescriptionInfoVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.finance.model.request.calculate.VerifyDataRequest;
import com.drstrong.health.finance.model.response.calculate.VerifyDataResponse;
import com.drstrong.health.order.config.AgreementPredictDeliveryConfig;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.constant.PrescriptionOperateConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mongodb.OrderInfoMongoDAO;
import com.drstrong.health.order.dao.mybatis.OrderCombineMapper;
import com.drstrong.health.order.dao.mybatis.OrderItemPrescriptionMapper;
import com.drstrong.health.order.dao.mybatis.OrderMapper;
import com.drstrong.health.order.dao.mybatis.OrderShopCartMapper;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.facade.ICmsOperationFacade;
import com.drstrong.health.order.facade.IMyOrderFacade;
import com.drstrong.health.order.facade.IOrderLogisticsFacade;
import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.feign.IAdAssistantFeignClient;
import com.drstrong.health.order.handler.OrderStateMachineHandler;
import com.drstrong.health.order.model.dto.*;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.AgreementOrderReq;
import com.drstrong.health.order.model.request.CompensationPolicyRequest;
import com.drstrong.health.order.model.request.DetectAndVerifyDataRequest;
import com.drstrong.health.order.model.request.OrderInfoByRecomIdReq;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.mq.*;
import com.drstrong.health.order.mq.model.event.SyncOrderInfoToMongoEvent;
import com.drstrong.health.order.mq.model.event.ThirdStoreOrderEvent;
import com.drstrong.health.order.properties.EventUserProperties;
import com.drstrong.health.order.remote.old.IPatientFeignClient;
import com.drstrong.health.order.remote.outer.PrescriptionRemoteService;
import com.drstrong.health.order.remote.outer.plus.*;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.eventTrace.ICalculateService;
import com.drstrong.health.order.service.eventTrace.factory.OrderBuyEvent;
import com.drstrong.health.order.service.eventTrace.factory.OrderBuyEventRecordFactory;
import com.drstrong.health.order.utils.*;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.model.request.InitiatePostsaleRequest;
import com.drstrong.health.postsale.model.request.eventTrace.PostsaleEventTraceRequest;
import com.drstrong.health.postsale.model.response.PostsaleDetailResponse;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.mq.model.DealPostSaleItemPolicyMqEvent;
import com.drstrong.health.postsale.mq.model.RefundNotifyOrderMqEvent;
import com.drstrong.health.postsale.remote.api.Postsale2OrderRemoteApi;
import com.drstrong.health.postsale.remote.api.PostsaleManageFacade;
import com.drstrong.health.product.model.dto.product.ProductDiscountInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.ware.enums.StockUpdateTypeEnum;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.deposit.OrderStatusVo;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.mq.model.OrderUpdateSkuStockMqEvent;
import com.drstrong.health.ware.mq.model.SkuStockQuantityBO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.drstrong.health.order.utils.RedisKeyUtils.HEALTH_MALL_ORDER;

/**
 * 订单主表 服务实现类
 */
@Service
@Slf4j
public class OrderServiceImpl extends CustomServiceImpl<OrderMapper, OrderDO> implements IOrderService {

    @Resource
    private OrderAutoCheckDelayHandler orderAutoCheckDelayHandler;

    @Resource
    private PayRemotePlusService payRemotePlusService;

    @Resource
    private OrderPushThirdHandler orderPushThirdHandler;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private OrderStateMachineHandler orderStateMachineHandler;

    @Resource
    private OrderInfoMongoService orderInfoMongoService;

    @Resource
    private OrderOperateHandler orderOperateHandler;

    @Resource
    private IShopCartFacade shopCartFacade;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private AgreementPredictDeliveryConfig agreementPredictDeliveryConfig;

    @Resource
    private StoreSkuRemotePlusService storeSkuRemotePlusService;

    @Resource
    private ICmsOperationFacade cmsOperationFacade;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private Postsale2OrderRemoteApi postsale2OrderRemoteApi;

    @Resource
    private IDepositOrderInfoService depositOrderInfoService;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private PushMessageUtil pushMessageUtil;

    @Resource
    private OrderPayNotifyHandler orderPayNotifyHandler;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private ProductStoreRemotePlusService productStoreRemotePlusService;

    @Resource
    private SupplierRemotePlusService supplierRemotePlusService;

    @Resource
    private ProductChinesePlusService productChinesePlusService;

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private OrderStackHandler orderStackHandler;

    @Autowired
    private IOrderLogisticsFacade orderLogisticsFacade;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private OrderLogisticsHandler orderLogisticsHandler;

    @Resource
    private BaseMqMessageHandler baseMqMessageHandler;

    @Resource
    private OrderCombineMapper orderCombineMapper;

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private IPatientFeignClient patientFeignClient;

    @Resource
    private IMyOrderFacade myOrderFacade;

    @Resource
    private GenerateCureOrderHandler generateCureOrderHandler;

    @Resource
    private QiWeiMessageUtil qiWeiMessageUtil;

    @Resource
    private IDepositOrderInfoService iDepositOrderInfoService;

    @Resource
    private PostSale2OrderPlusService postSale2OrderPlusService;

    @Resource
    private OrderItemPrescriptionMapper orderItemPrescriptionMapper;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private PostSaleManagePlusService postSaleManagePlusService;

    @Resource
    private PrescriptionRemoteService prescriptionRemoteService;

    @Resource
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;

    @Resource
    private OrderInfoMongoDAO orderInfoMongoDAO;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private EventUserProperties eventUserProperties;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus;

    @Resource
    private ICalculateService calculateService;

    @Resource
    private PostsaleManageFacade postsaleManageFacade;

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    @Resource
    private OrderConfig orderConfig;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private OrderShopCartMapper orderShopCartMapper;

    @Value("${log.batch.size:100}")
    private Integer logBatchSize;

    private static final String ORDER_AUDIT_CONTROL_KEY = HEALTH_MALL_ORDER + OrderConstant.COLON + "control";

    private final List<String> EXPRESS_COMPANY_LIST = Arrays.asList("shunfeng", "jd", "ems");

    /**
     * 系统自动发起售后
     * <p> 目前场景：支付回调时发现订单已经取消（订单超时自动取消了），需要自动生成售后单，售后单状态为 已收货待退款
     *
     * @author liuqiuyi
     * @date 2024/4/16 10:52
     */
    private void executeSystemInitiatePostSale(OrderDO parentOrderDO) {
        // 1.查询订单收货人
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(parentOrderDO.getOrderSn());
        // 2.查询订单item详情
        List<OrderDO> orderDOList = findSubOrdersByParentOrderSn(parentOrderDO.getOrderSn());
        for (OrderDO orderDO : orderDOList) {
            List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSn(orderDO.getOrderSn());
            // 3.查询订单item详情和处方关联信息
            Map<String, String> keyOrderItemPreSnMap = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderDO.getOrderSn())
                    .stream().collect(Collectors.toMap(dto -> dto.getBusinessId() + "_" + dto.getSkuCode(), OrderItemPrescriptionDO::getBusinessSn, (v1, v2) -> v1));
            // 4.调用售后
            InitiatePostsaleRequest initiatePostsaleRequest = new InitiatePostsaleRequest();
            initiatePostsaleRequest.setFreightShould(BigDecimalUtil.fen2Yuan(orderDO.getDeliveryAmount()));
            initiatePostsaleRequest.setOrderSn(orderDO.getOrderSn());
            initiatePostsaleRequest.setPhone(orderReceiverDO.getPhone());
            initiatePostsaleRequest.setPostsaleType(0);
            initiatePostsaleRequest.setReceiver(orderReceiverDO.getReceiverName());
            initiatePostsaleRequest.setStartReason(0L);
            initiatePostsaleRequest.setRemark("医生操作处方作废前或订单超时自动关单时，患者已完成支付，需要进行退款。");
            // 协定方订单需要这个字段
            initiatePostsaleRequest.setAgreementTotalShould(BigDecimalUtil.fen2Yuan(orderDO.getPayTotalAmount()));
            List<InitiatePostsaleRequest.PostsaleProductInfo> postsaleProductInfoList = orderItemDOList.stream().map(orderItemDO -> InitiatePostsaleRequest.PostsaleProductInfo.builder()
                    .prescriptionSn(keyOrderItemPreSnMap.get(orderItemDO.getBusinessId() + "_" + orderItemDO.getSkuCode()))
                    .skuCode(orderItemDO.getSkuCode())
                    .returnQuantity(BigDecimal.ZERO)
                    .returnShould(BigDecimalUtil.fen2Yuan(orderItemDO.getPayAmount()))
                    .build()).collect(Collectors.toList());
            initiatePostsaleRequest.setPostsaleItemList(postsaleProductInfoList);
            String postSaleSn = postSaleManagePlusService.systemInitiatePostSale(initiatePostsaleRequest);
            log.info("支付回调时当前订单已取消，系统自动生成售后单完成，订单编号为：{}，售后单编号为：{}", orderDO.getOrderSn(), postSaleSn);
        }
    }

    /**
     * 加redis分布式锁，防止高并发成功/失败的消息多次修改
     *
     * @param payMessage 订单支付结果
     */
    @Override
    public void payCallBack(PayNotifyBusinessMsg payMessage) {
        log.info("OrderServiceImpl.payCallBack() payMessage:{}", JSONUtil.toJsonStr(payMessage));
        if (null == payMessage || StringUtils.isBlank(payMessage.getOrderSn())) {
            log.info("message is null or orderSn is blank");
            return;
        }
        //查找父订单
        OrderDO orderDO = this.findByOrderSn(payMessage.getOrderSn());
        String parentOrderSn = this.getParentOrderSn(payMessage.getOrderSn(), orderDO);
        // 如果订单支付成功 支付回调时发现订单已经取消（订单超时自动取消了），需要自动生成售后单，售后单状态为 已收货待退款
        if (OrderConstant.PAY_SUCCEED.equals(payMessage.getPayStatus()) &&
                (Objects.equals(OrderStatusEnum.CANCELED_SUB_AUTO.getCode(), orderDO.getOrderSubStatus()) || Objects.equals(OrderStatusEnum.CANCELED_SUB_CUSTOMER.getCode(), orderDO.getOrderSubStatus()))) {
            log.warn("支付回调时当前订单已取消，自动生成售后单，订单编号为：{}，当前父订单状态为：{}", orderDO.getOrderSn(), orderDO.getOrderSubStatus());
            executeSystemInitiatePostSale(orderDO);
            return;
        }
        if (!payMessage.getTotalFee().equals(orderDO.getPayTotalAmount())) {
            //企微告警
            OrderCombineDO orderCombineDO = orderCombineService.getByMallSn(payMessage.getOrderSn());
            qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.ORDER_PAY_CALL_BACK_PRICE_ERROR, orderCombineDO.getOrderSn());
        }
        //查找相应的子订单
        List<OrderDO> subOrders = findSubOrdersByParentOrderSn(parentOrderSn);
        List<String> orderSns = filterNeedOrderSns(subOrders, parentOrderSn, orderDO.getOrderStatus(), orderDO.getOrderSubStatus());
        List<OrderDO> virtualOrders = subOrders.stream().filter(x -> OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(x.getOrderType())).collect(Collectors.toList());
        if (!(OrderStatusEnum.WAIT_PAYMENT_SUB_PAYMENT_FAIL.getCode().equals(orderDO.getOrderSubStatus()) || OrderStatusEnum.WAIT_PAYMENT_SUB_WAIT_PAYMENT.getCode().equals(orderDO.getOrderSubStatus()))) {
            log.error("当前订单子状态不是11或12，不能执行支付回调逻辑，订单编号为：{}", orderDO.getOrderSn());
            return;
        }
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(orderSns, null, BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), payMessage, null, payMessage.getPayerUserId());
        Message<OrderStatusChangeEnum> message;
        if (OrderConstant.PAY_SUCCEED.equals(payMessage.getPayStatus())) {
            orderStatusDTO.setContent(OrderStatusChangeEnum.PAYED.getName());
            orderStatusDTO.setOrderMachineReadStatus(BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()));
            message = MessageBuilder.withPayload(OrderStatusChangeEnum.PAYED).setHeader("order", orderStatusDTO).build();
            try {
                log.info("虚拟订单列表：{}", virtualOrders);
                log.info("总体订单列表：{}", subOrders);
                if (CollUtil.isNotEmpty(virtualOrders)) {
                    virtualOrders.forEach(x -> syncCureOrderStatus(virtualOrders, payMessage));
                }
            } catch (Exception e) {
                log.error("同步问诊订单失败", e);
            }
        } else {
            message = MessageBuilder.withPayload(OrderStatusChangeEnum.PAYED_FAIL).setHeader("order", orderStatusDTO).build();
            orderStatusDTO.setContent(OrderStatusChangeEnum.PAYED_FAIL.getName());
            orderStatusDTO.setOrderMachineReadStatus(BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()));
            orderStatusDTO.setOrderPayStatus(PayStatusEnum.NOT_PAID.getCode());
        }
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, parentOrderSn)) {
            log.error("Thread name:{},支付状态修改异常，payMessage：{},orderStatusDTO{}", Thread.currentThread().getName(), payMessage, orderStatusDTO);
            return;
        }
        // 支付返回 payMessage 1-失败 0-成功  订单逻辑：0-失败 1-成功  经过状态机后 payMessage PayStatus 已重新转换
        if (PayStatusEnum.HAVE_PAID.getCode().equals(orderStatusDTO.getOrderPayStatus())) {
            log.info("parentOrderSn:{},payCallBack支付状态:{}", parentOrderSn, orderStatusDTO.getOrderPayStatus());
            //发送15分钟的延时队列，系统自动审核
            orderAutoCheckDelayHandler.sendOrderAutoCheck(orderDO.getOrderSn());
            //修改处方为已购
            Map<Integer, Set<Long>> recommendTypeIdsMap = syncClearCartAndUpdatePrescription(parentOrderSn, PrescriptionOperateConstant.BUY);
            //工单、处方 mq 消息
            orderPayNotifyHandler.sendOrderPayNotifyMessage(recommendTypeIdsMap, subOrders);
            eventTraceSDK.preSaveBusinessEventRecord(new OrderBuyEvent(), new OrderBuyEventRecordFactory(payMessage.getOrderSn(), subOrders
                    , omsOrderSkuIncentivePolicyService, orderItemService, eventUserProperties, adAssistantFeignClient, userRemotePlusService, incentiveBusinessRemoteApiPlus, calculateService, false, financeRemoteApiPlus,recommendRemotePlus));
            // 发送患者完成待支付待办MQ
            orderPayNotifyHandler.handlePrescriptionUnpaidBacklog(parentOrderSn);
        }
    }

    /**
     * 协定方支付成功发送公众号消息
     *
     * @param subOrders
     */
    private void sendAgreementWaitDeliveryMessage(List<OrderDO> subOrders, String parentOrderSn) {
        List<OrderDO> agreementOrders = subOrders.stream().filter(x -> OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(x.getOrderType())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(agreementOrders)) {
            return;
        }
        Map<Long, OrderPrescriptionDO> orderPrescriptionDOMap = orderPrescriptionService.findByOrderParentSn(parentOrderSn).stream().collect(Collectors.toMap(OrderPrescriptionDO::getBusinessId, Function.identity()));
        Map<String, List<OrderItemDO>> orderItemDOMap = orderItemService.findItemsByOrderSns(agreementOrders.stream().map(OrderDO::getOrderSn).collect(Collectors.toList())).stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
        for (OrderDO agreementOrder : agreementOrders) {
            Long patientId = null;
            try {
                PatientVO patientVO = userRemotePlusService.selectByUcUserId(agreementOrder.getUserId());
                patientId = patientVO.getId();
            } catch (Exception e) {
                log.error("获取收货人信息失败,患者id:{}", patientId, e);
            }
            Map<String, Object> paramMap = new HashMap<>(8);
            paramMap.put("id", agreementOrder.getId());
            paramMap.put("orderSn", agreementOrder.getOrderSn());
            paramMap.put("patientId", patientId);
            OrderItemDO itemDO = orderItemDOMap.get(agreementOrder.getOrderSn()).iterator().next();
            OrderPrescriptionDO orderPrescriptionDO = orderPrescriptionDOMap.get(itemDO.getBusinessId());
            paramMap.put("prescriptionName", orderPrescriptionDO.getBusinessDesc());
            String time = agreementPredictDeliveryConfig.getAgreementPredictTime(orderPrescriptionDO.getBusinessCode());
            paramMap.put("time", time);
            try {
                patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.ORDER_WAIT_DELIVERY, JSON.toJSONString(paramMap));
                log.info("发送协定方支付成功发送公众号消息,订单信息{}", agreementOrder);
            } catch (Exception e) {
                log.error("发送协定方支付成功发送公众号消息,订单信息{}", agreementOrder, e);
            }
        }
    }

    /**
     * 同步问诊信息、变更虚拟订单状态为已完成
     *
     * @param orderDOList
     * @param payMessage
     */
    public void syncCureOrderStatus(List<OrderDO> orderDOList, PayNotifyBusinessMsg payMessage) {
        log.info("开始同步问诊订单，param:{},{}", orderDOList, payMessage);
        try {
            orderDOList.forEach(orderDO -> {
                List<OrderItemPrescriptionDO> orderItemPrescriptionListByOrderSn = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderDO.getOrderSn());
                log.info("OrderItemPrescriptionDO,param:{}", orderItemPrescriptionListByOrderSn);
                if (CollUtil.isNotEmpty(orderItemPrescriptionListByOrderSn)) {
                    SyncCureOrderRequest syncCureOrderRequest = new SyncCureOrderRequest();
                    syncCureOrderRequest.setOrderNo(orderDO.getOrderSn());
                    syncCureOrderRequest.setConsultId(orderItemPrescriptionListByOrderSn.get(0).getBusinessId());
                    syncCureOrderRequest.setDiscountAmount(0);
                    syncCureOrderRequest.setFree(YesNoEnum.YES.getValue());
                    syncCureOrderRequest.setPayStatus(YesNoEnum.YES.getValue());
                    syncCureOrderRequest.setSettlementTime(DateUtil.date());
                    syncCureOrderRequest.setPayWay(PayTypeEnum.getConsultPayTypeByCode(orderDO.getPayType()));
                    syncCureOrderRequest.setShouldPayAmount(orderDO.getPayTotalAmount());
                    syncCureOrderRequest.setOrderType(OrderTypeEnum.VIRTUAL_ORDER.getCode());
                    syncCureOrderRequest.setPayNotifyBusinessMsg(BeanUtil.toBean(payMessage, com.drstrong.health.common.mq.PayNotifyBusinessMsg.class));
                    syncCureOrderRequest.setUcUserId(orderDO.getUserId());
                    generateCureOrderHandler.generateCureOrder(syncCureOrderRequest);
                    updateOrderStatusBySn(orderDO.getOrderSn(), OrderStatusEnum.FINISHED.getCode(), OrderStatusEnum.FINISHED_SUB_FINISHED.getCode(), payMessage);
                    //同步mongo
                    SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo = SyncOrderInfoToMongoEvent.OrderMongoInfo.builder()
                            .orderDO(getByOrderSn(orderDO.getOrderSn()))
                            .build();
                    applicationEventPublisher.publishEvent(new SyncOrderInfoToMongoEvent(orderMongoInfo));
                }
            });
        } catch (Exception e) {
            log.error("同步问诊订单失败", e);
        }
    }

    /**
     * 更新处方状态、回退购物车商品
     * <p/>父订单维度
     *
     * @param parentOrderSn
     * @param operateType
     * @return
     */
    private Map<Integer, Set<Long>> syncClearCartAndUpdatePrescription(String parentOrderSn, Integer operateType) {
        //仅筛选未作废处方
        List<OrderPrescriptionDO> orderPrescriptionList = orderPrescriptionService.findByOrderParentSnAndInvalid(parentOrderSn);
        if (CollectionUtils.isEmpty(orderPrescriptionList)) {
            log.error("更新处方信息，未查询到处方 parentOrderSn:{}", parentOrderSn);
            return Maps.newHashMap();
        }
        // 获取处方类型和处方id集合
        Map<Integer, Set<Long>> recommendTypeIdsMap = orderPrescriptionList.stream()
                .collect(Collectors.groupingBy(OrderPrescriptionDO::getBusinessType, Collectors.mapping(OrderPrescriptionDO::getBusinessId, Collectors.toSet())));
        // 更新购物车、处方
        shopCartFacade.updateCartAndPrescription(recommendTypeIdsMap, operateType);
        return recommendTypeIdsMap;
    }

    /**
     * 客服手动取消订单，以子订单为单位
     *
     * @param orderSn 订单编号
     * @param userId  用户id
     */
    @Override
    public void cmsCancelOrder(String orderSn, Integer operateType, Long userId) {
        if (StringUtils.isBlank(orderSn)) {
            return;
        }
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        Assert.isTrue(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode().equals(orderDO.getOrderSubStatus()) ||
                        OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS.getCode().equals(orderDO.getOrderSubStatus()) ||
                        OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS.getCode().equals(orderDO.getOrderSubStatus()) ||
                        OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED.getCode().equals(orderDO.getOrderSubStatus()) ||
                        OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_FAILED.getCode().equals(orderDO.getOrderSubStatus())
                , () -> new ParamValiateException("订单状态错误"));
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusDTO.setContent(OrderStatusChangeEnum.CMS_CANCELED.getName());
        orderStatusDTO.setOperateUserType(operateType);
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.CMS_CANCELED).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{},订单取消状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
    }

    /**
     * 订单自动审核
     *
     * @param orderSn 订单编号
     * @param userId  用户Id
     */
    @Override
    public void autoCheck(String orderSn, Long userId) {
        if (StringUtils.isBlank(orderSn)) {
            log.error("orderSn is blank");
            return;
        }
        // 1.获取父订单信息，如果不是父订单，找父订单信息
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            log.error("订单不存在,orderSn={}", orderSn);
            return;
        }
        if (!OrderConstant.PARENT_ORDER.equals(orderDO.getParentOrderSn())) {
            orderDO = this.findByOrderSn(orderDO.getParentOrderSn());
        }
        // 2.根据父订单找子订单
        List<OrderDO> subOrders = findSubOrdersByParentOrderSn(orderDO.getOrderSn());
        // 3.过滤出父子订单状态一致的
        List<String> orderSns = filterNeedOrderSns(subOrders, orderDO.getOrderSn(), orderDO.getOrderStatus(), orderDO.getOrderSubStatus());
        // 4.过滤出处于 待审核 的订单
        List<String> satisfyOrders = filterSatisfyOrders(orderSns);
        if (CollectionUtils.isEmpty(satisfyOrders)) {
            return;
        }
        // 5.修改订单状态为 22-自动审核通过，订单待推送
        log.info("autocheck orderSnList:{}", JsonUtils.toJSONString(satisfyOrders));
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(satisfyOrders, BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusDTO.setContent(OrderStatusChangeEnum.AUTO_PASS.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.AUTO_PASS).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderDO.getOrderSn())) {
            log.error("Thread name:{},订单取消状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderDO.getOrderSn());
            return;
        }
        // 6.推送订单到供应商
        orderPushThirdHandler.pushOrderToThirdStore(orderDO, satisfyOrders);
    }

    /**
     * 单个子订单审核
     *
     * @param orderSn
     * @param userId
     */
    @Override
    public void autoCheckSubOrder(String orderSn, Long userId) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            log.error("未找到订单信息,参数为:{}", orderSn);
            return;
        }
        // 1.修改订单状态为 22-自动审核通过，订单待推送
        OrderStatusDTO orderStatusUpdateDTO = new OrderStatusDTO(Lists.newArrayList(orderSn), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusUpdateDTO.setContent(OrderStatusChangeEnum.AUTO_PASS.getName());
        Message<OrderStatusChangeEnum> statusUpdateMessage = MessageBuilder.withPayload(OrderStatusChangeEnum.AUTO_PASS).setHeader("order", orderStatusUpdateDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(statusUpdateMessage, orderStatusUpdateDTO, orderDO.getOrderSn())) {
            log.error("Thread name:{},订单取消状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderDO.getOrderSn());
            return;
        }
        // 2.修改订单状态为 24-订单推送至店铺中
        OrderDO pushingOrderDo = this.findByOrderSn(orderSn);
        OrderStatusDTO orderPushingDTO = new OrderStatusDTO(Lists.newArrayList(orderSn), BaseCode.getByCode(OrderStatusEnum.class, pushingOrderDo.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, pushingOrderDo.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, pushingOrderDo.getOrderSubStatus()), null, null, userId);
        OrderStatusChangeEnum orderStatusChangeEnum = null;
        if (OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS.getCode().equals(pushingOrderDo.getOrderSubStatus())) {
            orderStatusChangeEnum = OrderStatusChangeEnum.CMS_PASS_2_PUSHING;
        } else if (OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS.getCode().equals(pushingOrderDo.getOrderSubStatus())) {
            orderStatusChangeEnum = OrderStatusChangeEnum.AUTO_PASS_2_PUSHING;
        } else if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED.getCode().equals(pushingOrderDo.getOrderSubStatus())) {
            orderStatusChangeEnum = OrderStatusChangeEnum.PUSS_FAIL_2_PUSHING;
        } else {
            log.info("非审核通过订单不可推送！");
            return;
        }
        orderPushingDTO.setContent(orderStatusChangeEnum.getName());
        Message<OrderStatusChangeEnum> pushingMessage = MessageBuilder.withPayload(orderStatusChangeEnum).setHeader("order", orderPushingDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(pushingMessage, orderPushingDTO, orderSn)) {
            log.error("Thread name:{},订单取消状态修改异常，订单编号：{}", Thread.currentThread().getName(), pushingOrderDo.getOrderSn());
            return;
        }
        // 3.发送MQ，触发订单推送三方，order的MQ入口：com.drstrong.health.order.mq.controller.MqController.sendChineseOrderDepositConsumerCallBack
        baseMqMessageHandler.sendMsg(mqTopicConfig.getOrderPushThirdTopic(), mqTopicConfig.getOrderPushThirdTag(), new ThirdStoreOrderEvent("", Lists.newArrayList(orderSn)));
    }

    private List<String> filterSatisfyOrders(List<String> orderSns) {
        List<OrderDO> byOrderSnList = this.findByOrderSnList(orderSns);
        if (CollectionUtils.isEmpty(byOrderSnList)) {
            return Collections.emptyList();
        }
        Map<String, OrderDO> orderSnMap = byOrderSnList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        return orderSns.stream().filter(o -> {
            OrderDO orderDO = orderSnMap.get(o);
            Boolean orderStatusFlag = Objects.equals(orderDO.getOrderSubStatus(), OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode()) &&
                    Objects.equals(orderDO.getOrderStatus(), OrderStatusEnum.WAIT_DELIVER.getCode());
            //订单人工审核具有[暂停审核操作] -- orderSn会存入redis
            return !RedisUtil.hashOps().hexist(ORDER_AUDIT_CONTROL_KEY, o) && Boolean.TRUE.equals(orderStatusFlag);
        }).collect(Collectors.toList());
    }

    /**
     * 过滤掉不符合状态要求的子订单
     *
     * @param subOrders     子订单列表
     * @param parentOrderSn 父订单
     * @return
     */
    private List<String> filterNeedOrderSns(List<OrderDO> subOrders, String parentOrderSn, Integer orderStatus, Integer orderSubStatus) {
        List<String> resultList = Lists.newArrayList();
        resultList.add(parentOrderSn);
        if (CollectionUtils.isEmpty(subOrders)) {
            return resultList;
        }
        subOrders.forEach(subOrder -> {
            //判断子订单的状态是否和父订单状态一致
            if (Objects.equals(subOrder.getOrderSubStatus(), orderSubStatus) && Objects.equals(subOrder.getOrderStatus(), orderStatus)) {
                resultList.add(subOrder.getOrderSn());
            }
        });
        return resultList;
    }

    /**
     * 自动取消订单
     */
    @Override
    public void autoCancel(String orderSn, Long userId) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        if (!OrderConstant.PARENT_ORDER.equals(orderDO.getParentOrderSn())) {
            orderDO = this.findByOrderSn(orderDO.getParentOrderSn());
        }
        /**
         * 只有订单状态为待支付或者支付失败，订单才可以做自动取消处理
         */
        if (!(Objects.equals(orderDO.getOrderSubStatus(), OrderStatusEnum.WAIT_PAYMENT_SUB_WAIT_PAYMENT.getCode()) ||
                Objects.equals(orderDO.getOrderSubStatus(), OrderStatusEnum.WAIT_PAYMENT_SUB_PAYMENT_FAIL.getCode()))) {
            return;
        }
        List<OrderDO> subOrders = findSubOrdersByParentOrderSn(orderDO.getOrderSn());
        List<String> orderSns = filterNeedOrderSns(subOrders, orderDO.getOrderSn(), orderDO.getOrderStatus(), orderDO.getOrderSubStatus());
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(orderSns, BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusDTO.setContent(OrderStatusChangeEnum.AUTO_CANCELED.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.AUTO_CANCELED).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderDO.getOrderSn())) {
            log.error("Thread name:{},订单取消状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderDO.getOrderSn());
            return;
        }
        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
        // 用户还未支付成功 --> 进行购物车商品回退
        syncClearCartAndUpdatePrescription(orderSn, PrescriptionOperateConstant.CANCEL);
        // 预占库存回滚
        handlerSkuStock(orderDO, orderSns, StockUpdateTypeEnum.UPDATE_TYPE_CANCEL_WILL);
    }

    /**
     * 订单推送三方成功：
     * 1.更改订单状态
     * 2.
     *
     * @param orderSn
     * @param userId
     */
    @Override
    public void pushThirdStoreSuccess(String orderSn, Long userId) {
        if (StringUtils.isBlank(orderSn)) {
            return;
        }
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        if (!(OrderStatusEnum.WAIT_DELIVER_SUB_PUSHING_THIRD.getCode().equals(orderDO.getOrderSubStatus()) || OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED.getCode().equals(orderDO.getOrderSubStatus()))) {
            log.error("订单状态不是推送至店铺中或订单推送失败订单，无法改为推送成功!,订单编号为:{}", orderSn);
            return;
        }
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusDTO.setContent(OrderStatusChangeEnum.PUSS_SUCCESS.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.PUSS_SUCCESS).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{},推送订单成功状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        if (!OrderTypeEnum.isParentOrderType(orderDO.getOrderType())) {
            //库存变更 --> 库存预占-，占用+
            handlerSkuStock(orderDO, Lists.newArrayList(orderDO.getOrderSn()), StockUpdateTypeEnum.UPDATE_TYPE_ASSIGN);
            //更新父订单状态
            updateParentOrderStatus(orderDO, orderStatusDTO);
        }
    }

    /**
     * 更新父订单状态
     * 【通用方法】 - 变更子订单状态时调用
     *
     * @param orderDO
     * @param orderStatusDTO
     */
    private void updateParentOrderStatus(OrderDO orderDO, OrderStatusDTO orderStatusDTO) {
        if (OrderTypeEnum.isParentOrderType(orderDO.getOrderType())) {
            return;
        }
        /**
         * 判断父订单是否需要更新
         */
        String parentOrderSn = orderDO.getParentOrderSn();
        OrderDO parentOrderDO = this.findByOrderSn(parentOrderSn);
        if (!PayStatusEnum.NOT_PAID.getCode().equals(parentOrderDO.getPayStatus())) {
            //只有当父订单未支付状态下、才进行父订单状态变更
            return;
        }
        List<OrderDO> subOrdersByParentOrderSn = this.findSubOrdersByParentOrderSn(parentOrderSn);
        long count = subOrdersByParentOrderSn.stream().map(OrderDO::getOrderSubStatus).distinct().count();
        if (count == 1) {
            orderStatusDTO.setOrderSns(Lists.newArrayList(parentOrderSn));
            Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.getByName(orderStatusDTO.getContent()))
                    .setHeader("order", orderStatusDTO).build();
            if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, parentOrderSn)) {
                log.error("更新父订单状态修改异常，订单编号：{}", parentOrderSn);
            }
        } else {
            log.error("变更父订单状态时,父订单下子订单的状态不一致,orderParentSn={}", parentOrderSn);
        }
    }

    /**
     * 库存扣减处理
     *
     * @param orderDO
     */
    private void handlerSkuStock(OrderDO orderDO, List<String> checkSubOrderSns, StockUpdateTypeEnum stockUpdateTypeEnum) {
        //过滤父订单
        checkSubOrderSns.removeIf(orderSn -> orderDO.getOrderSn().equals(orderSn) && OrderConstant.PARENT_ORDER.equals(orderDO.getParentOrderSn()));
        if (CollectionUtils.isEmpty(checkSubOrderSns)) {
            return;
        }
        List<OrderDO> subOrders = this.findByOrderSnList(checkSubOrderSns);
        List<OrderItemDO> allOrderItemList = orderItemService.findItemsByOrderSns(checkSubOrderSns);
        Map<String, List<OrderItemDO>> orderSnAndOrderItemsMap = allOrderItemList.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
        subOrders.forEach(subOrder -> {
            List<OrderItemDO> orderItemList = orderSnAndOrderItemsMap.get(subOrder.getOrderSn());
            if (CollectionUtils.isEmpty(orderItemList)) {
                return;
            }
            orderItemList.forEach(orderItemDO -> {
                OrderUpdateSkuStockMqEvent skuStockMqEvent = OrderUpdateSkuStockMqEvent.builder()
                        .orderSn(subOrder.getOrderSn())
                        .stockUpdateTypeEnum(stockUpdateTypeEnum)
                        .supplierId(subOrder.getSupplierId())
                        .skuStockQuantityBO(new SkuStockQuantityBO(orderItemDO.getSkuCode(), orderItemDO.getQuantity().longValue()))
                        .businessId(orderItemDO.getBusinessId())
                        .build();
                orderStackHandler.sendOrderStockMessage(skuStockMqEvent);
            });
            log.info("订单操作库存的逻辑处理完成,当前订单号为:{},当前的操作类型为:{}", subOrder.getOrderSn(), stockUpdateTypeEnum.getChangeType());
        });
    }

    @Override
    public void pushThirdStoreFail(String orderSn, Long userId) {
        if (StringUtils.isBlank(orderSn)) {
            return;
        }
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        //企微告警
        qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.ORDER_PUSH_FAILED, orderDO.getOrderSn());
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusDTO.setContent(OrderStatusChangeEnum.PUSS_FAIL.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.PUSS_FAIL).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{},推送订单失败状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
    }

    @Override
    public void customerCancel(String orderSn, Long userId) {
        if (StringUtils.isBlank(orderSn) || null == userId) {
            log.info("OrderServiceImpl.customerCancel orderSn or userId is Empty,orderSn:{},userId:{}", orderSn, userId);
            throw new ParamValiateException("orderSn or userId is empty");
        }
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            log.info("OrderServiceImpl.customerCancel orderSn：{}，orderDO is null", orderSn);
            throw new ParamValiateException("当前订单编号对应得订单信息为空");
        }
        if (!orderDO.getUserId().equals(userId)) {
            throw new ParamValiateException("非本人订单不可取消");
        }
        if (!OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderDO.getOrderStatus())) {
            throw new ParamValiateException("仅待支付订单可以取消");
        }
        List<OrderDO> subOrders = findSubOrdersByParentOrderSn(orderDO.getOrderSn());
        List<String> orderParentAndSubOrderSns = filterNeedOrderSns(subOrders, orderDO.getOrderSn(), orderDO.getOrderStatus(), orderDO.getOrderSubStatus());
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(orderParentAndSubOrderSns, BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusDTO.setContent(OrderStatusChangeEnum.CUSTOMER_CANCEL.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.CUSTOMER_CANCEL).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{},用户取消订单状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        //更新父订单状态
        updateParentOrderStatus(subOrders.get(0), orderStatusDTO);
        //更新处方状态、回退购物车商品
        syncClearCartAndUpdatePrescription(orderSn, PrescriptionOperateConstant.CANCEL);
        handlerSkuStock(orderDO, orderParentAndSubOrderSns, StockUpdateTypeEnum.UPDATE_TYPE_CANCEL_WILL);
    }

    @Override
    public void pushing(String orderSn, Long userId) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderSn),
                BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()),
                BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()),
                BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()),
                null, null, userId);
        OrderStatusChangeEnum orderStatusChangeEnum = null;
        /**
         * 人工审核通过，订单待推送 --> 手动审核通过到订单推送中
         * 自动审核通过，订单待推送 --> 自动审核通过到订单推送中
         * 订单推送失败           --> 订单推送失败到订单推送中
         */
        if (OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS.getCode().equals(orderDO.getOrderSubStatus())) {
            orderStatusChangeEnum = OrderStatusChangeEnum.CMS_PASS_2_PUSHING;
        } else if (OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS.getCode().equals(orderDO.getOrderSubStatus())) {
            orderStatusChangeEnum = OrderStatusChangeEnum.AUTO_PASS_2_PUSHING;
        } else if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED.getCode().equals(orderDO.getOrderSubStatus())) {
            orderStatusChangeEnum = OrderStatusChangeEnum.PUSS_FAIL_2_PUSHING;
        } else {
            log.info("非审核通过订单不可推送！");
            return;
        }
        orderStatusDTO.setContent(orderStatusChangeEnum.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(orderStatusChangeEnum).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{},订单取消状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderDO.getOrderSn());
            return;
        }
        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
    }

    @Override
    public OrderDO findByOrderSn(String orderSn) {
        if (StrUtil.isBlank(orderSn)) {
            log.info("查询订单参数为空,返回null");
            return null;
        }
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderDO::getOrderSn, orderSn).eq(OrderDO::getDelFlag, false);
        return this.getOne(qw);
    }

    @Override
    public List<OrderDO> findRelationOrderByOrderSn(String orderSn) {
        if (StrUtil.isBlank(orderSn)) {
            log.info("查询订单参数为空,返回null");
            return null;
        }
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderDO::getOrderSn, orderSn).eq(OrderDO::getDelFlag, false);
        OrderDO orderDO = this.getOne(qw);
        if (StrUtil.isEmpty(orderDO.getParentOrderSn()) || orderDO.getParentOrderSn().equals("0")) {
            log.info("invoke buildOrderContentResultMap3 parentOrderSn is empty");
            return Lists.newArrayList(orderDO);
        }
        QueryWrapper<OrderDO> parentQw = new QueryWrapper<>();
        parentQw.lambda().eq(OrderDO::getParentOrderSn, orderDO.getParentOrderSn()).eq(OrderDO::getDelFlag, false);
        return this.list(parentQw);
    }

    /**
     * 根据订单 id 查询订单信息,一些老业务上需要
     * <p> 新业务建议使用 orderSn 查询 </>
     *
     * @param orderId 订单 id
     * @return 订单信息
     * @author liuqiuyi
     * @date 2022/8/25 10:23
     */
    @Override
    public OrderDO findByOrderId(Long orderId) {
        if (Objects.isNull(orderId)) {
            return null;
        }
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderDO::getId, orderId).eq(OrderDO::getDelFlag, false);
        return this.getOne(qw);
    }

    @Override
    public List<OrderDO> findByOrderIds(List<Long> orderIds) {
        if (CollectionUtil.isEmpty(orderIds)) {
            return Lists.newArrayList();
        }
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderDO::getId, orderIds).eq(OrderDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    /**
     * 根据订单编号集合查询订单信息
     *
     * @param orderSnList 订单编号
     * @return 订单信息
     * @author liuqiuyi
     * @date 2022/8/22 17:23
     */
    @Override
    public List<OrderDO> findByOrderSnList(Collection<String> orderSnList) {
        if (CollectionUtils.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderDO::getOrderSn, orderSnList)
                .eq(OrderDO::getDelFlag, false);
        return this.list(qw);
    }

    /**
     * 查询用户最近一次的已购订单信息
     *
     * @param userId
     * @return
     */
    @Override
    public OrderDO findLastOrderByUserId(Long userId) {
        LambdaQueryWrapper<OrderDO> queryWrapper = new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getUserId, userId)
                .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OrderDO::getPayStatus, PayStatusEnum.HAVE_PAID.getCode())
                .eq(OrderDO::getParentOrderSn, "0")
                .orderByDesc(OrderDO::getId)
                .last("limit 1");
        return baseMapper.selectOne(queryWrapper);
    }

    /**
     * 更新订单状态
     * 由于订单状态机持久化订单信息
     *
     * @param orderStatusDTO
     * @return
     */
    @Override
    public boolean updateOrderStatusByOrderSn(OrderStatusDTO orderStatusDTO) {
        if (CollectionUtils.isEmpty(orderStatusDTO.getOrderSns())) {
            log.warn("订单状态修改：所传订单编号不能为空!");
            return false;
        }
        UpdateWrapper<OrderDO> uw = new UpdateWrapper<>();
        if (orderStatusDTO.getOrderSns().size() == 1) {
            uw.lambda().eq(OrderDO::getOrderSn, orderStatusDTO.getOrderSns().get(0)).eq(OrderDO::getDelFlag, false).eq(OrderDO::getOrderStatus, orderStatusDTO.getBeforeOrderParentStatus().getCode()).eq(OrderDO::getOrderSubStatus, orderStatusDTO.getBeforeOrderSubStatus().getCode());
        } else {
            uw.lambda().in(OrderDO::getOrderSn, orderStatusDTO.getOrderSns()).eq(OrderDO::getDelFlag, false).eq(OrderDO::getOrderStatus, orderStatusDTO.getBeforeOrderParentStatus().getCode()).eq(OrderDO::getOrderSubStatus, orderStatusDTO.getBeforeOrderSubStatus().getCode());
        }
        PayNotifyBusinessMsg payMessage = orderStatusDTO.getPayMessage();
        if (null != payMessage) {
            uw.set("pay_status", orderStatusDTO.getOrderPayStatus());
            if (PayStatusEnum.HAVE_PAID.getCode().equals(orderStatusDTO.getOrderPayStatus())) {
                uw.set("pay_transaction_id", payMessage.getTransactionId());
                uw.set("payment_time", orderStatusDTO.getChangedAt());
                //目前只有1 微信
                uw.set("pay_type", PayTypeEnum.getPayTypeByPayChannel(payMessage.getPayWay()).getCode());
                //收款渠道：1微信  2宁波银行
                uw.set("pay_channel", payMessage.getPayWay());
            }
        }
        if (null != orderStatusDTO.getAfterOrderParentStatus()) {
            uw.set("order_status", orderStatusDTO.getAfterOrderParentStatus().getCode());
        }
        if (null != orderStatusDTO.getAfterOrderSubStatus()) {
            uw.set("order_sub_status", orderStatusDTO.getAfterOrderSubStatus().getCode());
        }
        uw.set(Objects.nonNull(orderStatusDTO.getDeliveryTime()), "delivery_time", orderStatusDTO.getDeliveryTime());
        uw.set(Objects.nonNull(orderStatusDTO.getReceiverTime()), "receiver_time", orderStatusDTO.getReceiverTime());
        uw.set(Objects.nonNull(orderStatusDTO.getCompletedTime()), "completed_time", orderStatusDTO.getCompletedTime());
        if (null != orderStatusDTO.getChangedAt()) {
            uw.set("changed_at", orderStatusDTO.getChangedAt());
        }
        if (null != orderStatusDTO.getChangedBy()) {
            uw.set("changed_by", orderStatusDTO.getChangedBy());
        } else {
            uw.set("changed_by", 0L);
        }
        return this.update(uw);
    }

    @Override
    public List<OrderDO> findSubOrdersByParentOrderSn(String parentOrderSn) {
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderDO::getParentOrderSn, parentOrderSn).eq(OrderDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public List<OrderDO> findSubOrdersByParentOrderSns(List<String> parentOrderSns) {
        if (CollectionUtil.isEmpty(parentOrderSns)) {
            return Lists.newArrayList();
        }
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().in(OrderDO::getParentOrderSn, parentOrderSns).eq(OrderDO::getDelFlag, false);
        return baseMapper.selectList(qw);
    }

    @Override
    public List<OrderDO> findMyParentOrderByPage(OrderQuery orderQuery, Page<?> page) {
        return this.baseMapper.findParentOrderByPage(orderQuery, page);
    }

    @Override
    public List<OrderDO> findSubOrderByPage(Integer orderStatus, Long userId, Page<MyOrderVO> page) {
        if (null == page) {
            log.info("OrderServiceImpl.findSubOrderByPage param page is null");
            return Lists.newArrayList();
        }
        return this.baseMapper.findSubOrderByPage(orderStatus, userId, page);
    }

    @Override
    public List<OrderDO> findSubOrderByPage(OrderQuery orderQuery, com.baomidou.mybatisplus.extension.plugins.pagination.Page<?> page) {
        Ensure.that(orderQuery).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectSubOrderByPage(orderQuery, page);
    }

    @Override
    public List<OrderDO> getOrderListByOrderSubStatus(Integer orderSubStatus, LocalDateTime createAtStart) {
        return this.list(Wrappers.<OrderDO>lambdaQuery()
                .eq(OrderDO::getOrderSubStatus, orderSubStatus)
                .eq(OrderDO::getDelFlag, Boolean.FALSE)
                .ge(OrderDO::getCreatedAt, createAtStart)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundCallBack(RefundNotifyOrderMqEvent endPostsaleNotifyMqEvent) {
        String orderSn = endPostsaleNotifyMqEvent.getOrderSn();
        BigDecimal returnPrice = endPostsaleNotifyMqEvent.getReturnPrice();
        BigDecimal productReturnPrice = endPostsaleNotifyMqEvent.getProductReturnPrice();
        OrderDO orderDO = this.findByOrderSn(orderSn);
        BigDecimal payTotalAmount = NumberUtils.integerCentsToYuanBigDecimal(orderDO.getPayTotalAmount());
        BigDecimal productTotalAmount = NumberUtils.integerCentsToYuanBigDecimal(orderDO.getProductTotalAmount());
        if (returnPrice.compareTo(payTotalAmount) > 0 || returnPrice.compareTo(BigDecimal.ZERO) < 0) {
            log.error("refund price is non compliance with rules");
            return;
        }
        UpdateWrapper<OrderDO> uw = new UpdateWrapper<>();
        uw.lambda().eq(OrderDO::getDelFlag, false);
        if (NumberUtils.equalBigDecimal(returnPrice, payTotalAmount)) {
            //全部退款
            Boolean flag = checkAllOrder(orderDO);
            OrderStatusDTO orderStatusDTO = new OrderStatusDTO();
            if (flag) {
                uw.lambda().in(OrderDO::getOrderSn, Arrays.asList(orderSn, orderDO.getParentOrderSn()));
                orderStatusDTO.setOrderSns(Arrays.asList(orderSn, orderDO.getParentOrderSn()));
            } else {
                uw.lambda().eq(OrderDO::getOrderSn, orderSn);
                orderStatusDTO.setOrderSns(Collections.singletonList(orderSn));
            }
            orderStatusDTO.setCompletedTime(LocalDateTime.now());
            orderStatusDTO.setPayMessage(PayNotifyBusinessMsg.builder().payStatus(PayStatusEnum.REFUND_ALL.getCode()).build());
            uw.set("completed_time", LocalDateTime.now());
            uw.set("pay_status", PayStatusEnum.REFUND_ALL.getCode());
            this.update(uw);
        } else {
            //部分退款
            uw.lambda().eq(OrderDO::getOrderSn, orderSn);
            if (NumberUtils.equalBigDecimal(productReturnPrice, BigDecimal.ZERO)) {
                return;
            } else {
                if (NumberUtils.equalBigDecimal(productReturnPrice, productTotalAmount)) {
                    uw.set("pay_status", PayStatusEnum.REFUND_ALL_PART.getCode());
                } else {
                    uw.set("pay_status", PayStatusEnum.REFUND_PART.getCode());
                }
            }
            this.update(uw);
        }
        //更新mongo
        SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo = SyncOrderInfoToMongoEvent.OrderMongoInfo.builder()
                .orderDO(getByOrderSn(orderSn))
                .build();
        applicationEventPublisher.publishEvent(new SyncOrderInfoToMongoEvent(orderMongoInfo));
    }

    /**
     * 订单全部退货(变更订单状态、进销存订单状态)
     *
     * @param orderSn
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundGoodsCallBack(String orderSn, Integer operateType, Long userId, Integer returnedStatus, Boolean allReturnedFlag) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            log.error("OrderServiceImpl.refundGoodsCallBack orderSn:{}，orderDO is null", orderSn);
            return;
        }
        Integer orderSubStatus = orderDO.getOrderSubStatus();
        if (!OrderStatusEnum.CANCELED_SUB_CMS.getCode().equals(orderSubStatus)) {
            if (allReturnedFlag) {
                //订单商品全部退货才变更订单状态
                LambdaUpdateWrapper<OrderDO> updateWrapper = new LambdaUpdateWrapper<OrderDO>()
                        .eq(OrderDO::getDelFlag, Boolean.FALSE)
                        .eq(OrderDO::getOrderSn, orderSn)
                        .set(OrderDO::getOrderSubStatus, OrderStatusEnum.CANCELED_SUB_REFUND_ALL_AMOUNT.getCode())
                        .set(OrderDO::getOrderStatus, OrderStatusEnum.CANCELED.getCode())
                        .set(OrderDO::getChangedAt, LocalDateTime.now());
                update(updateWrapper);
                //订单操作日志 查询订单,获取订单修改前的状态
                OrderInfoMongoDO orderInfoMongoDO = orderInfoMongoService.findOrderInfoByOrderSn(orderSn);
                OrderStatusDTO orderStatusDTO = OrderStatusDTO.builder()
                        .orderSns(Collections.singletonList(orderSn))
                        .afterOrderParentStatus(OrderStatusEnum.CANCELED)
                        .afterOrderSubStatus(OrderStatusEnum.CANCELED_SUB_REFUND_ALL_AMOUNT)
                        .beforeOrderParentStatus(BaseCode.getByCode(OrderStatusEnum.class, orderInfoMongoDO.getOrderBaseInfo().getOrderStatus()))
                        .beforeOrderSubStatus(BaseCode.getByCode(OrderStatusEnum.class, orderInfoMongoDO.getOrderBaseInfo().getOrderSubStatus()))
                        .changedBy(Objects.nonNull(userId) ? userId : orderDO.getChangedBy())
                        .content(OrderStatusEnum.CANCELED_SUB_REFUND_ALL_AMOUNT.getName())
                        .operateUserType(operateType)
                        .build();
                orderOperateHandler.sendOperateAfterEvent(orderStatusDTO);
                //更新mongo
                SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo = SyncOrderInfoToMongoEvent.OrderMongoInfo.builder()
                        .orderDO(getByOrderSn(orderSn))
                        .build();
                applicationEventPublisher.publishEvent(new SyncOrderInfoToMongoEvent(orderMongoInfo));
            }
            //更新订单进销存状态
            if (!OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) && Objects.nonNull(returnedStatus)) {
                iDepositOrderInfoService.updateDepositOrderReturned(orderDO.getOrderSn(), returnedStatus);
            }
        }
    }

    /**
     * 校验全部退款子订单的父订单的所有子订单是否全部退款
     *
     * @param orderDO
     * @return
     */
    private Boolean checkAllOrder(OrderDO orderDO) {
        String orderSn = orderDO.getOrderSn();
        String parentOrderSn = orderDO.getParentOrderSn();
        if ("0".equals(parentOrderSn)) {
            return Boolean.FALSE;
        }
        List<OrderDO> orderSubDOList = this.findNotContainsSubOrdersByParentOrderSn(orderSn, parentOrderSn);
        List<OrderDO> collect = orderSubDOList.stream().filter(o -> !o.getOrderStatus().equals(OrderStatusEnum.CANCELED.getCode())).collect(Collectors.toList());
        return CollectionUtils.isEmpty(collect);
    }

    /**
     * 根据父订单查询所有子订单（不包含当前子订单）
     *
     * @param orderSn
     * @param parentOrderSn
     * @return
     */
    public List<OrderDO> findNotContainsSubOrdersByParentOrderSn(String orderSn, String parentOrderSn) {
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderDO::getParentOrderSn, parentOrderSn).eq(OrderDO::getDelFlag, false).ne(OrderDO::getOrderSn, orderSn);
        return baseMapper.selectList(qw);
    }

    @Override
    public String getParentOrderSn(String orderSn, OrderDO orderDO) {
        if (StringUtils.isBlank(orderSn) && null == orderDO) {
            return null;
        }
        if (null == orderDO) {
            orderDO = this.findByOrderSn(orderSn);
        }
        if (OrderConstant.PARENT_ORDER.equals(orderDO.getParentOrderSn())) {
            return orderDO.getOrderSn();
        } else {
            return orderDO.getParentOrderSn();
        }
    }

    @Override
    public int getWaitDeliverNumber(Long userId) {
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderDO::getUserId, userId).eq(OrderDO::getOrderStatus, OrderStatusEnum.WAIT_DELIVER.getCode()).ne(OrderDO::getParentOrderSn, OrderConstant.PARENT_ORDER).eq(OrderDO::getDelFlag, false);
        return this.count(qw);
    }

    /**
     * 三方订单发货
     * 改变订单状态：订单推送成功 --> 待收货，有物流信息
     *
     * @param orderSn
     * @param userId
     */
    @Override
    public void deliveryOrder(String orderSn, Long userId) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, LocalDateTime.now(), userId);
        orderStatusDTO.setDeliveryTime(LocalDateTime.now()); // 发货时间
        orderStatusDTO.setContent(OrderStatusChangeEnum.PUSS_SUCCESS_2_WAIT_RECEIVING.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.PUSS_SUCCESS_2_WAIT_RECEIVING).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{}, 订单推送成功到待收货 状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        log.info("订单{}的状态修改为{}", orderSn, OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS);
        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
    }

    @Override
    public void pharmacyCancel(String orderSn, Long userId) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, LocalDateTime.now(), userId);
        orderStatusDTO.setDeliveryTime(LocalDateTime.now());
        orderStatusDTO.setContent(OrderStatusChangeEnum.PHARMACY_SUCCESS_2_SUPPLIER_CANCEL.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.PHARMACY_SUCCESS_2_SUPPLIER_CANCEL).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{}, 订单推送成功 --> 已取消：三方系统取消，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        // 发送企微告警
        qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.SUPPLIER_CANCEL_ORDER, orderSn);
    }

    @Override
    public void receivedOrder(String orderSn, Long userId) {
        if (StringUtils.isBlank(orderSn)) {
            return;
        }
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, LocalDateTime.now(), userId);
        LocalDateTime nowTime = LocalDateTime.now();
        orderStatusDTO.setReceiverTime(nowTime); // 确认收货时间
        orderStatusDTO.setCompletedTime(nowTime); // 订单完成时间
        orderStatusDTO.setContent(OrderStatusChangeEnum.RECEIVED.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.RECEIVED).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{}, 待收货到已完成 状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }

        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
    }

    @Override
    @Deprecated
    public List<OrderDO> findContainHealthOrders(Set<String> orderParentSns) {
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        return baseMapper.selectList(qw);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeOrder(String orderSn) {
        OrderDO order = findByOrderSn(orderSn);
        if (Objects.isNull(order)) {
            log.info("OrderServiceImpl.customerCancel orderSn：{}，orderDO is null", orderSn);
            throw new ParamValiateException("当前订单编号未查询到订单");
        }
        if (!order.getUserId().equals(UserUtil.getUserId())) {
            throw new ParamValiateException("非本人订单不可删除");
        }
        if (!(OrderStatusEnum.FINISHED.getCode().equals(order.getOrderStatus())
                || OrderStatusEnum.CANCELED.getCode().equals(order.getOrderStatus()))) {
            throw new BusinessException("仅支持已完成或已取消订单的删除");
        }
        //校验售后状态
        ResultVO<Integer> resultVO = postsale2OrderRemoteApi.getCountByOrderSn(orderSn, Arrays.asList(
                PostsaleStatusEnum.NO_RECEIVED_NO_REFUND.code,
                PostsaleStatusEnum.RECEIVED_NO_REFUND.code,
                PostsaleStatusEnum.NO_RECEIVED_REFUND.code
        ));
        if (resultVO.getData() > 0) {
            throw new BusinessException("请至售后流程结束后在操作删除");
        }
        order.setPatientDelFlag(Boolean.TRUE);
        order.setChangedAt(LocalDateTime.now());
        this.updateById(order);
    }

    @Override
    public void pushPharmacyReceivedSuccess(String orderSn, Long userId) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, userId);
        orderStatusDTO.setContent(OrderStatusChangeEnum.PUSS_SUCCESS_2_PHARMACY.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.PUSS_SUCCESS_2_PHARMACY).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{},订单推送成功到药房状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
    }

    @Override
    public void pharmacyShippedSuccess(String orderSn, Long userId) {
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            log.error("未找到订单信息,订单编号为:{}", orderSn);
            return;
        }
        //订单状态修改
        OrderStatusDTO orderStatusDTO = new OrderStatusDTO(Lists.newArrayList(orderDO.getOrderSn()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderStatus()), BaseCode.getByCode(OrderStatusEnum.class, orderDO.getOrderSubStatus()), null, null, null);
        orderStatusDTO.setDeliveryTime(LocalDateTime.now());
        orderStatusDTO.setContent(OrderStatusChangeEnum.PHARMACY_SUCCESS_2_WAIT_RECEIVING.getName());
        Message<OrderStatusChangeEnum> message = MessageBuilder.withPayload(OrderStatusChangeEnum.PHARMACY_SUCCESS_2_WAIT_RECEIVING).setHeader("order", orderStatusDTO).build();
        if (!orderStateMachineHandler.sendEventSuccess(message, orderStatusDTO, orderSn)) {
            log.error("Thread name:{},药房接收成功到待收货状态修改异常，订单编号：{}", Thread.currentThread().getName(), orderSn);
            return;
        }
        log.info("订单 {} 的状态修改为 {}", orderSn, OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS);
        //更新父订单状态
        updateParentOrderStatus(orderDO, orderStatusDTO);
    }

    @Override
    public void pharmacyShipped(String orderSn, String deliveryId, Long companyId) {
        //更新订单状态
        this.pharmacyShippedSuccess(orderSn, null);
        OrderDO orderDO = this.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        if (orderDO.getSupplierId() != null) {
            //进销存存储
            DepositOrderInfoDO depositOrderInfoDO = depositOrderInfoService.getDepositOrderInfoByOrderIdAndConfirmStatus(orderDO.getId());
            if (depositOrderInfoDO != null) {
                depositOrderInfoDO.setOrderStatus(DepositOrderStatusEnum.DELIVER.getCode());
                depositOrderInfoService.updateById(depositOrderInfoDO);
            }
        }
        if (StringUtils.isEmpty(deliveryId)) {
            return;
        }
        //更新库存
        updateStock(orderDO);
        // 查询供应商信息
        SupplierInfoResponse supplierInfoResponse = supplierRemotePlusService.queryByIdOrCode(orderDO.getSupplierId(), null);
        //物流信息存储
        LogisticsOrderDO logisticsOrderDO = new LogisticsOrderDO();
        logisticsOrderDO.setOrderId(orderDO.getId());
        logisticsOrderDO.setOrderSn(orderDO.getOrderSn());
        logisticsOrderDO.setLogisticsCompanyId(companyId);
        logisticsOrderDO.setDeliveryId(deliveryId);
        logisticsOrderDO.setRouteStatus(LogisticsStatusEnum.PICKUP.getCode());
        LocalDateTime time = LocalDateTime.now();
        logisticsOrderDO.setCreatedBy(supplierInfoResponse.getSupplierName());
        logisticsOrderDO.setChangedAt(time);
        logisticsOrderDO.setChangedAt(time);
        logisticsOrderDO.setChangedBy(supplierInfoResponse.getSupplierName());
        logisticsOrderService.saveOrUpdate(logisticsOrderDO);
        // 同步物流信息到Mongo
        orderLogisticsHandler.sendOrderLogistics(logisticsOrderDO);
        //发送物流消息到公众号
        pushMessageUtil.pushMsgToUser(orderSn);
    }

    private void updateStock(OrderDO order) {
        List<OrderItemDO> orderItemList = orderItemService.findItemsByOrderSn(order.getOrderSn());
        List<OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOList = orderInfoMongoService.getOrderPostsaleInfo(order.getOrderSn());
        Map<String, OrderInfoMongoDO.PostsaleItemMongoDO> postsaleItemMongoDOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(postsaleItemMongoDOList)) {
            Map<String, OrderInfoMongoDO.PostsaleItemMongoDO> itemMongoDOMap = postsaleItemMongoDOList.stream().collect(Collectors.toMap(s -> s.getSkuCode() + StrUtil.COLON + s.getBusinessId(), dto -> dto, (v1, v2) -> v2));
            postsaleItemMongoDOMap.putAll(itemMongoDOMap);
        }
        List<OrderUpdateSkuStockMqEvent> skuStockMqEventList = orderItemList.stream().map(cartItem -> {
            //商品存在部分明细发生售后且确认收货
            OrderInfoMongoDO.PostsaleItemMongoDO postsaleItemMongoDO = postsaleItemMongoDOMap.getOrDefault(cartItem.getSkuCode() + StrUtil.COLON + cartItem.getBusinessId(), null);
            Long quantity = Objects.nonNull(postsaleItemMongoDO) ? cartItem.getQuantity() - postsaleItemMongoDO.getReturnQuantity().longValue() : cartItem.getQuantity();
            SkuStockQuantityBO skuStockQuantityBO = new SkuStockQuantityBO(cartItem.getSkuCode(), quantity);
            return OrderUpdateSkuStockMqEvent.builder()
                    .orderSn(order.getOrderSn())
                    .stockUpdateTypeEnum(StockUpdateTypeEnum.UPDATE_TYPE_DELIVERY)
                    .supplierId(order.getSupplierId())
                    .businessId(cartItem.getBusinessId())
                    .skuStockQuantityBO(skuStockQuantityBO)
                    .build();
        }).collect(Collectors.toList());
        //记录库存更改
        orderStackHandler.sendOrderStockMessage(skuStockMqEventList);
    }

    /**
     * 获取订单详情
     * <p/>这个接口需要兼容供应链四期的历史数据，中药房之前的数据是没有虚拟父订单的，所以需要忽略这部分数据，不能报错影响售后查询
     *
     * @param ignoreOrderCombineError 忽略父订单异常，true 忽略，false 不忽略
     * @author liuqiuyi
     * @date 2024/4/25 10:15
     */
    @Override
    public OrderDTO findOrderDTOByOrderSn(String orderSn, boolean isDealAgreement, boolean ignoreOrderCombineError) {
        if (StringUtils.isBlank(orderSn)) {
            return null;
        }
        OrderDTO orderDTO = this.baseMapper.findOrderDTOByOrderSn(orderSn);
        Assert.isFalse(orderDTO == null, () -> new BusinessException("获取订单详情失败"));
        //查询虚拟订单号
        OrderCombineDO orderCombineDO = orderCombineService.getByOrderSnCompatibleOldData(orderDTO.getParentOrderSn());
        if (!ignoreOrderCombineError) {
            Assert.isTrue(orderCombineDO != null && StringUtils.isNotBlank(orderCombineDO.getOrderSn()), () -> new BusinessException("获取虚拟订单SN失败"));
        }
        orderDTO.setCombineOrderSn(Objects.isNull(orderCombineDO) ? null : orderCombineDO.getOrderSn());
        //查询ITME信息
        List<OrderItemDTO> orderItemDTOS = orderItemService.findOrderItemDTOByOrderSn(orderSn);
        OrderPrescriptionDO byOrderParentSnAndBusinessType = orderPrescriptionService.findByOrderParentSnAndBusinessType(orderDTO.getParentOrderSn(), orderDTO.getOrderType());
        if (null != byOrderParentSnAndBusinessType) {
            orderDTO.setBusinessId(Optional.of(byOrderParentSnAndBusinessType).map(OrderPrescriptionDO::getBusinessId).orElse(0L));
        }
        if (isDealAgreement) {
            orderDTO.setOrderItems(dealAgreementOrderItems(orderItemDTOS));
        } else {
            Set<String> codeList = orderItemDTOS.stream().filter(s -> Objects.nonNull(s.getDiscountInfo())).map(s -> s.getDiscountInfo().getDiscountDeatilInfoList().iterator().next().getCode()).collect(Collectors.toSet());
            Map<String, ProductDiscountInfoVO> discountInfoVOMap = Maps.newHashMap();
            if (CollectionUtil.isNotEmpty(codeList)) {
                discountInfoVOMap.putAll(storeSkuRemotePlusService.getDiscountInfo(codeList).stream().collect(Collectors.toMap(ProductDiscountInfoVO::getDiscountCode, Function.identity())));
            }
            for (OrderItemDTO orderItemDTO : orderItemDTOS) {
                if (Objects.nonNull(orderItemDTO.getDiscountInfo()) && CollectionUtil.isNotEmpty(orderItemDTO.getDiscountInfo().getDiscountDeatilInfoList())) {
                    //sku优惠信息
                    String code = orderItemDTO.getDiscountInfo().getDiscountDeatilInfoList().iterator().next().getCode();
                    ProductDiscountInfoVO productDiscountInfoVO = discountInfoVOMap.get(code);
                    if (Objects.nonNull(productDiscountInfoVO)) {
                        Long discountAmount = BigDecimalUtil.yuan2Fen(orderItemDTO.getSalePrice()) - BigDecimalUtil.yuan2Fen(orderItemDTO.getSkuRealPrice());
                        orderItemDTO.setActivityInfo(cmsOperationFacade.getorderDiscountInfo(productDiscountInfoVO, discountAmount));
                    }
                }
            }
            orderDTO.setOrderItems(orderItemDTOS);
        }
        return orderDTO;
    }

    /**
     * 协定方订单明细处理[当作单个sku]
     *
     * @param orderItemList
     * @return
     */
    private List<OrderItemDTO> dealAgreementOrderItems(List<OrderItemDTO> orderItemList) {
        List<OrderItemDTO> result = Lists.newArrayList();
        if (CollUtil.isNotEmpty(orderItemList)) {
            List<OrderItemDTO> agreementOrderItem = orderItemList.stream().filter(x -> BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode().equals(x.getBuyWay())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(agreementOrderItem)) {
                Map<String, List<OrderItemDTO>> agreement = agreementOrderItem.stream().collect(Collectors.groupingBy(OrderItemDTO::getOrderSn));
                Map<String, PrescriptionSimpleInstanceBO> instanceBOMap = myOrderFacade.generateAgreementMap(Lists.newArrayList(agreement.keySet()));
                agreement.keySet().forEach(key -> {
                    OrderItemDTO productVO = new OrderItemDTO();
                    PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO = instanceBOMap.get(key);
                    productVO.setSkuName(prescriptionSimpleInstanceBO.getPrescriptionName());
                    productVO.setSkuCode(prescriptionSimpleInstanceBO.getPrescriptionSn());
                    productVO.setBusinessType(OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                    productVO.setBuyWay(BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode());
                    productVO.setBusinessId(prescriptionSimpleInstanceBO.getInstanceId());
                    productVO.setBusinessSn(prescriptionSimpleInstanceBO.getInstanceSn());
                    productVO.setSalePrice(BigDecimalUtil.fen2Yuan(prescriptionSimpleInstanceBO.getPrescriptionAmount()));
                    productVO.setBuyQuantity(new BigDecimal(prescriptionSimpleInstanceBO.getPostNum()));
                    productVO.setRealAmount(BigDecimalUtil.fen2Yuan(prescriptionSimpleInstanceBO.getPrescriptionAmount()));
                    result.add(productVO);
                });
            }
            result.addAll(orderItemList.stream().filter(x -> !BuyWayEnum.AGREEMENT_PRESCRIPTION_BUY_WAY.getCode().equals(x.getBuyWay())).collect(Collectors.toList()));
        }
        return result;
    }

    @Override
    public OrderDTO findOrderDTODetailByOrderSn(String orderSn) {
        OrderDTO orderDTO = findOrderDTOByOrderSn(orderSn, true, false);
        //订单类型
        orderDTO.setOrderTypeName(OrderTypeEnum.getByCode(orderDTO.getOrderType()).getName());
        //从新的店铺系统中获取店铺名称
        orderDTO.setStoreName(productStoreRemotePlusService.getStoreName(orderDTO.getStoreId()));
        //获取供应商名称
        orderDTO.setSupplierName(supplierRemotePlusService.getStoreName(orderDTO.getSupplierId()));
        return orderDTO;
    }

    @Override
    public List<OrderDO> selectByStoreId(Long storeId) {
        return super.baseMapper.selectByStoreId(storeId);
    }

    @Override
    public List<OrderStatusVo> getOrderStatusInfo(List<Integer> orderStatusList, List<Integer> orderType, LocalDateTime createAtStart) {
        List<OrderStatusVo> list = new ArrayList<>();
        if (CollectionUtil.isEmpty(orderStatusList)) {
            log.info("无订单子状态，返回空");
            return null;
        }
        QueryWrapper<OrderDO> qw = new QueryWrapper<>();
        qw.lambda()
                .in(OrderDO::getOrderSubStatus, orderStatusList)
                .in(OrderDO::getOrderType, orderType)
                .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .ge(ObjectUtil.isNotNull(createAtStart), OrderDO::getCreatedAt, createAtStart);
        List<OrderDO> order = this.list(qw);
        order.forEach(o -> {
            OrderStatusVo orderStatusVo = new OrderStatusVo();
            BeanUtils.copyProperties(o, orderStatusVo);
            list.add(orderStatusVo);
        });
        return list;
    }

    @Override
    public List<OrderPrescriptionVo> getPrescriptionInfo(List<String> orderParentSns, Integer businessType, Long supplierId) {
        List<OrderPrescriptionVo> list = new ArrayList<>();
        QueryWrapper<OrderDO> orderQw = new QueryWrapper<>();
        orderQw.lambda().in(OrderDO::getParentOrderSn, orderParentSns).in(OrderDO::getOrderType, Arrays.asList(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()))
                .eq(OrderDO::getSupplierId, supplierId).eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        List<OrderDO> orders = this.list(orderQw);
        for (OrderDO orderDO : orders) {
            QueryWrapper<OrderItemPrescriptionDO> qw = new QueryWrapper<>();
            qw.lambda().eq(OrderItemPrescriptionDO::getBusinessType, businessType).eq(OrderItemPrescriptionDO::getOrderSn, orderDO.getOrderSn());
            List<OrderItemPrescriptionDO> orderPrescription = orderItemPrescriptionService.list(qw);
            if (CollectionUtil.isNotEmpty(orderPrescription)) {
                OrderItemPrescriptionDO orderItemPrescriptionDO = orderPrescription.get(0);
                OrderPrescriptionVo orderPrescriptionVo = new OrderPrescriptionVo();
                BeanUtils.copyProperties(orderItemPrescriptionDO, orderPrescriptionVo);
                orderPrescriptionVo.setOrderId(orderDO.getId());
                orderPrescriptionVo.setOrderParentSn(orderDO.getParentOrderSn());
                orderPrescriptionVo.setOrderStatus(orderDO.getOrderStatus());
                orderPrescriptionVo.setHospitalId(productChinesePlusService.getAgencyIdByStoreId(orderDO.getStoreId()).intValue());
                list.add(orderPrescriptionVo);
            }
        }
        return list;
    }

    @Override
    public List<OrderPrescriptionVo> getPrescriptionInfo(OrderDO orderDO) {
        List<OrderPrescriptionVo> list = new ArrayList<>();
        QueryWrapper<OrderItemPrescriptionDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderItemPrescriptionDO::getBusinessType, orderDO.getOrderType()).eq(OrderItemPrescriptionDO::getOrderSn, orderDO.getOrderSn());
        List<OrderItemPrescriptionDO> orderPrescription = orderItemPrescriptionService.list(qw);
        // 获取店铺id
        int storeId = productChinesePlusService.getAgencyIdByStoreId(orderDO.getStoreId()).intValue();
        for (OrderItemPrescriptionDO orderItemPrescriptionDO : orderPrescription) {
            OrderPrescriptionVo orderPrescriptionVo = new OrderPrescriptionVo();
            BeanUtils.copyProperties(orderItemPrescriptionDO, orderPrescriptionVo);
            orderPrescriptionVo.setOrderId(orderDO.getId());
            orderPrescriptionVo.setOrderParentSn(orderDO.getParentOrderSn());
            orderPrescriptionVo.setOrderStatus(orderDO.getOrderStatus());
            orderPrescriptionVo.setHospitalId(storeId);
            list.add(orderPrescriptionVo);
        }
        return list;
    }

    @Override
    public List<OrderInfoDTO> getOrderByPrescriptionId(Long businessId, Integer businessType) {
        // 1.根据处方查询订单
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.listOrderItemPrescriptionByPrescription(businessId, businessType);
        if (CollectionUtil.isEmpty(orderItemPrescriptionDOList)) {
            log.info("根据处方id未查询到订单详情，处方id为：{}，处方类型为：{}", businessId, businessType);
            return Lists.newArrayList();
        }
        // 2.查询订单信息
        List<String> orderSnList = orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getOrderSn).distinct().collect(Collectors.toList());
        List<OrderDO> orderDOList = findByOrderSnList(orderSnList);
        // 3.组装返回值
        List<OrderInfoDTO> orderInfoDTOList = Lists.newArrayListWithCapacity(orderDOList.size());
        for (OrderDO orderDO : orderDOList) {
            // 查询收货信息
            String orderSn = Objects.equals("0", orderDO.getParentOrderSn()) || StringUtils.isBlank(orderDO.getParentOrderSn()) ? orderDO.getOrderSn() : orderDO.getParentOrderSn();
            OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(orderSn);
            OrderInfoDTO orderInfoDTO = new OrderInfoDTO();
            BeanUtils.copyProperties(orderDO, orderInfoDTO);
            orderInfoDTO.setOrderId(orderDO.getId());
            orderInfoDTO.setUcUserId(orderDO.getUserId());
            String receiverName = Optional.ofNullable(orderReceiverDO).map(OrderReceiverDO::getReceiverName).orElse("");
            orderInfoDTO.setReceiverName(receiverName);
            orderInfoDTO.setTotalAmount(new BigDecimal(orderDO.getProductTotalAmount().toString()));
            orderInfoDTO.setOriginalTotalAmount(new BigDecimal(orderDO.getOriginalTotalAmount().toString()));
            orderInfoDTO.setFreight(new BigDecimal(orderDO.getDeliveryAmount().toString()));
            orderInfoDTO.setRealPay(new BigDecimal(orderDO.getPayTotalAmount().toString()));
            orderInfoDTO.setPayTime(PayStatusEnum.NOT_PAID.getCode().equals(orderDO.getPayStatus()) ? null : DateUtil.date(orderDO.getPaymentTime()));
            orderInfoDTO.setCreatedAt(DateUtil.date(orderDO.getCreatedAt()));
            List<OrderOperateHistoryDO> orderOperateHistoryDOS = orderOperateHistoryService.findByOrderSn(orderDO.getOrderSn());
            if (CollectionUtil.isNotEmpty(orderOperateHistoryDOS)) {
                OrderOperateHistoryDO orderReceivingHistoryDO = null;
                OrderOperateHistoryDO orderFinishedHistoryDO = null;
                for (OrderOperateHistoryDO orderOperateHistoryDO : orderOperateHistoryDOS) {
                    if (OrderStatusEnum.WAIT_RECEIVING.getCode().equals(orderOperateHistoryDO.getAfterOrderStatus())) {
                        orderReceivingHistoryDO = orderOperateHistoryDO;
                        continue;
                    }
                    if (OrderStatusEnum.FINISHED.getCode().equals(orderOperateHistoryDO.getAfterOrderStatus())) {
                        orderFinishedHistoryDO = orderOperateHistoryDO;
                    }
                }
                orderInfoDTO.setSendTime(Objects.nonNull(orderReceivingHistoryDO) ? DateUtil.date(orderDO.getDeliveryTime()) : null);
                orderInfoDTO.setReceiverTime(Objects.nonNull(orderFinishedHistoryDO) ? DateUtil.date(orderDO.getReceiverTime()) : null);
            }
            if (OrderStatusEnum.isFinished(orderDO.getOrderStatus())) {
                orderInfoDTO.setCompletedTime(DateUtil.date(orderDO.getCompletedTime()));
            }
            orderInfoDTO.setOrderStatus(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()));
            orderInfoDTO.setOrderStatusCode(orderDO.getOrderStatus());
            orderInfoDTO.setOrderSubStatusCode(orderDO.getOrderSubStatus());
            //获取物流单号
            OrderLogisticsVO logisticsDetail = orderLogisticsFacade.getLogisticsDetail(orderDO.getOrderSn());
            orderInfoDTO.setDeliveryId(logisticsDetail.getDeliveryId());

            orderInfoDTOList.add(orderInfoDTO);
        }
        return orderInfoDTOList;
    }


    @Override
    public List<OrderChinesePrescriptionDetailDTO> getChinesePrescriptionInfo(Long prescriptionId) {
        OrderItemPrescriptionDO orderItemPrescriptionDO = orderItemPrescriptionService.getOrderItemPrescriptionByPrescription(prescriptionId, PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode());
        if (Objects.isNull(orderItemPrescriptionDO)) {
            return Lists.newArrayList();
        }
        String orderSn = orderItemPrescriptionDO.getOrderSn();
        List<OrderItemDO> itemDOList = orderItemService.findItemsByOrderSn(orderSn);
        return BeanUtil.copyToList(itemDOList, OrderChinesePrescriptionDetailDTO.class);
    }

    @Override
    public List<OrderInfoDTO> getChineseOrderInfos(List<Long> businessIds, Integer businessType) {
        List<OrderInfoDTO> orderInfoDTOList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(businessIds)) {
            return orderInfoDTOList;
        }
        List<OrderItemPrescriptionDO> orderItemPrescriptionByPrescriptions = orderItemPrescriptionService.getOrderItemPrescriptionByPrescriptions(businessIds, businessType);
        if (CollectionUtils.isEmpty(orderItemPrescriptionByPrescriptions)) {
            return orderInfoDTOList;
        }
        Set<String> orderSnList = orderItemPrescriptionByPrescriptions.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
        Map<String, List<OrderItemPrescriptionDO>> map = orderItemPrescriptionByPrescriptions.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn, Collectors.toList()));
        List<OrderDO> orderDOList = this.findByOrderSnList(Lists.newArrayList(orderSnList));
        orderDOList.stream().sorted(Comparator.comparing(OrderDO::getCreatedAt).reversed());
        if (CollectionUtils.isEmpty(orderDOList)) {
            return orderInfoDTOList;
        }
        for (OrderDO orderDO : orderDOList) {
            OrderInfoDTO orderInfoDTO = new OrderInfoDTO();
            BeanUtils.copyProperties(orderDO, orderInfoDTO);
            orderInfoDTO.setOrderId(orderDO.getId());
            orderInfoDTO.setUcUserId(orderDO.getUserId());
            orderInfoDTO.setTotalAmount(new BigDecimal(orderDO.getProductTotalAmount().toString()));
            orderInfoDTO.setFreight(new BigDecimal(orderDO.getDeliveryAmount().toString()));
            orderInfoDTO.setRealPay(new BigDecimal(orderDO.getPayTotalAmount().toString()));
            orderInfoDTO.setSendTime(DateUtil.date(orderDO.getDeliveryTime()));
            orderInfoDTO.setPayTime(DateUtil.date(orderDO.getPaymentTime()));
            orderInfoDTO.setCreatedAt(DateUtil.date(orderDO.getCreatedAt()));
            orderInfoDTO.setOrderStatus(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()));
            orderInfoDTO.setOrderStatusCode(orderDO.getOrderStatus());
            orderInfoDTO.setOrderSubStatusCode(orderDO.getOrderSubStatus());
            if (OrderStatusEnum.isFinished(orderDO.getOrderStatus())) {
                orderInfoDTO.setCompletedTime(DateUtil.date(orderDO.getCompletedTime()));
            }
            List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = map.get(orderDO.getOrderSn());
            orderInfoDTO.setPrescriptionId(orderItemPrescriptionDOList.get(0).getBusinessId());
            orderInfoDTOList.add(orderInfoDTO);
        }
        return orderInfoDTOList;
    }

    /**
     * 改变父订单状态
     *
     * @param orderParentSn
     * @param afterStatus
     */
    @Override
    public void updateParentOrderStatus(String orderParentSn, Integer afterStatus) {
        List<OrderDO> subOrdersByParentOrderSn = this.findSubOrdersByParentOrderSn(orderParentSn);
        long count = subOrdersByParentOrderSn.stream().map(OrderDO::getOrderSubStatus).distinct().count();
        /**
         * 父订单下的多个子订单状态一致才可以更新父订单状态
         */
        if (count == 1 && afterStatus.equals(subOrdersByParentOrderSn.get(0).getOrderSubStatus())) {
            //订单推送成功
            if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(afterStatus)) {
                this.pushThirdStoreSuccess(subOrdersByParentOrderSn.get(0).getParentOrderSn(), null);
            }
            //三方药店已接收
            if (OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(afterStatus)) {
                this.pushPharmacyReceivedSuccess(subOrdersByParentOrderSn.get(0).getParentOrderSn(), null);
            }
            //待收货，有物流信息
            if (OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode().equals(afterStatus)) {
                this.pharmacyShippedSuccess(subOrdersByParentOrderSn.get(0).getParentOrderSn(), null);
            }
        } else {
            log.error("变更父订单状态时,父订单下子订单的状态不一致,orderParentSn={}", orderParentSn);
        }
    }

    @Override
    public List<RecomMaxEndTimeVO> getDueAtUcPatientIdListByDoctorId(Long doctorId) {
        List<RecomMaxEndTimeVO> recomMaxEndTimeVOList = this.baseMapper.getDueAtUcPatientIdListByDoctorId(doctorId);
        log.info("商城中药到期时间患者信息:{}", recomMaxEndTimeVOList);
        return recomMaxEndTimeVOList;
    }

    @Override
    public List<RecomMaxEndTimeVO> batchGetDueAtUcPatientIdListByDoctorIds(Set<Long> doctorIds) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }
        List<RecomMaxEndTimeVO> recomMaxEndTimeVOList = this.baseMapper.batchGetDueAtUcPatientIdListByDoctorIds(doctorIds);
        log.info("batchGetDueAtUcPatientIdListByDoctorIds 商城中药到期时间患者信息:{}", recomMaxEndTimeVOList);
        return recomMaxEndTimeVOList;
    }

    @Override
    public List<RecomMaxPayTimeVO> batchGetRecomOrderMaxPayTime(Set<Long> doctorIds, String beginDate, String endDate) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            return Lists.newArrayList();
        }
        List<RecomMaxPayTimeVO> resultList = this.baseMapper.batchGetRecomOrderMaxPayTime(doctorIds, beginDate, endDate);
        log.info("batchGetRecomOrderMaxPayTime 中药处方订单的最大支付时间:{}", resultList);
        return resultList;
    }

    @Override
    public void updateOrderReviewByOrderSn(String orderSn, String reviewContent) {
        LambdaUpdateWrapper<OrderDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(OrderDO::getOrderSn, orderSn)
                .eq(OrderDO::getDelFlag, Boolean.FALSE)
                .set(OrderDO::getReviewContent, reviewContent);
        this.update(updateWrapper);
    }

    @Override
    public void updatePayTypeByOrderSn(String orderSn, Integer payType) {
        LambdaUpdateWrapper<OrderDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.and((w) -> w.eq(OrderDO::getOrderSn, orderSn).or().eq(OrderDO::getParentOrderSn, orderSn));
        updateWrapper.eq(OrderDO::getDelFlag, Boolean.FALSE)
                .set(OrderDO::getPayType, payType);
        this.update(updateWrapper);
    }

    @Override
    public List<PaymentHisPayDetailResponse> getPaymentHisPayDetail(String orderSn) {
        //获取虚拟父订单号
        String parentOrderSn = orderCombineMapper.selectOrderSnByB2cOrderSn(orderSn);
        return payRemotePlusService.getPaymentHisPayDetail(parentOrderSn);
    }

    @Override
    public List<MedicationDealDTO> getInitMedicationChineseOrderListByDate(String startDate, String endDate) {
        return orderMapper.getInitMedicationChineseOrderListByDate(startDate, endDate);
    }

    @Override
    public List<ChineseMedicineDeliveryErrorVO> updateNewChineseOrderDelivery(List<ChineseMedicineDeliveryVO> chineseMedicineDeliveryVOS, Integer supplier) {
        Map<String, ChineseMedicineDeliveryVO> chineseMedicineDeliveryMap = chineseMedicineDeliveryVOS.stream()
                .collect(Collectors.toMap(ChineseMedicineDeliveryVO::getNoteId, Function.identity(), (oldData, newData) -> oldData));

        List<ChineseMedicineDeliveryErrorVO> errorVOList = Lists.newArrayList();
        for (Map.Entry<String, ChineseMedicineDeliveryVO> entry : chineseMedicineDeliveryMap.entrySet()) {
            try {
                processNewOrderDelivery(entry, supplier);
            } catch (Exception e) {
                addErrorVOList(errorVOList, entry, e);
            }
        }
        return errorVOList;
    }

    private void processNewOrderDelivery(Map.Entry<String, ChineseMedicineDeliveryVO> entry, Integer supplier) {
        // 1.校验快递公司编号是否正确
        checkChineseOrderDelivery(entry.getValue());
        // 2.如果是天江,则默认导入的是中药处方 id,如果是其他供应商,则默认是订单编号
        SupplierInfoResponse supplierInfoResponse = supplierRemotePlusService.queryByIdOrCode(Long.valueOf(supplier), null);
        boolean flag = SupplierNewEnum.TIAN_JIANG.getCode().equals(supplierInfoResponse.getSupplierCode());
        OrderDO orderDO = this.getAndCheckOrder(entry.getKey(), flag);
        if (Objects.isNull(orderDO) || !orderDO.getSupplierId().equals(supplier.longValue())) {
            throw new BusinessException("供应商不存在该数据");
        }
        // 3.判断订单状态
        if ((flag && !OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(orderDO.getOrderSubStatus())) ||
                (!flag && !OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(orderDO.getOrderSubStatus()))) {
            throw new BusinessException("订单状态不支持导入");
        }
        Long companyId; // 快递公司
        String expressCompany = entry.getValue().getExpressCompany().trim();
        if (LogisticsCompanyEnum.SF.getCode().equals(expressCompany)) {
            companyId = LogisticsCompanyEnum.SF.getId();
        } else if ("jd".equals(expressCompany)) {
            companyId = LogisticsCompanyEnum.JD.getId();
        } else {
            companyId = LogisticsCompanyEnum.EMS.getId();
        }
        String deliveryId = entry.getValue().getDeliveryId().trim(); // 快递单号
        this.orderAutoShipping(orderDO, flag, deliveryId, companyId, supplier);
        log.info("导入物流信息,更新订单物流信息成功,订单编号为:{},订单对应的供应商为:{}", orderDO.getOrderSn(), supplier);
    }

    private void orderAutoShipping(OrderDO orderDO, Boolean flag, String deliveryId, Long companyId, Integer supplierId) {
        String orderSn = orderDO.getOrderSn();
        if (flag) {
            this.pharmacyShippedSuccess(orderSn, null);
        } else {
            this.deliveryOrder(orderSn, null);
        }
        //更新库存
        updateStock(orderDO);
        //物流信息存储
        SupplierInfoResponse supplierInfoResponse = supplierRemotePlusService.queryByIdOrCode(Long.valueOf(supplierId), null);
        LogisticsOrderDO logisticsOrderDO = new LogisticsOrderDO();
        logisticsOrderDO.setOrderId(orderDO.getId());
        logisticsOrderDO.setOrderSn(orderDO.getOrderSn());
        logisticsOrderDO.setLogisticsCompanyId(companyId);
        logisticsOrderDO.setDeliveryId(deliveryId);
        logisticsOrderDO.setRouteStatus(LogisticsStatusEnum.ON_WAY.getCode());
        logisticsOrderDO.setCreatedBy(supplierInfoResponse.getSupplierName());
        logisticsOrderDO.setChangedBy(supplierInfoResponse.getSupplierName());
        logisticsOrderService.saveOrUpdate(logisticsOrderDO);
        // 同步物流信息到Mongo
        orderLogisticsHandler.sendOrderLogistics(logisticsOrderDO);
        //发送物流消息到公众号
        pushMessageUtil.pushMsgToUser(orderSn);
    }

    private OrderDO getAndCheckOrder(String key, Boolean flag) {
        if (flag) {
            OrderItemPrescriptionDO orderItemPrescriptionByPrescription = orderItemPrescriptionService.getOrderItemPrescriptionByPrescription(Long.valueOf(key), PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode());
            if (Objects.isNull(orderItemPrescriptionByPrescription)) {
                throw new BusinessException("不存在该处方数据");
            }
            return this.findByOrderSn(orderItemPrescriptionByPrescription.getOrderSn());
        }
        OrderDO orderDO = this.findByOrderSn(key);
        if (Objects.isNull(orderDO)) {
            throw new BusinessException("订单号不存在");
        }
        return orderDO;
    }

    private void addErrorVOList(List<ChineseMedicineDeliveryErrorVO> errorVOList, Map.Entry<String, ChineseMedicineDeliveryVO> entry, Exception e) {
        ChineseMedicineDeliveryVO medicineDeliveryVO = entry.getValue();
        ChineseMedicineDeliveryErrorVO chineseMedicineDeliveryErrorVO = ChineseMedicineDeliveryErrorVO.builder()
                .noteId(medicineDeliveryVO.getNoteId())
                .deliveryId(medicineDeliveryVO.getDeliveryId())
                .expressCompany(medicineDeliveryVO.getExpressCompany())
                .build();
        if (e instanceof BusinessException) {
            BusinessException be = (BusinessException) e;
            chineseMedicineDeliveryErrorVO.setErrorMsg(be.getMessage());
        } else {
            log.error("processChineseOrderDelivery exception, msg={}", e.getMessage(), e);
            chineseMedicineDeliveryErrorVO.setErrorMsg("系统异常");
        }
        errorVOList.add(chineseMedicineDeliveryErrorVO);
    }

    private void checkChineseOrderDelivery(ChineseMedicineDeliveryVO medicineDeliveryVO) {
        String expressCompany = medicineDeliveryVO.getExpressCompany().trim();
        if (!EXPRESS_COMPANY_LIST.contains(expressCompany)) {
            throw new BusinessException("该快递公司编码非法，暂无法处理");
        }
        String deliveryId = medicineDeliveryVO.getDeliveryId().trim();
        if (deliveryId.startsWith(LogisticsCompanyEnum.SF.getTag()) && !expressCompany.equals(LogisticsCompanyEnum.SF.getCode())) {
            throw new BusinessException("顺丰快递的快递公司编号不正确");
        }

    }

    @Override
    public List<OrderDeliveryDTO> selectOrderDeliveryDTOList(Date dateFrom, Date dateTo) {
        List<OrderDeliveryDTO> orderDeliveryDTOS = this.baseMapper.selectOrderDeliveryDTOList(DateUtil.format(dateFrom, "yyyy-MM-dd HH:mm:ss"), DateUtil.format(dateTo, "yyyy-MM-dd HH:mm:ss"));
        if (CollectionUtils.isEmpty(orderDeliveryDTOS)) {
            return new ArrayList<>();
        }
        List<Long> doctorIds = orderDeliveryDTOS.stream().map(OrderDeliveryDTO::getDoctorId).collect(Collectors.toList());
        List<Long> ucPatientIds = orderDeliveryDTOS.stream().map(OrderDeliveryDTO::getUcPatientId).collect(Collectors.toList());
        Map<Long, PatientVO> patientVOMap = userRemotePlusService.selectByUcUserIdsToMap(ucPatientIds);
        Map<Long, DoctorVO> doctorInfoVOMap = userRemotePlusService.selectDoctorByIdsToMap(doctorIds);
        for (OrderDeliveryDTO dto : orderDeliveryDTOS) {
            dto.setPatientId(patientVOMap.get(dto.getUcPatientId()) != null ? patientVOMap.get(dto.getUcPatientId()).getId() : null);
            dto.setUcDoctorId(doctorInfoVOMap.get(dto.getDoctorId()) != null ? doctorInfoVOMap.get(dto.getDoctorId()).getUcUserId() : null);
        }
        return orderDeliveryDTOS;
    }

    @Override
    public void updateOrderStatusBySn(String orderSn, Integer orderStatus, Integer orderSubStatus, PayNotifyBusinessMsg payMessage) {
        if (CharSequenceUtil.isEmpty(orderSn) || null == orderStatus || null == orderSubStatus) {
            return;
        }
        getBaseMapper().updateOrderStatusBySn(orderSn, orderStatus, orderSubStatus, payMessage);
    }

    /**
     * 根据订单类型和状态查询
     */
    @Override
    public List<OrderDO> queryOrderByStatuesAndTypeAndSupplierId(List<Integer> orderStatus, List<Integer> orderTypes, Long supplierId, LocalDateTime createAtStart) {
        LambdaQueryWrapper<OrderDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderDO::getDelFlag, false)
                .in(CollectionUtil.isNotEmpty(orderTypes), OrderDO::getOrderType, orderTypes)
                .in(CollectionUtil.isNotEmpty(orderStatus), OrderDO::getOrderSubStatus, orderStatus)
                .eq(Objects.nonNull(supplierId), OrderDO::getSupplierId, supplierId)
                .ge(Objects.nonNull(createAtStart), OrderDO::getCreatedAt, createAtStart);
        return super.list(queryWrapper);
    }

    @Override
    public List<OrderDO> queryDepositOrderInfoByStatues(Set<Integer> orderStatus, Set<Integer> orderTypes, LocalDateTime createAtStart) {
        return this.baseMapper.queryDepositOrderInfoByStatues(orderStatus, orderTypes, createAtStart);
    }

    @Override
    public List<OrderStatusVO> getOrderInfoByRecomId(Set<Long> recomIds, Integer bussinessType) {
        HashMap<String, OrderStatusVO> resultMap = Maps.newHashMap();
        if (CollectionUtils.isEmpty(recomIds)) {
            return Lists.newArrayList();
        }
        List<Integer> bussinessTypeList = Lists.newArrayList();
        if (Objects.isNull(bussinessType) || (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(bussinessType) || PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(bussinessType) || PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(bussinessType))) {
            bussinessTypeList = Lists.newArrayList(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode(), PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
        } else if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(bussinessType)) {
            bussinessTypeList.add(PrescriptionTypeEnum.HEALTH_TYPE.getCode());
        }
        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderItemPrescriptionDO>()
                .eq(OrderItemPrescriptionDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(OrderItemPrescriptionDO::getBusinessType, bussinessTypeList)
                .in(OrderItemPrescriptionDO::getBusinessId, recomIds);
        List<OrderItemPrescriptionDO> orderPrescriptionDOS = orderItemPrescriptionMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(orderPrescriptionDOS)) {
            return Lists.newArrayList();
        }
        Map<Long, List<OrderItemPrescriptionDO>> businessIdAndOrderItemPrescriptionDOMap = orderPrescriptionDOS.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
        Set<String> orderSnList = orderPrescriptionDOS.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
        LambdaQueryWrapper<OrderDO> wrapper = new LambdaQueryWrapper<OrderDO>()
                .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(OrderDO::getOrderSn, orderSnList);
        List<OrderDO> orderDOList = baseMapper.selectList(wrapper);
        Map<String, OrderDO> orderDOMap = orderDOList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        for (Long recomId : recomIds) {
            List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = businessIdAndOrderItemPrescriptionDOMap.get(recomId);
            if (CollectionUtil.isEmpty(orderItemPrescriptionDOList)) {
                continue;
            }
            Set<String> orderSns = orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
            for (String orderSn : orderSns) {
                OrderDO orderDO = orderDOMap.get(orderSn);
                if (Objects.nonNull(orderDO)) {
                    Date paymentAt = ObjectUtil.notEqual(orderDO.getPayStatus(), PayStatusEnum.NOT_PAID.getCode()) ? LocalDateUtil.localDateTimeToDate(orderDO.getPaymentTime()) : null;

                    CmsPageOrderStatusEnum cmsPageOrderStatusEnum = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDO.getOrderSubStatus());
                    OrderStatusVO orderStatusVO = OrderStatusVO.builder()
                            .orderId(orderDO.getId())
                            .orderSn(orderDO.getOrderSn())
                            .recomId(recomId)
                            .status(orderDO.getOrderStatus())
                            .subStatus(orderDO.getOrderSubStatus())
                            .displayStatus(Objects.nonNull(cmsPageOrderStatusEnum) ? cmsPageOrderStatusEnum.getCode() : null)
                            .displayStatusDesc(Objects.nonNull(cmsPageOrderStatusEnum) ? cmsPageOrderStatusEnum.getName() : null)
                            .createdAt(Date.from(orderDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                            .paymentAt(paymentAt)
                            .build();
                    resultMap.put(orderStatusVO.getOrderSn(),orderStatusVO);
                }
            }
        }
        return Lists.newArrayList(resultMap.values());
    }

    @Override
    public List<OrderStatusVO> getOrderInfoByRecomIdList(OrderInfoByRecomIdReq orderInfoByRecomIdReq) {
        if (CollectionUtils.isEmpty(orderInfoByRecomIdReq.getRecomIds())) {
            return Lists.newArrayList();
        }
        Set<Long> recomIds = orderInfoByRecomIdReq.getRecomIds();
        Integer bussinessType = orderInfoByRecomIdReq.getBussinessType();
        HashMap<String, OrderStatusVO> resultMap = Maps.newHashMap();
        if (CollectionUtils.isEmpty(recomIds)) {
            return Lists.newArrayList();
        }
        List<Integer> bussinessTypeList = Lists.newArrayList();
        if (Objects.isNull(bussinessType) || (PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(bussinessType) || PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(bussinessType) || PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(bussinessType))) {
            bussinessTypeList = Lists.newArrayList(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode(), PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
        } else if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(bussinessType)) {
            bussinessTypeList.add(PrescriptionTypeEnum.HEALTH_TYPE.getCode());
        }
        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderItemPrescriptionDO>().eq(OrderItemPrescriptionDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()).in(OrderItemPrescriptionDO::getBusinessType, bussinessTypeList).in(OrderItemPrescriptionDO::getBusinessId, recomIds);
        List<OrderItemPrescriptionDO> orderPrescriptionDOS = orderItemPrescriptionMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(orderPrescriptionDOS)) {
            return Lists.newArrayList();
        }
        Map<Long, List<OrderItemPrescriptionDO>> businessIdAndOrderItemPrescriptionDOMap = orderPrescriptionDOS.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
        Set<String> orderSnList = orderPrescriptionDOS.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
        LambdaQueryWrapper<OrderDO> wrapper = new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()).in(OrderDO::getOrderSn, orderSnList);
        List<OrderDO> orderDOList = baseMapper.selectList(wrapper);
        Map<String, OrderDO> orderDOMap = orderDOList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        for (Long recomId : recomIds) {
            List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = businessIdAndOrderItemPrescriptionDOMap.get(recomId);
            if (CollectionUtil.isEmpty(orderItemPrescriptionDOList)) {
                continue;
            }
            Set<String> orderSns = orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
            for (String orderSn : orderSns) {
                OrderDO orderDO = orderDOMap.get(orderSn);
                if (Objects.nonNull(orderDO)) {
                    Date paymentAt = ObjectUtil.notEqual(orderDO.getPayStatus(), PayStatusEnum.NOT_PAID.getCode()) ? LocalDateUtil.localDateTimeToDate(orderDO.getPaymentTime()) : null;

                    CmsPageOrderStatusEnum cmsPageOrderStatusEnum = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDO.getOrderSubStatus());
                    OrderStatusVO orderStatusVO = OrderStatusVO.builder().orderId(orderDO.getId()).orderSn(orderDO.getOrderSn()).recomId(recomId).status(orderDO.getOrderStatus()).subStatus(orderDO.getOrderSubStatus()).displayStatus(Objects.nonNull(cmsPageOrderStatusEnum) ? cmsPageOrderStatusEnum.getCode() : null).displayStatusDesc(Objects.nonNull(cmsPageOrderStatusEnum) ? cmsPageOrderStatusEnum.getName() : null).createdAt(Date.from(orderDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant())).paymentAt(paymentAt).build();
                    resultMap.put(orderStatusVO.getOrderSn(),orderStatusVO);
                }
            }
        }
        return Lists.newArrayList(resultMap.values());
    }

    /**
     * 根据健康辅助方ID获取最新订单售后状态
     *
     * @param healthPrescriptionIds
     * @return
     */
    @Override
    public Map<Long, Integer> getHealthPrescriptionPostSaleStatusInfo(List<Long> healthPrescriptionIds) {
        LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderItemPrescriptionDO>()
                .eq(OrderItemPrescriptionDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OrderItemPrescriptionDO::getBusinessType, PrescriptionTypeEnum.HEALTH_TYPE.getCode())
                .in(OrderItemPrescriptionDO::getBusinessId, healthPrescriptionIds);
        List<OrderItemPrescriptionDO> orderPrescriptionDOList = orderItemPrescriptionMapper.selectList(queryWrapper);
        Map<Long, List<OrderItemPrescriptionDO>> orderSnAndOrderItemPrescriptionDO = orderPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
        Set<String> orderSnList = orderPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(orderSnList)) {
            return Maps.newHashMap();
        }
        List<PostsaleDetailResponse> lastPostsaleDetailByOrderSnList = postSale2OrderPlusService.getLastPostsaleDetailByOrderSnList(orderSnList.stream().collect(Collectors.toList()));
        Map<String, PostsaleDetailResponse> orderSnAndPostsaleDetailResponseMap = lastPostsaleDetailByOrderSnList.stream().collect(Collectors.toMap(PostsaleDetailResponse::getOrderSn, Function.identity()));
        Map<Long, Integer> result = Maps.newHashMap();
        for (Long healthPrescriptionId : healthPrescriptionIds) {
            List<OrderItemPrescriptionDO> orderItemPrescriptionDOS = orderSnAndOrderItemPrescriptionDO.get(healthPrescriptionId);
            if (CollectionUtils.isEmpty(orderItemPrescriptionDOS)) {
                continue;
            }
            String orderSn = orderItemPrescriptionDOS.get(0).getOrderSn();
            PostsaleDetailResponse postsaleDetailResponse = orderSnAndPostsaleDetailResponseMap.get(orderSn);
            if (Objects.isNull(postsaleDetailResponse)) {
                continue;
            }
            result.put(healthPrescriptionId, postsaleDetailResponse.getPostsaleStatus());
        }
        return result;
    }

    @Override
    public List<OrderItemDetailVO> getOrderItemListByOrderId(Long orderId) {
        if (Objects.isNull(orderId)) {
            return Lists.newArrayList();
        }
        OrderDO orderDO = baseMapper.selectById(orderId);
        if (Objects.isNull(orderDO)) {
            throw new BusinessException("订单不存在！");
        }
        return orderItemService.findItemsByOrderSn(orderDO.getOrderSn()).stream().map(orderItemDO -> OrderItemDetailVO.builder()
                        .id(orderItemDO.getId())
                        .orderId(orderDO.getId())
                        .productId(orderItemDO.getProductId())
                        .productName(orderItemDO.getProductName())
                        .skuId(orderItemDO.getSkuId())
                        .skuName(orderItemDO.getSkuName())
                        .icon(orderItemDO.getMasterImageUrl())
                        .quantity(orderItemDO.getQuantity())
                        .salePrice(orderItemDO.getProductAmount())
                        .purchasePrice(orderItemDO.getPurchasePrice().longValue())
                        .rx(orderItemDO.getRx())
                        .doctorId(orderItemDO.getDoctorId())
                        .recomId(orderItemDO.getBusinessId())
                        .medicineAttributeId(orderItemDO.getMedicineAttributeId())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public OrderItemDetailVO getOrderItemByOrderItemId(Long orderItemId) {
        if (Objects.isNull(orderItemId)) {
            return null;
        }
        OrderItemDO orderItemDO = orderItemService.getById(orderItemId);
        if (Objects.isNull(orderItemDO)) {
            throw new BusinessException("订单明细不存在！");
        }
        OrderDTO orderDTO = baseMapper.findOrderDTOByOrderSn(orderItemDO.getOrderSn());
        return OrderItemDetailVO.builder()
                .id(orderItemDO.getId())
                .orderId(orderDTO.getOrderId())
                .orderSn(orderDTO.getOrderSn())
                .orderType(orderDTO.getOrderType())
                .productId(orderItemDO.getProductId())
                .productName(orderItemDO.getProductName())
                .skuId(orderItemDO.getSkuId())
                .skuName(orderItemDO.getSkuName())
                .icon(orderItemDO.getMasterImageUrl())
                .quantity(orderItemDO.getQuantity())
                .salePrice(orderItemDO.getProductAmount())
                .purchasePrice(orderItemDO.getPurchasePrice().longValue())
                .rx(orderItemDO.getRx())
                .doctorId(orderItemDO.getDoctorId())
                .recomId(orderItemDO.getBusinessId())
                .medicineAttributeId(orderItemDO.getMedicineAttributeId())
                .build();
    }

    @Override
    public Integer getOrderTypeByOrderItemId(Long orderId) {
        if (Objects.isNull(orderId)) {
            return null;
        }
        OrderDO orderDO = baseMapper.selectById(orderId);
        if (Objects.isNull(orderDO)) {
            throw new BusinessException("订单不存在！");
        }
        return orderDO.getOrderType();
    }

    @Override
    public List<MedicationDealDTO> getInitMedicationWesternOrderListByDate(String startDate, String endDate) {
        List<MedicationDealDTO> medicationDealDTOList = baseMapper.getInitMedicationWesternOrderListByDate(startDate, endDate);
        if (CollectionUtil.isNotEmpty(medicationDealDTOList)) {
            for (MedicationDealDTO medicationDealDTO : medicationDealDTOList) {
                medicationDealDTO.setRecomType(PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode());
            }
        }
        return medicationDealDTOList;
    }

    @Override
    public List<PatientOrderVO> getOrderInfoByPatientIdAndOrderTime(List<Long> ucPatientIdList, Integer orderType, Date startDate, Date endDate) {
        if (CollectionUtils.isEmpty(ucPatientIdList)) {
            return Lists.newArrayList();
        }
        return baseMapper.getOrderInfoByPatientIdAndOrderTime(ucPatientIdList, orderType, startDate, endDate);
    }

    /**
     * 根据患者和医生ID获取最新订单时间
     *
     * @return
     */
    @Override
    public Date getNewestOrderTimeByUserId(Long ucPatientId, Long doctorId, Integer orderType) {
        return baseMapper.getNewestOrderTimeByUserId(ucPatientId, doctorId, orderType);
    }

    /**
     * 获取指定时间段内的医生患者处方ID信息
     *
     * @param startDate
     * @param endDate
     * @return
     */
    @Override
    public List<PatientOrderVO> getOrderInfoByOrderTime(Date startDate, Date endDate) {
        return baseMapper.getOrderInfoByOrderTime(startDate, endDate);
    }

    @Override
    public OrderDO getByOrderSn(String orderSn) {
        if (StrUtil.isEmpty(orderSn)) {
            return null;
        }
        LambdaQueryWrapper<OrderDO> queryWrapper = new LambdaQueryWrapper<OrderDO>()
                .eq(OrderDO::getOrderSn, orderSn)
                .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectOne(queryWrapper);
    }

    /**
     * 根据订单编号获取同层级所有子订单的 item 信息
     * <p/>如果传入的是父订单编号,返回所有子订单的item
     * <p/>如果传入的是子订单编号,则先找父订单,在获取父订单所有子订单的item
     *
     * @param orderSn
     * @author liuqiuyi
     * @date 2024/5/25 16:21
     */
    @Override
    public List<OrderItemDTO> getAllOrderItemBySubOrderSn(String orderSn) {
        // 1.查询订单
        OrderDO orderDO = findByOrderSn(orderSn);
        if (Objects.isNull(orderDO)) {
            log.warn("根据订单编号未获取到订单信息,订单编号为:{}", orderSn);
            return Lists.newArrayList();
        }
        // 2.根据父订单编号查询子订单信息
        String parentOrderSn = Objects.equals(OrderTypeEnum.PARENT_ORDER_TYPE.getCode(), orderDO.getOrderType()) ? orderDO.getOrderSn() : orderDO.getParentOrderSn();
        List<String> allSubOrderSnList = findSubOrdersByParentOrderSn(parentOrderSn).stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        // 3.查询 oms_order_item_prescription 信息,获取处方类型
        Map<String, Integer> orderBusinessIdTypeMap = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(Sets.newHashSet(allSubOrderSnList)).stream()
                .collect(Collectors.toMap(dto -> dto.getOrderSn() + dto.getBusinessId(), OrderItemPrescriptionDO::getBusinessType, (v1, v2) -> v1));
        // 4.查询 item 信息
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(allSubOrderSnList);
        // 5.组装返回值
        List<OrderItemDTO> resultList = Lists.newArrayListWithCapacity(orderItemDOList.size());
        orderItemDOList.forEach(orderItemDO -> {
            OrderItemDTO orderItemDTO = new OrderItemDTO();
            BeanUtils.copyProperties(orderItemDO, orderItemDTO);
            // 设置处方类型
            orderItemDTO.setBusinessType(orderBusinessIdTypeMap.get(orderItemDO.getOrderSn() + orderItemDO.getBusinessId()));
            resultList.add(orderItemDTO);
        });
        return resultList;
    }

    /**
     * 获取协定方待发货的订单数量
     *
     * @param agreementOrderReq
     * @return
     */
    @Override
    public List<AgreementDeliveryInfoVO> getAgreementDeliveryInfo(AgreementOrderReq agreementOrderReq) {
        log.info("invoke getAgreementDeliveryInfo,agreementOrderReq:{}", JSON.toJSONString(agreementOrderReq));
        List<AgreementDeliveryInfoVO> result = Lists.newArrayList();
        if (Objects.isNull(agreementOrderReq) || CollectionUtils.isEmpty(agreementOrderReq.getAgreementInfoList())) {
            return result;
        }
        List<AgreementOrderReq.AgreementInfo> agreementInfoList = agreementOrderReq.getAgreementInfoList();
        if (CollectionUtil.isNotEmpty(agreementInfoList)) {
            List<String> prescriptionSnList = agreementInfoList.stream().map(AgreementOrderReq.AgreementInfo::getPrescriptionSn).collect(Collectors.toList());
            //最近一月待发货数量
            List<AgreementSaleDTO> agreementSaleDTOS = baseMapper.getAgreementSale(prescriptionSnList, OrderStatusEnum.WAIT_DELIVER.getCode(), LocalDateUtil.localDateTimeToDate(LocalDateTime.now().minusMonths(1)));
            Map<String, List<MallPrescriptionDTO>> prescriptionDTOMap = prescriptionRemoteService.getChinesePrescription(agreementSaleDTOS.stream().map(AgreementSaleDTO::getBusinessId).collect(Collectors.toSet())).stream().collect(Collectors.groupingBy(MallPrescriptionDTO::getPrescriptionSn));
            for (AgreementOrderReq.AgreementInfo agreementInfo : agreementInfoList) {
                List<MallPrescriptionDTO> mallPrescriptionDTOList = prescriptionDTOMap.get(agreementInfo.getPrescriptionSn());
                Integer orderCount = CollectionUtil.isEmpty(mallPrescriptionDTOList) ? 0 : mallPrescriptionDTOList.stream().collect(Collectors.summingInt(MallPrescriptionDTO::getPostsNum));
                Integer waitMakeCount = orderCount % agreementInfo.getAgreementStartMakingQuantity();
                Map<String, String> predictDeliveryTimeMap = agreementPredictDeliveryConfig.getPredictDeliveryTime();
                String deliveryMsg = Objects.nonNull(predictDeliveryTimeMap.get(agreementInfo.getPrescriptionSn())) ? predictDeliveryTimeMap.get(agreementInfo.getPrescriptionSn()) : predictDeliveryTimeMap.get("default");
                AgreementDeliveryInfoVO deliveryInfoVO = AgreementDeliveryInfoVO.builder()
                        .prescriptionSn(agreementInfo.getPrescriptionSn())
                        .deliveryMsg(StrUtil.removeSuffix(deliveryMsg.replaceAll("~", "-"), "天"))
                        .agreementStartMakingQuantity(agreementInfo.getAgreementStartMakingQuantity())
                        .thisBatchOrderCount(waitMakeCount)
                        .sourceType(agreementInfo.getSourceType())
                        .build();
                result.add(deliveryInfoVO);
            }
        }
        return result;
    }

    @Override
    public List<AgreementDeliveryInfoVO> getOnlyDeliveryMsg(AgreementOrderReq agreementOrderReq) {
        List<AgreementDeliveryInfoVO> result = Lists.newArrayList();
        if (Objects.isNull(agreementOrderReq) || CollectionUtils.isEmpty(agreementOrderReq.getAgreementInfoList())) {
            return result;
        }
        List<AgreementOrderReq.AgreementInfo> agreementInfoList = agreementOrderReq.getAgreementInfoList();
        if (CollectionUtil.isNotEmpty(agreementInfoList)) {
            //最近一月待发货数量
            Map<String, String> predictDeliveryTimeMap = agreementPredictDeliveryConfig.getPredictDeliveryTime();
            for (AgreementOrderReq.AgreementInfo agreementInfo : agreementInfoList) {
                String deliveryMsg = Objects.nonNull(predictDeliveryTimeMap.get(agreementInfo.getPrescriptionSn())) ? predictDeliveryTimeMap.get(agreementInfo.getPrescriptionSn()) : predictDeliveryTimeMap.get("default");
                AgreementDeliveryInfoVO deliveryInfoVO = AgreementDeliveryInfoVO.builder()
                        .prescriptionSn(agreementInfo.getPrescriptionSn())
                        .deliveryMsg(StrUtil.removeSuffix(deliveryMsg.replaceAll("~", "-"), "天"))
                        .build();
                result.add(deliveryInfoVO);
            }
        }
        return result;
    }

    /**
     * 售后单退款成功时:处理订单政策明细(兼容:退货退款、退款不退货、退货不退款等情况)
     * 退款退货优先级: 没有政策 > 新特药政策 > 推荐处方政策
     *
     * @param event
     */
    @Override
    public void dealPostSaleItemPolicy(DealPostSaleItemPolicyMqEvent event) {
        List<OmsOrderSkuIncentivePolicyDO> allOmsOrderSkuIncentivePolicyDO = omsOrderSkuIncentivePolicyService.getByOrderSn(event.getOrderSn());
        //Map<Boolean, List<OmsOrderSkuIncentivePolicyDO>> omsOrderSkuIncentivePolicyDOMap = allOmsOrderSkuIncentivePolicyDO.stream().collect(Collectors.groupingBy(s -> s.getIncentivePolicyId() == 0));
        Map<Boolean, List<OmsOrderSkuIncentivePolicyDO>> omsOrderSkuIncentivePolicyDOMap = Maps.newHashMap();
        for (OmsOrderSkuIncentivePolicyDO policyDO : allOmsOrderSkuIncentivePolicyDO) {
            if (StrUtil.isEmpty(policyDO.getSaleFeeInfo())) {
                continue;
            }
            OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
            if (saleFeeInfo.getPolicyFee().compareTo(BigDecimal.ZERO) > 0) {
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyDOMap.getOrDefault(Boolean.FALSE, Lists.newArrayList());
                omsOrderSkuIncentivePolicyDOS.add(policyDO);
                omsOrderSkuIncentivePolicyDOMap.put(Boolean.FALSE, omsOrderSkuIncentivePolicyDOS);
            } else {
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyDOMap.getOrDefault(Boolean.TRUE, Lists.newArrayList());
                omsOrderSkuIncentivePolicyDOS.add(policyDO);
                omsOrderSkuIncentivePolicyDOMap.put(Boolean.TRUE, omsOrderSkuIncentivePolicyDOS);
            }
        }
        List<OmsOrderSkuIncentivePolicyDO> updatePolicyDOList = Lists.newArrayList();
        dealPostSaleItemPolicy(event, updatePolicyDOList, omsOrderSkuIncentivePolicyDOMap);
        // 处理售后埋点
        if (CollectionUtil.isEmpty(updatePolicyDOList)) {
            log.info("【售后单退款成功】---处理售后退款埋点结束，未更新售后政策明细");
            return;
        }
        List<OmsOrderSkuIncentivePolicyDO> filterReturnPrice = updatePolicyDOList.stream().filter(item -> item.getReturnPrice() > 0).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(filterReturnPrice)) {
            log.info("【售后单退款成功】---处理售后退款埋点结束，过滤后没有有效的退款数据");
            return;
        }
        PostsaleEventTraceRequest request = new PostsaleEventTraceRequest();
        request.setPostsaleId(event.getPostsaleId())
                .setAllOmsOrderSkuIncentivePolicyDO(JSONArray.toJSONString(allOmsOrderSkuIncentivePolicyDO))
                .setUpdateOmsOrderSkuIncentivePolicyDO(JSONArray.toJSONString(updatePolicyDOList));
        log.info("【售后单退款成功】---处理售后退款埋点开始：{}", request);
        ResultVO<Boolean> booleanResultVO = postsaleManageFacade.postsaleEventTrace(request);
        log.info("【售后单退款成功】---处理售后退款埋点结束 request:{}, 结果：{}", request, JSON.toJSONString(booleanResultVO));
        AssertUtils.notTrue(!booleanResultVO.isSuccess() || !booleanResultVO.getData(), booleanResultVO.getMsg());
    }

    private void dealPostSaleItemPolicy(DealPostSaleItemPolicyMqEvent event, List<OmsOrderSkuIncentivePolicyDO> updatePolicyDOList, Map<Boolean, List<OmsOrderSkuIncentivePolicyDO>> omsOrderSkuIncentivePolicyDOMap) {
        OrderDO orderDO = this.findByOrderSn(event.getOrderSn());
        if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyDOMap)) {
            log.warn("omsOrderSkuIncentivePolicyDOMap is null");
            return;
        }
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyDOMap.getOrDefault(Boolean.FALSE, Lists.newArrayList());
        List<OmsOrderSkuIncentivePolicyDO> noPloicyOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyDOMap.getOrDefault(Boolean.TRUE, Lists.newArrayList());
        Map<Integer, List<OmsOrderSkuIncentivePolicyDO>> skuIncentivePolicyDOMap = omsOrderSkuIncentivePolicyDOS.stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getBusinessType));
//        Map<Integer, List<OmsOrderSkuIncentivePolicyDO>> skuIncentiveNoPolicyDOMap = noPloicyOrderSkuIncentivePolicyDOS.stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getBusinessType));
        if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
            //协定方订单
            List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = skuIncentivePolicyDOMap.get(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
            if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyDOList)) {
                log.warn("omsOrderSkuIncentivePolicyDOList is null");
                return;
            }
            OmsOrderSkuIncentivePolicyDO policyDO = omsOrderSkuIncentivePolicyDOList.iterator().next();
            policyDO.setReturnQuantity(policyDO.getQuantity().intValue());
            policyDO.setReturnPrice(event.getProductReturnPrice());
            updatePolicyDOList.add(policyDO);
        } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) || OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
            //西药订单+健康辅助方订单
            List<DealPostSaleItemPolicyMqEvent.PostSaleItemVO> postSaleItemVOList = event.getPostSaleItemVOList();
            if (CollectionUtil.isEmpty(postSaleItemVOList)) {
                log.warn("postSaleItemVOList is null");
                return;
            }
            /**
             * 先判断并过滤调订单没有政策的商品
             */
            if (CollectionUtil.isNotEmpty(noPloicyOrderSkuIncentivePolicyDOS)) {
                Map<String, List<OmsOrderSkuIncentivePolicyDO>> policyDOMap = noPloicyOrderSkuIncentivePolicyDOS.stream().sorted(Comparator.comparing(OmsOrderSkuIncentivePolicyDO::getId)).collect(Collectors.groupingBy(s -> s.getSkuCode() + StrUtil.COLON + s.getBusinessId()));
                for (DealPostSaleItemPolicyMqEvent.PostSaleItemVO postSaleItemVO : postSaleItemVOList) {
                    List<OmsOrderSkuIncentivePolicyDO> policyDOList = policyDOMap.get(postSaleItemVO.getSkuCode() + StrUtil.COLON + postSaleItemVO.getBusinessId());
                    if (CollectionUtil.isEmpty(policyDOList)) {
                        continue;
                    }
                    for (OmsOrderSkuIncentivePolicyDO policyDO : policyDOList) {
                        //按照售后商品数量进行匹配 + 按照售后商品退款金额进行匹配
                        if (policyDO.getSkuNum() >= postSaleItemVO.getQuantity() && policyDO.getPayAmount() >= postSaleItemVO.getReturnPrice()) {
                            //完全匹配
                            policyDO.setReturnPrice(postSaleItemVO.getReturnPrice());
                            policyDO.setReturnQuantity(postSaleItemVO.getQuantity());
                            updatePolicyDOList.add(policyDO);
                            postSaleItemVO.setQuantity(0);
                            postSaleItemVO.setReturnPrice(0);
                            break;
                        } else {
                            policyDO.setReturnPrice(postSaleItemVO.getReturnPrice() >= policyDO.getPayAmount() ? policyDO.getPayAmount() : postSaleItemVO.getReturnPrice());
                            policyDO.setReturnQuantity(postSaleItemVO.getQuantity() >= policyDO.getSkuNum() ? policyDO.getSkuNum() : postSaleItemVO.getQuantity());
                            postSaleItemVO.setQuantity(postSaleItemVO.getQuantity() >= policyDO.getSkuNum() ? postSaleItemVO.getQuantity() - policyDO.getSkuNum() : postSaleItemVO.getQuantity());
                            postSaleItemVO.setReturnPrice(postSaleItemVO.getReturnPrice() >= policyDO.getPayAmount() ? postSaleItemVO.getReturnPrice() - policyDO.getPayAmount() : postSaleItemVO.getReturnPrice());
                        }
                        updatePolicyDOList.add(policyDO);
                    }
                }
            }
            Map<Integer, List<OmsOrderSkuIncentivePolicyDO>> sourceTypePolicyDOMap = omsOrderSkuIncentivePolicyDOS.stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getSourceType));
            if (CollectionUtil.isNotEmpty(sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue()))) {
                /**
                 * <西药/健康服务方>订单存在 <套餐政策> -->此时该订单不会同时存在包含该sku的 推荐处方(政策)/单药品(政策)/单药品(无政策) 和包含该商品的其他活动套餐
                 */
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue());
                Map<String, OmsOrderSkuIncentivePolicyDO> policyDOMap = omsOrderSkuIncentivePolicyDOList.stream().collect(Collectors.toMap(s -> s.getSkuCode() + StrUtil.COLON + s.getSerialNumber(), Function.identity()));
                for (DealPostSaleItemPolicyMqEvent.PostSaleItemVO postSaleItemVO : postSaleItemVOList) {
                    if (postSaleItemVO.getQuantity() == 0 && postSaleItemVO.getReturnPrice() == 0) {
                        continue;
                    }
                    OmsOrderSkuIncentivePolicyDO policyDO = policyDOMap.get(postSaleItemVO.getSkuCode() + StrUtil.COLON + postSaleItemVO.getBusinessSn());
                    if (Objects.nonNull(policyDO)) {
                        policyDO.setReturnQuantity(postSaleItemVO.getQuantity().intValue());
                        policyDO.setReturnPrice(postSaleItemVO.getReturnPrice());
                        updatePolicyDOList.add(policyDO);
                        postSaleItemVO.setQuantity(0);
                        postSaleItemVO.setReturnPrice(0);
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()))) {
                /**
                 * <西药>订单存在 <单药品政策>,此时该sku可能存在于 推荐处方(政策)/单药品(政策)
                 * 根据退款退货优先级,先把该<单药品政策>进行退款
                 */
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue());
                Map<String, OmsOrderSkuIncentivePolicyDO> policyDOMap = omsOrderSkuIncentivePolicyDOList.stream().collect(Collectors.toMap(s -> s.getSkuCode() + StrUtil.COLON + s.getSerialNumber(), Function.identity()));
                for (DealPostSaleItemPolicyMqEvent.PostSaleItemVO postSaleItemVO : postSaleItemVOList) {
                    OmsOrderSkuIncentivePolicyDO policyDO = policyDOMap.get(postSaleItemVO.getSkuCode() + StrUtil.COLON + postSaleItemVO.getBusinessSn());
                    if (Objects.nonNull(policyDO)) {
                        Integer policyDOQuantity = policyDO.getSkuNum();
                        Integer returnQuantity = postSaleItemVO.getQuantity().intValue();
                        //按照售后商品数量进行匹配 + 按照售后商品退款金额进行匹配
                        if (policyDOQuantity >= returnQuantity && policyDO.getPayAmount() >= postSaleItemVO.getReturnPrice()) {
                            policyDO.setReturnQuantity(returnQuantity);
                            policyDO.setReturnPrice(postSaleItemVO.getReturnPrice());
                            postSaleItemVO.setReturnPrice(0);
                            postSaleItemVO.setQuantity(0);
                        } else {
                            policyDO.setReturnQuantity(policyDOQuantity >= returnQuantity ? returnQuantity : policyDOQuantity);
                            policyDO.setReturnPrice(policyDO.getPayAmount() >= postSaleItemVO.getReturnPrice() ? postSaleItemVO.getReturnPrice() : policyDO.getPayAmount());
                            postSaleItemVO.setQuantity(policyDOQuantity >= returnQuantity ? 0 : returnQuantity - policyDOQuantity);
                            postSaleItemVO.setReturnPrice(policyDO.getPayAmount() >= postSaleItemVO.getReturnPrice() ? 0 : postSaleItemVO.getReturnPrice() - policyDO.getPayAmount());
                        }
                        updatePolicyDOList.add(policyDO);
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()))) {
                /**
                 * <健康服务方>订单存在 <健康单药品政策>,此时该sku只有一种情况: 健康用品(政策),则直接将其退款即可
                 */
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue());
                Map<String, OmsOrderSkuIncentivePolicyDO> policyDOMap = omsOrderSkuIncentivePolicyDOList.stream().collect(Collectors.toMap(s -> s.getSkuCode() + StrUtil.COLON + s.getSerialNumber(), Function.identity()));
                for (DealPostSaleItemPolicyMqEvent.PostSaleItemVO postSaleItemVO : postSaleItemVOList) {
                    if (postSaleItemVO.getQuantity() == 0 && postSaleItemVO.getReturnPrice() == 0) {
                        continue;
                    }
                    OmsOrderSkuIncentivePolicyDO policyDO = policyDOMap.get(postSaleItemVO.getSkuCode() + StrUtil.COLON + postSaleItemVO.getBusinessSn());
                    if (Objects.nonNull(policyDO)) {
                        policyDO.setReturnQuantity(postSaleItemVO.getQuantity().intValue());
                        policyDO.setReturnPrice(postSaleItemVO.getReturnPrice());
                        updatePolicyDOList.add(policyDO);
                        postSaleItemVO.setQuantity(0);
                        postSaleItemVO.setReturnPrice(0);
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()))) {
                /**
                 * <西药>订单存在 <推荐药品政策>, 此时可能存在 推荐处方(政策) + 单药品(政策)/单药品(无政策)
                 * 上面已经完成了 单药品(无政策)、单药品/健康药品(政策)、活动套餐(政策)的匹配过滤
                 */
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = sourceTypePolicyDOMap.get(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()).stream().sorted(Comparator.comparing(OmsOrderSkuIncentivePolicyDO::getId)).collect(Collectors.toList());
                Map<String, List<OmsOrderSkuIncentivePolicyDO>> policyDOMap = omsOrderSkuIncentivePolicyDOList.stream().collect(Collectors.groupingBy(s -> s.getSkuCode() + StrUtil.COLON + s.getSerialNumber()));
                for (DealPostSaleItemPolicyMqEvent.PostSaleItemVO postSaleItemVO : postSaleItemVOList) {
                    List<OmsOrderSkuIncentivePolicyDO> policyDOS = policyDOMap.get(postSaleItemVO.getSkuCode() + StrUtil.COLON + postSaleItemVO.getBusinessSn());
                    if (CollectionUtil.isNotEmpty(policyDOS)) {
                        for (OmsOrderSkuIncentivePolicyDO policyDO : policyDOS) {
                            Integer policyDOQuantity = policyDO.getSkuNum();
                            Integer returnQuantity = postSaleItemVO.getQuantity().intValue();
                            //按照售后商品数量进行匹配 + 按照售后商品退款金额进行匹配
                            if (policyDOQuantity >= returnQuantity && policyDO.getPayAmount() >= postSaleItemVO.getReturnPrice()) {
                                policyDO.setReturnQuantity(returnQuantity);
                                policyDO.setReturnPrice(postSaleItemVO.getReturnPrice());
                                updatePolicyDOList.add(policyDO);
                                postSaleItemVO.setQuantity(0);
                                postSaleItemVO.setReturnPrice(0);
                                break;
                            } else {
                                policyDO.setReturnQuantity(policyDOQuantity >= returnQuantity ? returnQuantity : policyDOQuantity);
                                policyDO.setReturnPrice(policyDO.getPayAmount() >= postSaleItemVO.getReturnPrice() ? postSaleItemVO.getReturnPrice() : policyDO.getPayAmount());
                                postSaleItemVO.setQuantity(policyDOQuantity >= returnQuantity ? 0 : returnQuantity - policyDOQuantity);
                                postSaleItemVO.setReturnPrice(policyDO.getPayAmount() >= postSaleItemVO.getReturnPrice() ? 0 : postSaleItemVO.getReturnPrice() - policyDO.getPayAmount());
                            }
                            updatePolicyDOList.add(policyDO);
                        }
                    }
                }
            }
        } else if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
            //中药订单
            List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = skuIncentivePolicyDOMap.get(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode());
            if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyDOList)) {
                log.warn("omsOrderSkuIncentivePolicyDOList is null");
                return;
            }
            List<DealPostSaleItemPolicyMqEvent.PostSaleItemVO> postSaleItemVOList = event.getPostSaleItemVOList();
            Map<String, DealPostSaleItemPolicyMqEvent.PostSaleItemVO> postsaleMap = postSaleItemVOList.stream().collect(Collectors.toMap(o -> o.getBusinessId() + StrUtil.UNDERLINE + o.getBusinessSn() + StrUtil.UNDERLINE + o.getSkuCode(), hvo -> hvo, (k1, k2) -> k1));
            omsOrderSkuIncentivePolicyDOList.forEach(o -> {
                DealPostSaleItemPolicyMqEvent.PostSaleItemVO hvo = postsaleMap.get(o.getBusinessId() + StrUtil.UNDERLINE + o.getSerialNumber() + StrUtil.UNDERLINE + o.getSkuCode());
                if (hvo != null) {
                    o.setReturnPrice(hvo.getReturnPrice());
                    o.setReturnQuantity(hvo.getQuantity());
                    updatePolicyDOList.add(o);
                }
            });
        }
        if (CollectionUtil.isNotEmpty(updatePolicyDOList)) {
            for (OmsOrderSkuIncentivePolicyDO policyDO : updatePolicyDOList) {
                dealPostSaleInfo(policyDO);
                if (Objects.nonNull(event.getRefundTime())) {
                    policyDO.setReturnCreateTime(event.getRefundTime());
                }
                policyDO.setChangedBy(event.getUserId());
                policyDO.setChangedAt(LocalDateTime.now());
            }
            omsOrderSkuIncentivePolicyService.updateBatchById(updatePolicyDOList);
            orderInfoMongoDAO.updateOrderSkuPolicyDO(updatePolicyDOList);
        }
        log.info("更新的商品政策信息:updatePolicyDOList:{}", JSON.toJSONString(updatePolicyDOList));
    }

    /**
     * 售后政策信息处理
     *
     * @param policyDO
     */
    private void dealPostSaleInfo(OmsOrderSkuIncentivePolicyDO policyDO) {
        if (policyDO.getReturnPrice() == 0) {
            return;
        }
        if (StrUtil.isEmpty(policyDO.getSaleFeeInfo())) {
            OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = OrderPrescriptionDetailVO.SaleFeeInfo.builder()
                    .medicineFee(BigDecimal.valueOf(policyDO.getPayAmount()))
                    .policyFee(BigDecimal.ZERO)
                    .serviceRoundOffFee(BigDecimal.ZERO)
                    .doctorSelfSetFee(BigDecimal.ZERO)
                    .policyPreferentialFee(BigDecimal.ZERO)
                    .build();
            policyDO.setSaleFeeInfo(JSON.toJSONString(saleFeeInfo));
            PostSaleInfoDTO postSaleInfoDTO = PostSaleInfoDTO.builder()
                    .medicineFee(BigDecimal.valueOf(policyDO.getReturnPrice()))
                    .policyFee(BigDecimal.ZERO)
                    .serviceRoundOffFee(BigDecimal.ZERO)
                    .doctorSelfSetFee(BigDecimal.ZERO)
                    .propertyFee(saleFeeInfo.getPropertyFee())
                    .policyPreferentialFee(BigDecimal.ZERO)
                    .build();
            policyDO.setReturnSaleFeeInfo(JSON.toJSONString(postSaleInfoDTO));
        } else {
            OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
            BigDecimal totalPrice = saleFeeInfo.getMedicineFee().add(saleFeeInfo.getPolicyFee()).add(saleFeeInfo.getDoctorSelfSetFee());
            PostSaleInfoDTO postSaleInfoDTO = null;
            if (totalPrice.compareTo(BigDecimal.valueOf(policyDO.getReturnPrice())) == 0) {
                postSaleInfoDTO = PostSaleInfoDTO.builder()
                        .medicineFee(saleFeeInfo.getMedicineFee())
                        .policyFee(saleFeeInfo.getPolicyFee())
                        .serviceRoundOffFee(saleFeeInfo.getServiceRoundOffFee())
                        .doctorSelfSetFee(saleFeeInfo.getDoctorSelfSetFee())
                        .propertyFee(saleFeeInfo.getPropertyFee())
                        .policyPreferentialFee(saleFeeInfo.getPolicyPreferentialFee())
                        .recommendPackageQuantity(saleFeeInfo.getRecommendPackageQuantity())
                        .build();
            } else {
                postSaleInfoDTO = PostSaleInfoDTO.builder()
                        .medicineFee(saleFeeInfo.getMedicineFee().divide(totalPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(policyDO.getReturnPrice())).setScale(0, RoundingMode.HALF_DOWN))
                        .policyFee(saleFeeInfo.getPolicyFee().divide(totalPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(policyDO.getReturnPrice())).setScale(0, RoundingMode.HALF_DOWN))
                        .serviceRoundOffFee(saleFeeInfo.getServiceRoundOffFee().divide(totalPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(policyDO.getReturnPrice())).setScale(0, RoundingMode.HALF_DOWN))
                        .doctorSelfSetFee(saleFeeInfo.getDoctorSelfSetFee().divide(totalPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(policyDO.getReturnPrice())).setScale(0, RoundingMode.HALF_DOWN))
                        .propertyFee(saleFeeInfo.getPropertyFee())
                        .build();
                if (Objects.nonNull(saleFeeInfo.getRecommendPackageQuantity()) && saleFeeInfo.getRecommendPackageQuantity().compareTo(BigDecimal.ZERO) >= 0) {
                    postSaleInfoDTO.setRecommendPackageQuantity((postSaleInfoDTO.getMedicineFee().divide(saleFeeInfo.getMedicineFee(), 4, RoundingMode.HALF_UP)).multiply(saleFeeInfo.getRecommendPackageQuantity()).setScale(4, RoundingMode.HALF_UP));
                }
                if (postSaleInfoDTO.getDoctorSelfSetFee().compareTo(BigDecimal.ZERO) > 0) {
                    postSaleInfoDTO.setDoctorSelfSetFee(BigDecimal.valueOf(policyDO.getReturnPrice()).subtract(postSaleInfoDTO.getMedicineFee()).subtract(postSaleInfoDTO.getPolicyFee()));
                } else if (postSaleInfoDTO.getPolicyFee().compareTo(BigDecimal.ZERO) > 0) {
                    postSaleInfoDTO.setPolicyFee(BigDecimal.valueOf(policyDO.getReturnPrice()).subtract(postSaleInfoDTO.getMedicineFee()).subtract(postSaleInfoDTO.getDoctorSelfSetFee()));
                }
                postSaleInfoDTO.setPropertyFee(BigDecimal.valueOf(policyDO.getReturnPrice()).divide(totalPrice, 4, RoundingMode.HALF_UP).multiply(postSaleInfoDTO.getPropertyFee()).setScale(0, RoundingMode.HALF_UP));
                postSaleInfoDTO.setPolicyPreferentialFee(postSaleInfoDTO.getServiceRoundOffFee());
            }
            policyDO.setReturnSaleFeeInfo(JSON.toJSONString(postSaleInfoDTO));
        }
    }

    @Override
    public List<OrderStatusVO> listOrderInfoByRecomSn(Set<String> recomSnList) {
        // 1.查询订单详情
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOS = orderItemPrescriptionService.listByBusinessSnList(recomSnList);
        if (CollectionUtil.isEmpty(orderItemPrescriptionDOS)) {
            log.info("未获取到订单详细信息，请求的参数为：{}", JSONUtil.toJsonStr(recomSnList));
            return Lists.newArrayList();
        }
        // 2.查询订单详情
        Map<String, List<OrderItemPrescriptionDO>> orderSnItemListMap = orderItemPrescriptionDOS.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn));
        Map<String, OrderDO> orderSnOrderDoMap = findByOrderSnList(Lists.newArrayList(orderSnItemListMap.keySet())).stream().collect(Collectors.toMap(OrderDO::getOrderSn, dto -> dto, (v1, v2) -> v1));
        // 3.组装返回值
        List<OrderStatusVO> orderStatusVOList = Lists.newArrayListWithCapacity(orderSnOrderDoMap.size());
        orderSnOrderDoMap.forEach((orderSn, orderDO) -> {
            List<String> businessSnList = orderSnItemListMap.getOrDefault(orderSn, Lists.newArrayList()).stream().map(OrderItemPrescriptionDO::getBusinessSn).distinct().collect(Collectors.toList());
            OrderStatusVO orderStatusVO = OrderStatusVO.builder()
                    .orderId(orderDO.getId())
                    .orderSn(orderDO.getOrderSn())
                    .businessSnList(businessSnList)
                    .status(orderDO.getOrderStatus())
                    .subStatus(orderDO.getOrderSubStatus())
                    .createdAt(Date.from(orderDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                    .paymentAt(Date.from(orderDO.getPaymentTime().atZone(ZoneId.systemDefault()).toInstant()))
                    .build();
            orderStatusVOList.add(orderStatusVO);
        });
        return orderStatusVOList;
    }

    @Override
    public void compensationPolicyByRequest(CompensationPolicyRequest request) {
        int totalCount = 0;    // 总任务数
        int processedCount = 0; // 已处理任务数

        if (CollectionUtil.isNotEmpty(request.getOrderSns())) {
            log.info("开始进行子订单补偿 request：{}", request);
            List<String> orderSns = request.getOrderSns();
            totalCount = orderSns.size();

            for (String orderSn : orderSns) {
                OrderDO orderDO = this.findByOrderSn(orderSn);
                eventTraceSDK.preSaveBusinessEventRecord(new OrderBuyEvent(), new OrderBuyEventRecordFactory(orderSn, Collections.singletonList(orderDO), omsOrderSkuIncentivePolicyService, orderItemService, eventUserProperties, adAssistantFeignClient, userRemotePlusService, incentiveBusinessRemoteApiPlus, calculateService, request.isJustRecommend(), financeRemoteApiPlus, recommendRemotePlus));

                processedCount++;
                if (processedCount % logBatchSize == 0 || processedCount == totalCount) {
                    log.info("补偿进度: {}/{} 条已完成", processedCount, totalCount);
                }
            }
        } else if (CollectionUtil.isNotEmpty(request.getParentOrderSns())) {
            log.info("开始进行父订单补偿 request：{}", request);
            List<String> parentOrderSns = request.getParentOrderSns();
            totalCount = parentOrderSns.size();

            for (String parentOrderSn : parentOrderSns) {
                List<OrderDO> orderDOS = this.findSubOrdersByParentOrderSn(parentOrderSn);
                eventTraceSDK.preSaveBusinessEventRecord(new OrderBuyEvent(), new OrderBuyEventRecordFactory(parentOrderSn, orderDOS, omsOrderSkuIncentivePolicyService, orderItemService, eventUserProperties, adAssistantFeignClient, userRemotePlusService, incentiveBusinessRemoteApiPlus, calculateService, request.isJustRecommend(), financeRemoteApiPlus,recommendRemotePlus));

                processedCount++;
                if (processedCount % logBatchSize == 0 || processedCount == totalCount) {
                    log.info("补偿进度: {}/{} 条已完成", processedCount, totalCount);
                }
            }
        } else if (StrUtil.isNotEmpty(request.getStartTime()) && StrUtil.isNotEmpty(request.getEndTime())) {
            log.info("开始进行时间范围补偿 request：{}", request);
            List<OrderDO> orderSns = baseMapper.selectList(new LambdaQueryWrapper<OrderDO>()
                    .ne(OrderDO::getPayStatus, PayStatusEnum.NOT_PAID.getCode())
                    .eq(request.getOrderType() != null, OrderDO::getOrderType, request.getOrderType())
                    .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .ge(OrderDO::getPaymentTime, request.getStartTime())
                    .le(OrderDO::getPaymentTime, request.getEndTime()));
            Map<String, List<OrderDO>> parentOrderSnMap = orderSns.stream().collect(Collectors.groupingBy(OrderDO::getParentOrderSn));
            totalCount = parentOrderSnMap.size();

            for (Map.Entry<String, List<OrderDO>> entry : parentOrderSnMap.entrySet()) {
                String parentOrderSn = entry.getKey();
                List<OrderDO> orderDOList = entry.getValue();

                eventTraceSDK.preSaveBusinessEventRecord(new OrderBuyEvent(), new OrderBuyEventRecordFactory(parentOrderSn, orderDOList, omsOrderSkuIncentivePolicyService, orderItemService, eventUserProperties, adAssistantFeignClient, userRemotePlusService, incentiveBusinessRemoteApiPlus, calculateService, request.isJustRecommend(), financeRemoteApiPlus,recommendRemotePlus));

                processedCount++;
                if (processedCount % logBatchSize == 0 || processedCount == totalCount) {
                    log.info("补偿进度: {}/{} 条已完成", processedCount, totalCount);
                }
            }
        } else {
            throw new BusinessException("参数有误");
        }

        log.info("补偿任务完成，共处理 {} 条记录", totalCount);
    }

    @Override
    public void compensationPolicyOrderRelation(CompensationPolicyRequest request) {

        // 得到需要处理的数据
        log.info("开始补偿订单政策关联值 并触发埋点结算 request：{}", request);
        List<OrderDO> subOrderDOList = getToHandleOrderDOS(request);
        if (CollectionUtil.isEmpty(subOrderDOList)) {
            log.info("未查询到需要处理的订单, 直接结束");
            return;
        }

        List<String> orderSns = subOrderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        log.info("开始处理订单政策关联值, 待处理数量 orderSns.size={}, 待处理订单={}", orderSns.size(), orderSns);
        // 开始处理  policy_value_info 字段的补偿
        // 先查询关联的表 oms_order_sku_incentive_policy
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList = omsOrderSkuIncentivePolicyService.getByOrderSns(orderSns, null);

        if (request.getOverwrite() == 0) {
            // 如果不是覆盖模式，则只处理未处理的订单
            List<String> notHandleOrderSns = omsOrderSkuIncentivePolicyList.stream().filter(i -> StrUtil.isNotEmpty(i.getPolicyValueInfo()))
                    .map(OmsOrderSkuIncentivePolicyDO::getOrderSn).collect(Collectors.toList());
            omsOrderSkuIncentivePolicyList = omsOrderSkuIncentivePolicyList.stream().filter(i -> StrUtil.isEmpty(i.getPolicyValueInfo())).collect(Collectors.toList());
            log.info("不是覆盖模式 policy_value_info有值, 政策值不处理订单数量={}, 最终处理的订单数量={}, 未处理订单详情={}", notHandleOrderSns.size(), omsOrderSkuIncentivePolicyList.size(), notHandleOrderSns);
        }
        if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyList)) {
            log.info("筛选后未查询到需要处理的订单政策, 直接结束");
            return;
        }

        // 开始处理更新 oms_order_sku_incentive_policy 表 的 policy_value_info 字段
        doUpdatePolicyValueInfo(omsOrderSkuIncentivePolicyList, request.getPolicyUpdateFlag());

        // 处理补偿埋点结算
        doTriggerSettlement(request, orderSns, omsOrderSkuIncentivePolicyList);

    }

    private void doTriggerSettlement(CompensationPolicyRequest request, List<String> orderSns, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList) {

        if (request.getTriggerSettlement() == 0) {
            log.info("未开启补偿埋点结算, 直接结束 triggerSettlement=0");
            return;
        }

        log.info("开始处理补偿埋点结算, omsOrderSkuIncentivePolicyList.size={}", omsOrderSkuIncentivePolicyList.size());
        CompensationPolicyRequest compensationPolicyRequest = new CompensationPolicyRequest();
        compensationPolicyRequest.setOrderSns(orderSns);
        compensationPolicyByRequest(compensationPolicyRequest);
        log.info("处理补偿埋点结算完成, omsOrderSkuIncentivePolicyList.size={}", omsOrderSkuIncentivePolicyList.size());

    }

    private void doUpdatePolicyValueInfo(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, Integer policyUpdateFlag) {
        log.info("开始更新 oms_order_sku_incentive_policy 表的 policy_value_info 字段, omsOrderSkuIncentivePolicyList.size={}", omsOrderSkuIncentivePolicyList.size());

        Map<String, Pair<String, String>> policyMap = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        for (OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO : omsOrderSkuIncentivePolicyList) {
            String key = omsOrderSkuIncentivePolicyDO.getBusinessId() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getSourceType() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getSkuCode();
            if (policyMap.get(key) == null) {
                List<MallPrescriptionReq> mallPrescriptionReqList = Lists.newArrayList();
                mallPrescriptionReqList.add(MallPrescriptionReq.builder().prescriptionType(omsOrderSkuIncentivePolicyDO.getBusinessType()).prescriptionIdList(Collections.singletonList(omsOrderSkuIncentivePolicyDO.getBusinessId())).build());
                log.info("PrescriptionRemotePlusService getPrescriptionDetailInfo getPrescriptionDetailInfo mallPrescriptionReqList:{}", JSON.toJSONString(mallPrescriptionReqList));
                MallPrescriptionResponse prescriptionDetailInfo = prescriptionRemoteService.getPrescriptionDetailInfoV2(mallPrescriptionReqList);
                if (prescriptionDetailInfo != null) {
                    for (MallPrescriptionInfoVO prescriptionInfo : prescriptionDetailInfo.getMallPrescriptionInfoVOList()) {
                        for (MallPrescriptionInfoVO.PrescriptionDetailVO prescriptionDetail : prescriptionInfo.getPrescriptionDetailVOList()) {
                            for (MallPrescriptionInfoVO.MedicineDetailVO medicineDetail : prescriptionDetail.getMedicineDetailVOList()) {
                                policyMap.put(prescriptionInfo.getPrescriptionId() + StrUtil.UNDERLINE + prescriptionDetail.getPrescriptionBusinessType() + StrUtil.UNDERLINE + Optional.ofNullable(medicineDetail.getSkuCode()).orElse(prescriptionDetail.getBusinessCode()), Pair.of(Optional.ofNullable(medicineDetail.getPolicyValueInfo()).orElse(prescriptionDetail.getPolicyValueInfo()), Optional.ofNullable(medicineDetail.getPolicyExtendInfo()).orElse(prescriptionDetail.getPolicyExtendInfo())));
                            }
                        }
                    }
                }
                omsOrderSkuIncentivePolicyDO.setPolicyValueInfo(policyMap.get(key).getLeft());
                omsOrderSkuIncentivePolicyDO.setPolicyExtendInfo(policyMap.get(key).getRight());
            } else {
                omsOrderSkuIncentivePolicyDO.setPolicyValueInfo(policyMap.get(key).getLeft());
                omsOrderSkuIncentivePolicyDO.setPolicyExtendInfo(policyMap.get(key).getRight());
            }
            omsOrderSkuIncentivePolicyDO.setChangedAt(now);
        }
        if (YesNoEnum.isYes(policyUpdateFlag)) {
            omsOrderSkuIncentivePolicyService.updateBatchById(omsOrderSkuIncentivePolicyList);
            log.info("更新 oms_order_sku_incentive_policy 表的 policy_value_info 字段完成, omsOrderSkuIncentivePolicyList.size={}", omsOrderSkuIncentivePolicyList.size());
        }

    }

    private List<OrderDO> getToHandleOrderDOS(CompensationPolicyRequest request) {
        List<OrderDO> orderDOS;
        if (CollectionUtil.isNotEmpty(request.getOrderSns())) {
            orderDOS = this.findByOrderSnList(request.getOrderSns());
        } else if (CollectionUtil.isNotEmpty(request.getParentOrderSns())) {
            orderDOS = this.findSubOrdersByParentOrderSns(request.getParentOrderSns());
        } else if (StrUtil.isNotEmpty(request.getStartTime()) && StrUtil.isNotEmpty(request.getEndTime())) {
            log.info("开始进行时间范围补偿 request：{}", request);
            orderDOS = baseMapper.selectList(new LambdaQueryWrapper<OrderDO>()
                    .ne(OrderDO::getPayStatus, PayStatusEnum.NOT_PAID.getCode())
                    .eq(request.getOrderType() != null, OrderDO::getOrderType, request.getOrderType())
                    .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .ge(OrderDO::getPaymentTime, request.getStartTime())
                    .le(OrderDO::getPaymentTime, request.getEndTime()));
        } else {
            throw new BusinessException("参数有误");
        }
        return orderDOS;
    }

    @Override
    public SettlementDataResponse getSettlementData(SettlementDataRequest request) {
        // 查询订单政策表数据  oms_order_sku_incentive_policy
        SettlementDataResponse response = new SettlementDataResponse().setOrderSettlement(request.getOrderSettlement())
                .setPostSaleSettlement(request.getPostSaleSettlement()).setOrderSkuIncentivePolicyOrderSnList(Lists.newArrayList())
                .setOrderSkuIncentivePolicyPostsaleOrderSnList(Lists.newArrayList());
        if (request.getOrderSettlement() == 0 && request.getPostSaleSettlement() == 0) {
            // 不需要查询订单政策表数据直接return
            return response;
        }
        // 查询订单政策表数据
        List<OmsOrderSkuIncentivePolicyDO> list = omsOrderSkuIncentivePolicyService.list(Wrappers.<OmsOrderSkuIncentivePolicyDO>lambdaQuery()
                .eq(OmsOrderSkuIncentivePolicyDO::getDelFlag, com.drstrong.health.common.enums.DelFlagEnum.NO.getValue())
                .in(CollectionUtil.isNotEmpty(request.getOrderSnList()), OmsOrderSkuIncentivePolicyDO::getOrderSn, request.getOrderSnList())
                .ne(OmsOrderSkuIncentivePolicyDO::getIncentivePolicyId, 0L)
                .ge(request.getStartTime() != null, OmsOrderSkuIncentivePolicyDO::getCreatedAt, request.getStartTime())
                .le(request.getEndTime() != null, OmsOrderSkuIncentivePolicyDO::getCreatedAt, request.getEndTime())
        );

        if (request.getOrderSettlement() > 0) {
            // 订单政策
            if (CollectionUtil.isNotEmpty(list)) {
                List<String> orderSnList = list.stream().map(OmsOrderSkuIncentivePolicyDO::getOrderSn).distinct().collect(Collectors.toList());
                response.setOrderSkuIncentivePolicyOrderSnList(orderSnList);
            }
        }
        if (request.getPostSaleSettlement() > 0) {
            // 售后政策
            if (CollectionUtil.isNotEmpty(list)) {
                // 过滤出returnPrice > 0 的数据
                list = list.stream().filter(omsOrderSkuIncentivePolicyDO -> omsOrderSkuIncentivePolicyDO.getReturnPrice() > 0).collect(Collectors.toList());
                List<String> orderSnList = list.stream().map(OmsOrderSkuIncentivePolicyDO::getOrderSn).distinct().collect(Collectors.toList());
                response.setOrderSkuIncentivePolicyPostsaleOrderSnList(orderSnList);
            }
        }

        return response;
    }

    @Override
    public void detectAndVerifyData(DetectAndVerifyDataRequest request) {
        if (request.getDateSpan() == 0) {
            DetectAndVerifyDataRequest buy = BeanUtil.toBean(request, DetectAndVerifyDataRequest.class);
            buy.setDateSpan(1);
            DetectAndVerifyDataRequest refund = BeanUtil.toBean(request, DetectAndVerifyDataRequest.class);
            refund.setDateSpan(2);
            checkDate(buy);
            checkDate(refund);
        } else {
            checkDate(request);
        }
        log.info("开始结束订单检测校验 request：{}", request);
    }

    private void checkDate(DetectAndVerifyDataRequest request) {
        List<String> orderSns = obtainOrderSnList(request);
        VerifyDataRequest verifyDataRequest = BeanUtil.toBean(request, VerifyDataRequest.class);
        verifyDataRequest.setOrderSnList(orderSns);
        VerifyDataResponse verifyDataResponse = financeRemoteApiPlus.verifyCalculateData(verifyDataRequest);
        compensationData(verifyDataResponse);
        String message = String.format("%s - %s 期间，%s数据校验结果：\n【校验数量】：%s 【正确数量】：%s 【缺失数量】：%s 【重复数量】：%s\n【缺失订单编号】：%s\n【重复订单编号】：%s", request.getStartTime(), request.getEndTime(), Objects.equals(verifyDataRequest.getDateSpan(), verifyDataRequest.getBUY()) ? "购买" : "退款", orderSns.size(), verifyDataResponse.getCorrectNumber(), verifyDataResponse.getMissingNumber(), verifyDataResponse.getDuplicateNumber(), verifyDataResponse.getMissingOrderSnList(), verifyDataResponse.getDuplicateOrderSnList());
        QiWeiMessageUtil.send((verifyDataResponse.getMissingNumber() > 0 || verifyDataResponse.getDuplicateNumber() > 0) ? Lists.newArrayList(QyWeixinUserEnum.ALL.getCode()) : new ArrayList<>(), message, orderConfig.getOrderCalculateRobot());
    }

    private void compensationData(VerifyDataResponse verifyDataResponse) {
        if (CollectionUtil.isNotEmpty(verifyDataResponse.getMissingOrderSnList())) {
            log.info("启用确实补偿,补偿数量:{} ", verifyDataResponse.getMissingOrderSnList().size());
            CompensationPolicyRequest compensationPolicyRequest = new CompensationPolicyRequest();
            compensationPolicyRequest.setOrderSns(verifyDataResponse.getMissingOrderSnList());
            compensationPolicyRequest.setJustRecommend(false);
            compensationPolicyByRequest(compensationPolicyRequest);
        }
        if (CollectionUtil.isNotEmpty(verifyDataResponse.getDuplicateOrderSnList())) {
            log.info("启用重复补偿,补偿数量:{} ", verifyDataResponse.getDuplicateOrderSnList().size());
            CompensationPolicyRequest compensationPolicyRequest = new CompensationPolicyRequest();
            compensationPolicyRequest.setOrderSns(verifyDataResponse.getDuplicateOrderSnList());
            compensationPolicyRequest.setJustRecommend(true);
            compensationPolicyByRequest(compensationPolicyRequest);
        }
    }

    private List<String> obtainOrderSnList(DetectAndVerifyDataRequest request) {
        List<String> orderSns = new ArrayList<>();
        if (request.getTimeSpan() != null) {
            log.info("开始进行时间跨度检测校验 request：{}", request);
            request.setStartTime(DateUtil.format(DateUtil.beginOfDay(DateUtil.offsetDay(new Date(), -request.getTimeSpan())), DatePattern.NORM_DATETIME_PATTERN));
            request.setEndTime(DateUtil.format(DateUtil.endOfDay(DateUtil.offsetDay(new Date(), -request.getTimeSpan())), DatePattern.NORM_DATETIME_PATTERN));
        }

        if (CollectionUtil.isNotEmpty(request.getOrderSns())) {
            log.info("开始进行子订单检测校验 request：{}", request);
            orderSns.addAll(request.getOrderSns());
        } else if (CollectionUtil.isNotEmpty(request.getParentOrderSns())) {
            log.info("开始进行父订单检测校验 request：{}", request);
            List<String> parentOrderSns = request.getParentOrderSns();

            for (String parentOrderSn : parentOrderSns) {
                List<OrderDO> orderDOS = this.findSubOrdersByParentOrderSn(parentOrderSn);
                orderSns.addAll(orderDOS.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
            }
        } else if (StrUtil.isNotEmpty(request.getStartTime()) && StrUtil.isNotEmpty(request.getEndTime())) {
            log.info("开始进行时间范围检测校验 request：{}", request);
            List<OrderDO> orderDOS = baseMapper.selectList(new LambdaQueryWrapper<OrderDO>()
                    .ne(OrderDO::getPayStatus, PayStatusEnum.NOT_PAID.getCode())
                    .ne(OrderDO::getParentOrderSn, 0)
                    .eq(request.getOrderType() != null, OrderDO::getOrderType, request.getOrderType())
                    .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .ge(OrderDO::getPaymentTime, request.getStartTime())
                    .in(request.getDateSpan() == 2, OrderDO::getPayStatus, Arrays.asList(PayStatusEnum.REFUND_ALL.getCode(), PayStatusEnum.REFUND_PART.getCode(), PayStatusEnum.REFUND_ALL_PART.getCode()))
                    .le(OrderDO::getPaymentTime, request.getEndTime()));
            orderSns.addAll(orderDOS.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
        } else {
            throw new BusinessException("参数有误");
        }
        return orderSns.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public List<OrderStatusVO> getOrderInfoByRecomIdAndBussType(List<String> recomSns, List<Integer> bussinessTypeList) {
        if (CollectionUtils.isEmpty(recomSns)) {
            return Collections.emptyList();
        }
        //根据处方获取订单明细
        OrderItemPrescriptQueryVO orderItemPrescriptQueryVO = new OrderItemPrescriptQueryVO(bussinessTypeList, recomSns);
        List<OrderItemPrescriptionDO> orderPrescriptionDOS = orderItemPrescriptionService.queryOrderItmePresByQuery(orderItemPrescriptQueryVO);
        if (CollectionUtils.isEmpty(orderPrescriptionDOS)) {
            return Collections.emptyList();
        }
        //订单明细根据处方分组
        Map<String, List<OrderItemPrescriptionDO>> businessIdAndOrderItemPrescriptionDOMap = orderPrescriptionDOS.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessSn));
        Set<String> orderSnList = orderPrescriptionDOS.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
        Map<String, Long> recomSnIdMap = orderPrescriptionDOS.stream().collect(Collectors.toMap(OrderItemPrescriptionDO::getBusinessSn, OrderItemPrescriptionDO::getBusinessId, (a, b) -> a));
        //获取订单信息
        List<OrderDO> orderDOList = queryOrderByQuery(new OrderQueryVO(orderSnList));
        Map<String, OrderDO> orderDOMap = orderDOList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        //组装结果
        return buildResult(recomSns, businessIdAndOrderItemPrescriptionDOMap, orderDOMap, recomSnIdMap);
    }

    private List<OrderStatusVO> buildResult(List<String> recomSns, Map<String, List<OrderItemPrescriptionDO>> businessIdAndOrderItemPrescriptionDOMap, Map<String, OrderDO> orderDOMap, Map<String, Long> recomSnIdMap) {
        List<OrderStatusVO> result = new ArrayList<>();
        for (String recomSn : recomSns) {
            //获取处方订单信息
            List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = businessIdAndOrderItemPrescriptionDOMap.get(recomSn);
            if (CollectionUtil.isEmpty(orderItemPrescriptionDOList)) {
                continue;
            }
            Set<String> orderSns = orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toSet());
            for (String orderSn : orderSns) {
                OrderDO orderDO = orderDOMap.get(orderSn);
                if (Objects.nonNull(orderDO)) {
                    Date paymentAt = ObjectUtil.notEqual(orderDO.getPayStatus(), PayStatusEnum.NOT_PAID.getCode()) ? LocalDateUtil.localDateTimeToDate(orderDO.getPaymentTime()) : null;
                    CmsPageOrderStatusEnum cmsPageOrderStatusEnum = CmsPageOrderStatusEnum.getCmsPageOrderStatusEnumByOrderEnumCode(orderDO.getOrderSubStatus());
                    //组装参数
                    result.add(getOrderStatusVO(recomSnIdMap.get(recomSn), orderDO, paymentAt, cmsPageOrderStatusEnum));
                }
            }
        }
        return result;
    }

    private OrderStatusVO getOrderStatusVO(Long recomId, OrderDO orderDO, Date paymentAt, CmsPageOrderStatusEnum cmsPageOrderStatusEnum) {
        return OrderStatusVO.builder()
                .orderId(orderDO.getId())
                .orderSn(orderDO.getOrderSn())
                .recomId(recomId)
                .status(orderDO.getOrderStatus())
                .subStatus(orderDO.getOrderSubStatus())
                .displayStatus(Objects.nonNull(cmsPageOrderStatusEnum) ? cmsPageOrderStatusEnum.getCode() : null)
                .displayStatusDesc(Objects.nonNull(cmsPageOrderStatusEnum) ? cmsPageOrderStatusEnum.getName() : null)
                .createdAt(Date.from(orderDO.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()))
                .paymentAt(paymentAt)
                .build();
    }

    @Override
    public List<OrderDO> queryOrderByQuery(OrderQueryVO orderQueryVO) {
        if (Objects.isNull(orderQueryVO) || CollectionUtil.isEmpty(orderQueryVO.getOrderSnSet())) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderDO> wrapper = new LambdaQueryWrapper<OrderDO>()
                .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .in(CollectionUtil.isNotEmpty(orderQueryVO.getOrderSnSet()), OrderDO::getOrderSn, orderQueryVO.getOrderSnSet());
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<Long> getCartItemIdList(List<MallPrescriptionReq> mallPrescriptionReqList) {
        if (CollectionUtil.isEmpty(mallPrescriptionReqList)) {
            return Lists.newArrayList();
        }
        List<Long> cartItemIdList = Lists.newArrayList();
        for (MallPrescriptionReq mallPrescriptionReq : mallPrescriptionReqList) {
            List<OrderShopCartDO> orderShopCartDOS = orderShopCartMapper.selectList(new LambdaQueryWrapper<OrderShopCartDO>()
                    .in(OrderShopCartDO::getBusinessId, mallPrescriptionReq.getPrescriptionIdList())
                    .eq(OrderShopCartDO::getBusinessType, mallPrescriptionReq.getPrescriptionType())
                    .eq(OrderShopCartDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
            cartItemIdList.addAll(orderShopCartDOS.stream().map(OrderShopCartDO::getId).collect(Collectors.toList()));
        }
        return cartItemIdList.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public OrderDO findOrdersByDoctorIdAndPatientId(Long doctorId, Long ucPatientId) {
        if (doctorId == null || ucPatientId == null) {
            return null;
        }

        return orderMapper.selectOrdersByDoctorIdAndPatientId(doctorId, ucPatientId);
    }

    @Override
    public List<OrderCartItemVO> getCartItemInfo(List<MallPrescriptionReq> mallPrescriptionReqList) {
        if (CollectionUtil.isEmpty(mallPrescriptionReqList)) {
            return Lists.newArrayList();
        }
        List<OrderShopCartDO> cartList = Lists.newArrayList();
        for (MallPrescriptionReq mallPrescriptionReq : mallPrescriptionReqList) {
            List<OrderShopCartDO> orderShopCartDOS = orderShopCartMapper.selectCartList(mallPrescriptionReq.getPrescriptionIdList(), mallPrescriptionReq.getPrescriptionType());
            cartList.addAll(orderShopCartDOS);
        }
        return BeanUtil.copyToList(cartList, OrderCartItemVO.class);
    }

    @Override
    public List<OrderCartItemVO> getNotBuyCartItemInfo(Long ucUserId) {
        List<OrderShopCartDO> orderShopCartDOList = orderShopCartMapper.selectList(new LambdaQueryWrapper<OrderShopCartDO>()
                .eq(Objects.nonNull(ucUserId), OrderShopCartDO::getUserId, ucUserId)
                .gt(OrderShopCartDO::getExpireAt, new Date())
                .eq(OrderShopCartDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode()));
        return BeanUtil.copyToList(orderShopCartDOList, OrderCartItemVO.class);
    }


    @Override
    public Map<Long, String> findLastOrderByUserIdList(List<Long> ucPatientIdList) {
        if (CollectionUtil.isEmpty(ucPatientIdList)) {
            return Maps.newHashMap();
        }
        LambdaQueryWrapper<OrderDO> queryWrapper = new LambdaQueryWrapper<OrderDO>()
                .in(OrderDO::getUserId, ucPatientIdList)
                .eq(OrderDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .eq(OrderDO::getParentOrderSn, "0")
                .orderByDesc(OrderDO::getCreatedAt);
        List<OrderDO> list = this.list(queryWrapper);
        return list.stream()
                .collect(Collectors.toMap(
                        OrderDO::getUserId,
                        OrderDO::getOrderSn,
                        // 保留先出现的记录（即最新订单）
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    @Override
    public List<OrderInfoDTO> getOrderByInstanceSnList(Set<String> instanceSnList) {
        // 1.根据处方查询订单
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.listByBusinessSnList(instanceSnList);
        if (CollectionUtil.isEmpty(orderItemPrescriptionDOList)) {
            log.info("根据处方SN未查询到订单详情，处方SN为：{}", instanceSnList);
            return Lists.newArrayList();
        }
        // 2.查询订单信息
        List<String> orderSnList = orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getOrderSn).distinct().collect(Collectors.toList());
        List<OrderDO> orderDOList = findByOrderSnList(orderSnList);
        // 3.组装返回值
        List<OrderInfoDTO> orderInfoDTOList = Lists.newArrayListWithCapacity(orderDOList.size());
        Set<String> orderSns = orderDOList.stream().map(orderDO -> Objects.equals("0", orderDO.getParentOrderSn()) || StringUtils.isBlank(orderDO.getParentOrderSn())
                ? orderDO.getOrderSn() : orderDO.getParentOrderSn()).collect(Collectors.toSet());
        List<OrderReceiverDO> orderReceiverDOList = orderReceiverService.findReceiverByOrderSns(orderSns);
        Map<String, OrderReceiverDO> orderReceiverDOMap = orderReceiverDOList.stream().collect(Collectors.toMap(OrderReceiverDO::getOrderSn, dto -> dto, (v1, v2) -> v1));
        for (OrderDO orderDO : orderDOList) {
            // 查询收货信息
            String orderSn = Objects.equals("0", orderDO.getParentOrderSn()) || StringUtils.isBlank(orderDO.getParentOrderSn()) ? orderDO.getOrderSn() : orderDO.getParentOrderSn();
            OrderReceiverDO orderReceiverDO = orderReceiverDOMap.get(orderSn);
            OrderInfoDTO orderInfoDTO = new OrderInfoDTO();
            BeanUtils.copyProperties(orderDO, orderInfoDTO);
            orderInfoDTO.setOrderId(orderDO.getId());
            orderInfoDTO.setUcUserId(orderDO.getUserId());
            String receiverName = Optional.ofNullable(orderReceiverDO).map(OrderReceiverDO::getReceiverName).orElse("");
            orderInfoDTO.setReceiverName(receiverName);
            orderInfoDTO.setTotalAmount(new BigDecimal(orderDO.getProductTotalAmount().toString()));
            orderInfoDTO.setOriginalTotalAmount(new BigDecimal(orderDO.getOriginalTotalAmount().toString()));
            orderInfoDTO.setFreight(new BigDecimal(orderDO.getDeliveryAmount().toString()));
            orderInfoDTO.setRealPay(new BigDecimal(orderDO.getPayTotalAmount().toString()));
            orderInfoDTO.setPayTime(PayStatusEnum.NOT_PAID.getCode().equals(orderDO.getPayStatus()) ? null : DateUtil.date(orderDO.getPaymentTime()));
            orderInfoDTO.setCreatedAt(DateUtil.date(orderDO.getCreatedAt()));
            // 发货时间即订单状态 = 待收货 or 已完成
            // 确认收货时间即订单状态 = 已完成
            if (OrderStatusEnum.isWaitReceiving(orderDO.getOrderStatus())) {
                // 待收货
                orderInfoDTO.setSendTime(DateUtil.date(orderDO.getDeliveryTime()));
            } else if (OrderStatusEnum.isFinished(orderDO.getOrderStatus())) {
                orderInfoDTO.setCompletedTime(DateUtil.date(orderDO.getCompletedTime()));
                orderInfoDTO.setSendTime(DateUtil.date(orderDO.getDeliveryTime()));
                orderInfoDTO.setReceiverTime(DateUtil.date(orderDO.getReceiverTime()));
            }
            orderInfoDTO.setOrderStatus(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()));
            orderInfoDTO.setOrderStatusCode(orderDO.getOrderStatus());
            orderInfoDTO.setOrderSubStatusCode(orderDO.getOrderSubStatus());
            //获取物流单号
            LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderDO.getOrderSn());
            if (ObjectUtil.isNotNull(logisticsOrder)) {
                orderInfoDTO.setDeliveryId(logisticsOrder.getDeliveryId());
            }
            orderInfoDTOList.add(orderInfoDTO);
        }
        return orderInfoDTOList;
    }

    @Override
    public void associatOrderSignMsgId(String orderSn, String msgId) {
        List<OrderDO> list = this.lambdaQuery().eq(OrderDO::getOrderSn, orderSn)
                .eq(OrderDO::getDelFlag, Boolean.FALSE)
                .list();
        if (CollectionUtil.isEmpty(list)) {
            throw new RuntimeException("订单不存在");
        }
        OrderDO orderDO = list.get(0);
        this.lambdaUpdate().eq(OrderDO::getId, orderDO.getId())
                .set(OrderDO::getSignImMgsId, msgId)
                .set(OrderDO::getChangedAt, LocalDateTime.now())
                .update();
    }

    @Override
    public List<OrderDO> orderStatusExceptionCheck(List<Integer> orderSubStatusList) {
        if (CollectionUtil.isEmpty(orderSubStatusList)) {
            return Lists.newArrayList();
        }
        return baseMapper.orderStatusExceptionCheck(orderSubStatusList);
    }
}
