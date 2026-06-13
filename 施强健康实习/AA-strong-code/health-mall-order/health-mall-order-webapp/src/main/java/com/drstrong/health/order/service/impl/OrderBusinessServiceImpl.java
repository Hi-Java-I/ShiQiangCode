package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanReq;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.HandleActivityFollowupDTO;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mongodb.ILogisticsRouteOrderMongoRepository;
import com.drstrong.health.order.dao.mongodb.mongodo.LogisticsRouteOrderEntity;
import com.drstrong.health.order.dao.mongodb.mongodo.OrderRoute;
import com.drstrong.health.order.feign.ICureFeignClient;
import com.drstrong.health.order.feign.IDoctorFeignClient;
import com.drstrong.health.order.feign.IRecommendFeignClient;
import com.drstrong.health.order.handler.PatientBacklogHandler;
import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.model.bo.LogisticsTraceLogBO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.PrescriptionInstanceRelation;
import com.drstrong.health.order.model.response.order.ManualReceiveOrderResponse;
import com.drstrong.health.order.mq.*;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.order.utils.RedisKeyUtils;
import com.drstrong.health.order.utils.TransactionUtil;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.ware.constants.TianJiangOrderStatus;
import com.drstrong.health.ware.enums.SupplierEnum;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.deposit.DepositParamVo;
import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.deposit.OrderStatusVo;
import com.drstrong.health.ware.model.response.Success;
import com.drstrong.health.ware.model.response.SupplierInfoResponse;
import com.drstrong.health.ware.remote.api.DepositRemoteApi;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.recommend.OrderRecommendBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.drstrong.health.order.utils.RedisKeyUtils.HEALTH_MALL_ORDER;

@Slf4j
@Service
public class OrderBusinessServiceImpl implements IOrderBusinessService {

    @Autowired
    private IOrderService orderService;

    @Autowired
    private ILogisticsOrderService logisticsOrderService;

    @Autowired
    private ILogisticsCompanyService logisticsCompanyService;

    @Autowired
    private IOrderReceiverService orderReceiverService;

    @Autowired
    private ILogisticsRouteOrderMongoRepository logisticsRouteOrderMongoRepository;

    @Autowired
    private TransactionUtil transactionUtil;

    @Autowired
    private OrderPushThirdHandler orderPushThirdHandler;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private ICureFeignClient iCureFeignClient;

    @Resource
    private DepositRemoteApi depositRemoteApi;

    @Resource
    private OrderLogisticsHandler orderLogisticsHandler;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private OrderStackHandler orderStackHandler;

    @Resource
    private OrderSignForGenerateMedicationPlanHandler orderSignForGenerateMedicationPlanHandler;

    @Resource
    private OrderSignForPushMsgHandler orderSignForPushMsgHandler;

    @Resource
    IRecommendFeignClient recommendFeignClient;

    @Resource
    RecommendRemotePlus recommendRemotePlus;

    @Resource
    SupplierRemotePlusService supplierRemotePlusService;

    @Resource
    OrderConfig orderConfig;

    @Resource
    QiWeiMessageUtil qiWeiMessageUtil;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    private static final Integer NOTE_REJECT_STATUS = 9;

    private static final String prefix = "NOTE_REJECT_STATUS";

    private static final String ORDER_ERROR_MSG = "订单编号:%s,订单创建时间:%s,当前订单状态为:%s;";

    private static final String NOTE_REJECT_STATUS_KEY = HEALTH_MALL_ORDER + OrderConstant.COLON + prefix + OrderConstant.COLON + RedisKeyUtils.ORDER_SN;

    private static final String ORDER_AUDIT_CONTROL_KEY = HEALTH_MALL_ORDER + OrderConstant.COLON + "control";

    @Override
    public void refreshLogisticsAndReceivedOrder() {
        /**
         * 查询订单列表: 待收货，有物流信息
         */
        List<OrderDO> orderList = orderService.getOrderListByOrderSubStatus(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode(), LocalDateTime.now().minusMonths(3L));
        reFreshLogisticsByOrder(orderList);
    }

    public void reFreshLogisticsByOrder(List<OrderDO> orderList) {
        // 获取所有待处理的订单物流列表
        List<Long> orderIds = orderList.stream().map(OrderDO::getId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(orderIds)) {
            log.info("无可更新的物流订单");
            return;
        }
        Map<Long, OrderDO> orderIdAndOrderMap = orderList.stream().collect(Collectors.toMap(OrderDO::getId, Function.identity(), (k1, k2) -> k1));
        //获取订单物流信息
        List<LogisticsOrderDO> logisticsOrderList = logisticsOrderService.getLogisticsOrderListByOrderIds(orderIds);
        //所有物流公司信息
        Map<Long, String> logisticsCompanyMap = logisticsCompanyService.getAllIdAndCodeMap();
        // 获取供应商编码
        Set<Long> supplierIds = orderList.stream().filter(orderDO -> Objects.nonNull(orderDO.getSupplierId()) && ObjectUtil.notEqual(0L, orderDO.getSupplierId()))
                .map(OrderDO::getSupplierId).collect(Collectors.toSet());
        Map<Long, String> supplierIdCodeMap = supplierRemotePlusService.getSupplierCodeToMap(supplierIds);

        logisticsOrderList.stream().filter(logisticsOrder -> StringUtils.isNotEmpty(logisticsOrder.getDeliveryId()))
                .forEach(logisticsOrder -> {
                    String logisticsCompanyCode = logisticsCompanyMap.get(logisticsOrder.getLogisticsCompanyId());
                    if (StringUtils.isBlank(logisticsCompanyCode)) {
                        log.error("找不到对应的物流公司代码, logisticsCompanyId={}", logisticsOrder.getLogisticsCompanyId());
                        return;
                    }
                    OrderDO orderDO = orderIdAndOrderMap.get(logisticsOrder.getOrderId());
                    try {
                        String supplierCode = supplierIdCodeMap.get(orderDO.getSupplierId());
                        processByLogisticsOrderAndOrder(logisticsOrder, orderDO, logisticsCompanyCode, supplierCode);
                    } catch (Exception e) {
                        log.error("订单物流更新异常，订单编号为：{}", orderDO.getOrderSn(), e);
                    }
                });
    }

    /**
     * 自动确认收货
     */
    @Override
    public void receivedOverdueOrder() {
        LocalDateTime fromTime = DateUtils.getTrimAfterDays(LocalDateTime.now(), -15);
        LocalDateTime createAtStart = LocalDateTime.now().minusMonths(3);
        /**
         * 查询订单状态为：
         * 1.待收货，有物流信息 or 待收货，无物流信息
         * 2.发货时间超过十五天,且订单创建时间在近三个月内的(必须带上创建时间，否则扫描的数据量太大)
         */
        List<OrderDO> orderList = orderService.lambdaQuery()
                .in(OrderDO::getOrderSubStatus, Lists.newArrayList(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode(),
                        OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_NOT_LOGISTICS.getCode()))
                .eq(OrderDO::getDelFlag, Boolean.FALSE)
                .le(OrderDO::getDeliveryTime, fromTime)
                .ge(OrderDO::getCreatedAt, createAtStart)
                .select(OrderDO::getOrderSn)
                .list();
        if (CollectionUtil.isEmpty(orderList)) {
            log.info("没有自动确认收货的订单");
            return;
        }
        for (OrderDO orderDO : orderList) {
            transactionUtil.transactWithoutResult(s -> orderService.receivedOrder(orderDO.getOrderSn(), null));
        }
    }

    @Override
    public void receivedOneOrder(String orderSn) {
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (null == orderDO) {
            return;
        }
        if (Objects.equals(orderDO.getOrderSubStatus(), OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode()) || Objects.equals(orderDO.getOrderSubStatus(), OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_NOT_LOGISTICS.getCode())) {
            orderService.receivedOrder(orderSn, null);
        }
    }

    @Override
    public void systemAutoConfirmChinese() {
        try {
            List<Integer> orderStatusList = ListUtil.toList(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode(), OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode());
            // 为了避免全表扫码，这里需要带上默认的时间范围，默认为近2个月
            LocalDateTime createAtStart = LocalDateTime.now().minusMonths(2);
            List<OrderStatusVo> allOrderList = orderService.getOrderStatusInfo(orderStatusList, Arrays.asList(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()), createAtStart);
            Set<String> smembers = RedisUtil.setOps().smembers(NOTE_REJECT_STATUS_KEY);
            List<OrderStatusVo> collect = allOrderList.stream().filter(s -> !smembers.contains(s.getOrderSn())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(collect)) {
                return;
            }
            RedisUtil.keyOps().delete(NOTE_REJECT_STATUS_KEY);
            List<List<OrderStatusVo>> orderLists = Lists.partition(collect, 100);

            for (List<OrderStatusVo> orderList : orderLists) {
                confirmChineseByOrderList(orderList);
            }
        } catch (Exception e) {
            log.error("systemAutoConfirmChinese接口异常，e：{}", e);
        }
    }

    private void confirmChineseByOrderList(List<OrderStatusVo> orderList) {
        try {
            List<String> orderSns = orderList.stream().map(OrderStatusVo::getParentOrderSn).collect(Collectors.toList());
            SupplierInfoResponse supplierInfoResponse = supplierRemotePlusService.queryByIdOrCode(null, SupplierNewEnum.TIAN_JIANG.getCode());
            List<OrderPrescriptionVo> prescriptionVos = orderService.getPrescriptionInfo(orderSns, PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), supplierInfoResponse.getSupplierId());
            StringBuilder sb = new StringBuilder();
            StringBuilder tongLuSb = new StringBuilder();
            prescriptionVos.forEach(o -> {
                if (AgencyContant.HAINAN_AGENCY.equals(o.getHospitalId())) {
                    sb.append(o.getBusinessId()).append(",");
                } else {
                    tongLuSb.append(o.getBusinessId()).append(",");
                }
            });
            if (sb.length() > 0) {
                String noteIds = sb.substring(0, sb.length() - 1);
                prescriptionStatusQueryByAgencyId(noteIds, AgencyContant.HAINAN_AGENCY, orderList, prescriptionVos);
            }
            if (tongLuSb.length() > 0) {
                String noteIds = tongLuSb.substring(0, tongLuSb.length() - 1);
                prescriptionStatusQueryByAgencyId(noteIds, AgencyContant.TONGLU_AGENCY, orderList, prescriptionVos);
            }
        } catch (Exception e) {
            log.error("天江处方查询接口异常，e：{}", e);
        }
    }

    public void prescriptionStatusQueryByAgencyId(String noteIds, Integer agencyId, List<OrderStatusVo> orderList, List<OrderPrescriptionVo> prescriptionVos) throws BusinessException {
        DepositParamVo depositParamVo = new DepositParamVo();
        depositParamVo.setBusinessIds(noteIds);
        List<Success> Successes = depositRemoteApi.prescriptionStatusQuery(depositParamVo, agencyId);
        if (CollectionUtils.isEmpty(Successes)) {
            return;
        }
        Map<String, OrderStatusVo> orderMap = orderList.stream().collect(Collectors.toMap(OrderStatusVo::getOrderSn, o -> o, (o1, o2) -> o2));
        Map<Long, OrderPrescriptionVo> prescriptionMap = prescriptionVos.stream().collect(Collectors.toMap(OrderPrescriptionVo::getBusinessId, o -> o, (o1, o2) -> o2));
        for (Success s : Successes) {
            OrderPrescriptionVo prescription = prescriptionMap.get(Long.valueOf(s.getNote_id()));
            if (prescription == null) {
                continue;
            }
            OrderStatusVo order = orderMap.get(prescription.getOrderSn());
            if (order == null) {
                continue;
            }
            if (TianJiangOrderStatus.AUDIT_COMPLETE.getStatus().equals(s.getNote_status())) {
                /* 已接单 */
                if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
                    //更改订单状态 --> 已接单
                    orderService.pushPharmacyReceivedSuccess(order.getOrderSn(), null);
                }
            } else if (TianJiangOrderStatus.SHIPPING.getStatus().equals(s.getNote_status())) {
                /* 已发货 */
                String deliveryId = s.getExpress_num();
                Long companyId;
                if ("shunfeng".equals(s.getExpress_cop())) {
                    companyId = LogisticsCompanyEnum.TCM_SF.getId();
                } else {
                    companyId = LogisticsCompanyEnum.EMS.getId();
                }
                //更改订单状态,已发货
                if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
                    orderService.pushPharmacyReceivedSuccess(order.getOrderSn(), 0L);
                } else if (OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
                    orderService.pharmacyShipped(order.getOrderSn(), deliveryId, companyId);
                }
            } else if (NOTE_REJECT_STATUS.equals(s.getNote_status())) {
                RedisUtil.setOps().sadd(NOTE_REJECT_STATUS_KEY, prescription.getOrderSn());
            } else {
                log.error("天江处方查询，orderId:{},处方状态:{}", order.getId(), s.getNote_status());
            }
        }
    }

    private void processByLogisticsOrderAndOrder(LogisticsOrderDO logisticsOrderDO, OrderDO orderDO, String logisticsCompanyCode, String supplierCode) {
        String parentOrderSn = orderService.getParentOrderSn(null, orderDO);
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSn(parentOrderSn);
        if (Objects.isNull(orderReceiverDO) || StringUtils.isBlank(orderReceiverDO.getPhone()) || orderReceiverDO.getPhone().length() < 4) {
            return;
        }
        String deliveryId = logisticsOrderDO.getDeliveryId();
        String phone = StringUtils.right(orderReceiverDO.getPhone(), 4);

        ILogisticsTraceService logisticsTraceService = SpringContextHolder.getBean(logisticsCompanyCode, ILogisticsTraceService.class);
        if (Objects.isNull(logisticsTraceService)) {
            log.error("暂不支持该物流查询！logisticsCompanyCode={}", logisticsCompanyCode);
            throw new UnsupportedOperationException("暂不支持该物流查询！");
        }
        // 获取对应物流公司信息
        LogisticsInfoBO logisticsInfoBO = logisticsTraceService.getTrace(deliveryId, phone, supplierCode);
        if (Objects.isNull(logisticsInfoBO)) {
            log.warn("未获取到物流信息，订单编号：{}，deliveryId:{}, phone:{}", orderDO.getOrderSn(), deliveryId, phone);
            return;
        }
        //物流更新
        this.updateRouteStatus(logisticsOrderDO, logisticsInfoBO);
        transactionUtil.transactWithoutResult(s -> refreshLogisticsAndReceivedOrder(orderDO, deliveryId, logisticsInfoBO));
    }

    /**
     * 更新物流信息及cms后台物流状态
     */
    private void updateRouteStatus(LogisticsOrderDO logisticsOrderDO, LogisticsInfoBO logisticsInfoBO) {
        logisticsOrderDO.setRouteStatus(logisticsInfoBO.getStatus());
        logisticsOrderDO.setChangedAt(LocalDateTime.now());
        if (ObjectUtil.isNotNull(logisticsInfoBO.getOperateUserId())) {
            logisticsOrderDO.setChangedBy(logisticsInfoBO.getOperateUserId().toString());
        }
        logisticsOrderService.updateById(logisticsOrderDO);
        //MQ同步物流信息到Mongo
        orderLogisticsHandler.sendOrderLogistics(logisticsOrderDO);
    }

    private void refreshLogisticsAndReceivedOrder(OrderDO orderDO, String deliveryId, LogisticsInfoBO logisticsInfoBO) {
        if (LogisticsStatusEnum.RECEIVED.getCode().equals(logisticsInfoBO.getStatus())) {
            log.info("订单物流状态为已签收，订单编号为：{}", orderDO.getOrderSn());
            //更新订单状态 - 签收
            orderService.receivedOrder(orderDO.getOrderSn(), logisticsInfoBO.getOperateUserId());
            // 处理订单的随访计划或其余业务逻辑
            orderReceivedPostProcessing(orderDO);
        }
        // 更新物流信息
        List<LogisticsTraceLogBO> logisticsInfoTraceLogs = logisticsInfoBO.getTraceLogs();
        if (CollectionUtils.isEmpty(logisticsInfoTraceLogs)) {
            log.info("当前订单未获取到物流轨迹，不处理。订单编号为：{}", orderDO.getOrderSn());
            return;
        }
        //物流轨迹更新存储
        logisticsInfoTraceLogs.sort(Comparator.comparingLong(o -> o.getTime().getTime()));
        saveByMongo(orderDO, deliveryId, logisticsInfoBO);
    }

    /**
     * 同步订单物流到Mongo
     *
     * @param orderDO
     * @param deliveryId
     * @param logisticsInfoBO
     */
    private void saveByMongo(OrderDO orderDO, String deliveryId, LogisticsInfoBO logisticsInfoBO) {
        Long orderId = orderDO.getId();
        String orderSn = orderDO.getOrderSn();
        List<LogisticsTraceLogBO> logisticsInfoTraceLogs = logisticsInfoBO.getTraceLogs();
        List<OrderRoute> orderRoutes = logisticsInfoTraceLogs.stream()
                .map(m -> OrderRoute.builder()
                        .status(LogisticsStatusEnum.ON_WAY.getCode())
                        .content(m.getContent())
                        .createdAt(m.getTime())
                        .build())
                .collect(Collectors.toList());
        log.info("获取到物流信息 orderSn:{}, deliveryId:{}, count:{}", orderSn, deliveryId, orderRoutes.size());
        if (CollectionUtils.isNotEmpty(orderRoutes)) {
            orderRoutes.get(0).setStatus(LogisticsStatusEnum.PICKUP.getCode());
            if (LogisticsStatusEnum.RECEIVED.getCode().equals(logisticsInfoBO.getStatus())) {
                orderRoutes.get(orderRoutes.size() - 1).setStatus(LogisticsStatusEnum.RECEIVED.getCode());
            }
            LogisticsRouteOrderEntity logisticsRouteOrderEntity = LogisticsRouteOrderEntity.builder()
                    .orderId(orderId)
                    .orderSn(orderSn)
                    .createdBy("system")
                    .changedAt(new Date())
                    .changedBy("system")
                    .orderRoutes(orderRoutes)
                    .build();
            logisticsRouteOrderMongoRepository.upsert(logisticsRouteOrderEntity);
            log.info("入库物流信息 orderId:{}, deliveryId:{}, count:{}", orderId, deliveryId, orderRoutes.size());
        }
    }

    /**
     * 订单签收后,处理随访计划,用药提醒等逻辑
     *
     * @param orderDO
     */
    private void orderReceivedPostProcessing(OrderDO orderDO) {
        // 1.判断订单类型
        Integer orderType = orderDO.getOrderType();
        String orderSn = orderDO.getOrderSn();
        // 2.获取订单关联的处方信息
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderSn);
        Set<Long> recommendIds = Sets.newHashSet();
        Integer recommendType = -1;
        // 中药处方是一个订单对应一个处方
        if (OrderTypeEnum.isChineseMedicineType(orderType)) {
            OrderItemPrescriptionDO orderItemPrescriptionDO = orderItemPrescriptionDOList.get(0);
            recommendIds = Sets.newHashSet(orderItemPrescriptionDO.getBusinessId());
            recommendType = orderItemPrescriptionDO.getBusinessType();
        } else if (OrderTypeEnum.isWesternMedicineType(orderType) || OrderTypeEnum.isHealthMedicineType(orderType)) {
            // 西药一笔订单可能对应多个处方   健康辅助方一笔订单可能对应多个处方
            recommendIds = orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet());
            recommendType = orderItemPrescriptionDOList.get(0).getBusinessType();
        }
        orderSignForPushMsgHandler.sendOrderSignForPushMsg(orderSn, Lists.newArrayList(recommendIds), recommendType);
        //  中西药订单生成随访计划、用药计划
        if (Objects.equals(Boolean.FALSE, OrderTypeEnum.isChineseMedicineType(orderType)) && Objects.equals(Boolean.FALSE, OrderTypeEnum.isWesternMedicineType(orderType))) {
            log.info("当前订单关联的处方不需要进行签收处理,订单编号为:{},订单类型为:{}", orderSn, orderType);
            return;
        }
        //处理随访、用药计划
        dealFollowMedicationPlan(orderDO, orderType, orderSn, recommendIds, recommendType);
    }

    private void dealFollowMedicationPlan(OrderDO orderDO, Integer orderType, String orderSn, Set<Long> recommendIds, Integer recommendType) {
        // 3.执行签收处理,这块照搬之前的逻辑
        try {
            // 随访发送逻辑处理(这块 doctor 服务中的代码好像已经废弃了,线上没有数据,无法确定影响面,先留着)
            OrderRecommendBO bo = OrderRecommendBO.builder().orderId(orderDO.getId()).recomIds(Lists.newArrayList(recommendIds)).build();
            doctorFeignClient.orderReceiveSend(bo);
        } catch (Exception e) {
            log.error("订单签收处理异常，order编号为:{},处方id为:{}", orderSn, JSONUtil.toJsonStr(recommendIds), e);
        }
        // 处理生成发送临观随访计划
        try {
            HandleActivityFollowupDTO dto = new HandleActivityFollowupDTO();
            dto.setPresIds(recommendIds);
            CommonResponse<Void> response = followupServiceApi.handleActivityFollowupPlan(dto);
            log.info("订单发送创建临观随访计划成功,订单编号为:{},处方id为:{},创建临观随访计划结果为:{}", orderSn, JSONUtil.toJsonStr(recommendIds), JSONUtil.toJsonStr(response));
        } catch (Exception e) {
            log.error("发送创建临观随访计划异常,订单编号为:{},处方id为:{}", orderSn, JSONUtil.toJsonStr(recommendIds), e);
        }
        // 为订单关联的处方创建复诊提醒定时任务,发送MQ创建用药计划
        for (Long recommendId : recommendIds) {
            try {
                CommonResponse<Void> taskForSignedOrder = iCureFeignClient.createTaskForSignedOrder(orderDO.getId(), recommendId, recommendType);
                orderSignForGenerateMedicationPlanHandler.generateMedicationPlan(recommendId, recommendType);
                log.info("订单签收为处方创建定时复诊提醒任务和用药计划,order编号为:{},处方id为:{},处方类型为:{},创建复诊提醒的结果:{}", orderSn, recommendId, recommendType, JSONUtil.toJsonStr(taskForSignedOrder));
            } catch (Exception e) {
                log.error("订单签收为处方创建定时复诊提醒任务和用药计划异常，order编号为:{},处方id为:{},处方类型为:{}", orderSn, recommendId, recommendType, e);
            }
        }
        // 如果是西药,需要调用处方进行处理(参照原有的b2c代码)
        if (OrderTypeEnum.isWesternMedicineType(orderType)) {
            try {
                ResponseVO<Void> responseVO = recommendFeignClient.orderCompleteNotify(orderDO.getId(), orderSn, Joiner.on(",").join(recommendIds));
                log.info("西药订单签收完成通知处方服务成功,订单编号为:{},处方id为:{},调用结果为:{}", orderSn, JSONUtil.toJsonStr(recommendIds), JSONUtil.toJsonStr(responseVO));
            } catch (Exception e) {
                log.error("西药订单签收完成通知处方服务异常，订单编号为:{},处方id为:{}", orderSn, JSONUtil.toJsonStr(recommendIds), e);
            }
        }

        // 处理心身临观签收  @Since 2025-3-19
        try {
            log.info("处理心身临观线上药品签收开始 orderType={}, orderSn={}", orderType, orderSn);
            handleSignedOnlineMedicationCyclePlan(orderDO);
            log.info("处理心身临观线上药品签收完成 orderType={}, orderSn={}", orderType, orderSn);
        } catch (Exception e) {
            log.error("处理心身临观线上药品签收异常 orderType={}, orderSn={}", orderType, orderSn, e);
        }

    }

    public void handleSignedOnlineMedicationCyclePlanBatch(List<String> orderSnList) {
        log.info("手动批量 处理心身临观线上药品签收开始 , orderSnList={}", orderSnList);
        List<OrderDO> orderDOS = orderService.findByOrderSnList(orderSnList);
        for (OrderDO orderDO : orderDOS) {
            log.info("手动批量-循环 处理心身临观线上药品签收开始 , orderSn={}", orderDO.getOrderSn());
            handleSignedOnlineMedicationCyclePlan(orderDO);
            log.info("手动批量-循环 处理心身临观线上药品签收结束 , orderSn={}", orderDO.getOrderSn());
        }
        log.info("手动批量 处理心身临观线上药品签收完成 , orderSnList={}", orderSnList);
    }

    /**
     * 处理用药周期签收逻辑
     * @param orderDO
     */
    public void handleSignedOnlineMedicationCyclePlan(OrderDO orderDO) {
        // 校验 只处理西药和协定方类型签收
        if (!Objects.equals(orderDO.getOrderType(), OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode()) && !Objects.equals(orderDO.getOrderType(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())) {
            log.info("当前订单类型不是西药或者协定方,不处理 orderType:{}, orderSn={}", orderDO.getOrderType(), orderDO.getOrderSn());
            return;
        }

        // 查询订单明细表
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSn(orderDO.getOrderSn());

        // 是否是协定方  此处只能父订单去判断类型  子订单中的类型是中药 无法确认
        boolean agreementPrescriptionType = Objects.equals(orderDO.getOrderType(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
        List<MedicationCyclePlanReq> reqs = new ArrayList<>();
        if (agreementPrescriptionType) {
            MedicationCyclePlanReq req = new MedicationCyclePlanReq();
            reqs.add(req);
            req.setRecommendId(orderItemDOList.get(0).getBusinessId())
                    .setSkuId(null)
                    .setSkuCode(null)
                    .setSkuName(null)
                    // 暂不处理协定方的设置  如果是协定方 被调用方自行查询赋值处理
                    .setPrescriptionSn(null)
                    .setAgreementPrescriptionType(YesNoEnum.YES.getValue());
        } else {
            for (OrderItemDO orderItemDO : orderItemDOList) {
                MedicationCyclePlanReq req = new MedicationCyclePlanReq();
                reqs.add(req);
                req.setRecommendId(orderItemDO.getBusinessId())
                        .setSkuId(orderItemDO.getSkuId())
                        .setSkuCode(orderItemDO.getSkuCode())
                        .setSkuName(orderItemDO.getSkuName())
                        .setPrescriptionSn(null)
                        .setAgreementPrescriptionType(YesNoEnum.NO.getValue());
            }
        }

        recommendRemotePlus.onlineSignMedicationCyclePlan(reqs);
    }

    /**
     * 手动签收订单
     *
     * @param orderSn 订单编号
     * @author liuqiuyi
     * @date 2023/11/14 13:44
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ManualReceiveOrderResponse manualReceiveOrder(String orderSn, Long operateUserId) throws BusinessException {
        // 1.获取订单信息
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        // 2.获取订单物流信息
        LogisticsOrderDO logisticsOrderDO = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
        if(Objects.isNull(logisticsOrderDO)){
            log.error("当前订单不存在物流信息，不能手动签收，订单编号为：{}", orderSn);
            return ManualReceiveOrderResponse.builder().receiveOrderSuccess(Boolean.FALSE).errorMsg("当前订单不存在物流信息，不能签收").build();
        }
        logisticsOrderDO.setRouteStatus(LogisticsStatusEnum.RECEIVED.getCode());
        // 3.更新物流信息及cms后台物流状态，参照之前的写法
        LogisticsInfoBO logisticsInfoBO = new LogisticsInfoBO();
        logisticsInfoBO.setOperateUserId(operateUserId);
        logisticsInfoBO.setStatus(LogisticsStatusEnum.RECEIVED.getCode());
        updateRouteStatus(logisticsOrderDO, logisticsInfoBO);
        // 4.更新订单物流信息，参照之前的写法
        refreshLogisticsAndReceivedOrder(orderDO, null, logisticsInfoBO);
        // 5.生成患者续方提醒待办（第一个签收的是健康用品）
        createXuFangPatientBacklog(orderSn, operateUserId);
        return ManualReceiveOrderResponse.builder().receiveOrderSuccess(Boolean.TRUE).build();
    }

    /**
     * 生成续方提醒患者待办
     */
    private void createXuFangPatientBacklog(String orderSn, Long operateUserId) {
        try {
            // 重新查询最新修改之后的数据
            OrderDO orderDO = orderService.findByOrderSn(orderSn);
            log.info("生成续方提醒待办（校验第一个签收的是健康用品）, orderDO:{}, operateUserId:{}", JSONObject.toJSONString(orderDO), operateUserId);
            List<OrderDO> subOrderList = orderService.findSubOrdersByParentOrderSn(orderDO.getParentOrderSn());
            // 过滤已完成数据，并找出最早签收时间的数据
            OrderDO minReceiveSubOrderDO = subOrderList.stream().filter(s -> ObjectUtil.equals(OrderStatusEnum.FINISHED.getCode(), s.getOrderStatus())).min(Comparator.comparing(OrderDO::getReceiverTime)).orElse(null);
            log.info("获取最早签收的数据，minReceiveSubOrderDO:{}", JSONObject.toJSONString(minReceiveSubOrderDO));
            if (subOrderList.size() > 1 && minReceiveSubOrderDO != null && ObjectUtil.equals(orderDO.getOrderSn(), minReceiveSubOrderDO.getOrderSn())) {
                // 说明这次签收是第一次签收，判断一下是否是健康用品
                List<OrderItemPrescriptionDO> prescriptionDOList = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderDO.getOrderSn());
                OrderItemPrescriptionDO orderItemPrescriptionDO = prescriptionDOList.stream().filter(p -> ObjectUtil.equals(ProductTypeEnum.HEALTH.getCode(), p.getProductType())).findFirst().orElse(null);
                if (orderItemPrescriptionDO != null) {
                    // 说明是健康用品（生成）
                    String businessSn = orderItemPrescriptionDO.getBusinessSn();
                    PrescriptionInstanceRelation prescriptionInstanceRelation = recommendRemotePlus.queryByInstanceSn(businessSn);
                    if (ObjectUtil.isNull(prescriptionInstanceRelation)) {
                        log.error("通过业务SN查询不到对应的子处方信息，businessSn:{}", businessSn);
                        return;
                    }
                    patientBacklogHandler.sendCreateXuFangRemindPatientBacklogMq(operateUserId, prescriptionInstanceRelation.getParentSn(), "");
                }
            }
        } catch (Exception e) {
            log.error("生成续方提醒患者待办ERROR, e:", e);
        }
    }

    /**
     * 订单状态校验,用于及时发现订单流转过程中,因为业务异常导致订单状态卡主,不能及时流转的问题
     *
     * @author liuqiuyi
     * @date 2025/5/25 21:27
     */
    @Override
    public void orderStatusExceptionCheck() {
        log.info("开始筛查订单状态异常的数据");
        List<OrderDO> orderDOList = orderService.orderStatusExceptionCheck(orderConfig.getCheckOrderSubStatusList());
        if (CollectionUtil.isEmpty(orderDOList)) {
            return;
        }
        // 筛选出正常暂停推送的订单,不属于问题数据
        orderDOList.removeIf(orderDO -> ObjectUtil.equals(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK.getCode(), orderDO.getOrderSubStatus())
                && RedisUtil.hashOps().hexist(ORDER_AUDIT_CONTROL_KEY, orderDO.getOrderSn()));
        if (CollectionUtil.isEmpty(orderDOList)) {
            return;
        }
        // 发送企微告警
        String errorOrderSnStr = orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.joining(","));
        qiWeiMessageUtil.sendQwMessage(null, QiWeiMessageUtil.ORDER_STATUS_EXCEPTION, errorOrderSnStr);
        // 打印日志
        String allErrorOrderSnStr = orderDOList.stream()
                .map(orderDO -> String.format(ORDER_ERROR_MSG, orderDO.getOrderSn(), DateUtils.dateToStr(orderDO.getCreatedAt(), DateUtils.YY_MM_DD_HH_MM_SS), OrderStatusEnum.getNameByCode(orderDO.getOrderSubStatus())))
                .collect(Collectors.joining());
        log.error("订单状态异常,详细信息为:{}", allErrorOrderSnStr);
    }
}
