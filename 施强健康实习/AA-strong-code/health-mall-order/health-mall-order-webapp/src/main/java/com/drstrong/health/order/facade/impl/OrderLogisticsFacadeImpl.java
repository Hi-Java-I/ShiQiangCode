package com.drstrong.health.order.facade.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.assistant.enums.BussinessTypeEnum;
import com.drstrong.health.common.enums.DosageTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mongodb.ILogisticsRouteOrderMongoRepository;
import com.drstrong.health.order.dao.mongodb.mongodo.LogisticsRouteOrderEntity;
import com.drstrong.health.order.dao.mongodb.mongodo.OrderRoute;
import com.drstrong.health.order.dao.mybatis.OrderItemPrescriptionMapper;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.facade.IOrderLogisticsFacade;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.old.order.OrderReceiverVO;
import com.drstrong.health.order.model.response.order.ManualReceiveOrderResponse;
import com.drstrong.health.order.model.vo.DeliveryTraceInfoVO;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.drstrong.health.order.model.vo.OrderLogisticsVO;
import com.drstrong.health.order.remote.outer.PrescriptionRemoteService;
import com.drstrong.health.order.remote.outer.plus.PostSale2OrderPlusService;
import com.drstrong.health.order.remote.outer.plus.ProductRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.product.util.DateUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 订单物流功能类
 * @author: Mars
 * @date: 2021/12/27 21:16
 */
@Slf4j
@Component
public class OrderLogisticsFacadeImpl implements IOrderLogisticsFacade {

    @Autowired
    private ILogisticsOrderService logisticsOrderService;

    @Autowired
    private IOrderReceiverService orderReceiverService;

    @Autowired
    private ILogisticsCompanyService logisticsCompanyService;

    @Autowired
    private ILogisticsRouteOrderMongoRepository logisticsRouteOrderMongoRepository;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderBusinessService orderBusinessService;

    @Resource
    private OrderItemPrescriptionMapper orderItemPrescriptionMapper;

    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    PostSale2OrderPlusService postSale2OrderPlusService;

    @Resource
    private ProductRemotePlusService productRemotePlusService;

    @Resource
    private PrescriptionRemoteService prescriptionRemoteService;

    @Override
    public OrderLogisticsVO getLogisticsDetail(String orderSn) {
        // 1、获取物流公司和物流单号信息
        String logisticsCompanyName = null;
        String deliveryId = null;

        LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
        if (Objects.nonNull(logisticsOrder)) {
            LogisticsCompanyDO logisticsCompany = logisticsCompanyService.getLogisticsCompanyById(logisticsOrder.getLogisticsCompanyId());
            logisticsCompanyName = logisticsCompany.getName(); // 物流公司名称
            deliveryId = logisticsOrder.getDeliveryId(); // 物流单号
        }
        // 2、获取收货地址信息
        String address = getAddress(orderSn);

        // 3、获取物流路由列表信息
        List<DeliveryTraceInfoVO> traces = getTrace(orderSn);
        return new OrderLogisticsVO().setOrderSn(orderSn)
                .setLogisticsCompanyName(logisticsCompanyName)
                .setDeliveryId(deliveryId)
                .setAddress(address)
                .setTraces(traces);
    }

    @Override
    public List<OrderLogisticsInfoVO> getLogisticsDetailByOrderSnList(List<String> orderSnList) {
        List<OrderLogisticsInfoVO> orderLogisticsVOList = Lists.newArrayList();
        if (CollectionUtil.isEmpty(orderSnList)) {
            return orderLogisticsVOList;
        }
        List<LogisticsOrderDO> logisticsOrderDOList = logisticsOrderService.getLogisticsOrderByOrderSnList(orderSnList);
        Map<String, LogisticsOrderDO> logisticsOrderDOMap = Maps.newHashMap();
        Map<Long, LogisticsCompanyDO> logisticsCompanyDOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(logisticsOrderDOList)) {
            logisticsOrderDOMap.putAll(logisticsOrderDOList.stream().collect(Collectors.toMap(LogisticsOrderDO::getOrderSn, dto -> dto, (v1, v2) -> v2)));
            List<LogisticsCompanyDO> logisticsCompanyDOList = logisticsCompanyService.getLogisticsCompanyByIds(logisticsOrderDOList.stream().map(LogisticsOrderDO::getLogisticsCompanyId).collect(Collectors.toSet()));
            if (CollectionUtil.isNotEmpty(logisticsCompanyDOList)) {
                logisticsCompanyDOMap.putAll(logisticsCompanyDOList.stream().collect(Collectors.toMap(LogisticsCompanyDO::getId, Function.identity())));
            }
        }
        HashMap<String, List<OrderLogisticsInfoVO.OrderRouteInfo>> deliveryTraceInfoVOMap = getTraceList(orderSnList);
        // 批量查询orderSn对应的父订单对应的oms_order_receiver
        for (String orderSn : orderSnList) {
            LogisticsOrderDO logisticsOrderDO = logisticsOrderDOMap.get(orderSn);
            String deliveryId = null;
            String logisticsCompanyName = null;
            if (Objects.nonNull(logisticsOrderDO)) {
                deliveryId = logisticsOrderDO.getDeliveryId();
                LogisticsCompanyDO logisticsCompanyDO = logisticsCompanyDOMap.get(logisticsOrderDO.getLogisticsCompanyId());
                if (Objects.nonNull(logisticsCompanyDO)) {
                    logisticsCompanyName = logisticsCompanyDO.getName();
                }
            }
            List<OrderLogisticsInfoVO.OrderRouteInfo> orderRouteInfoList = deliveryTraceInfoVOMap.get(orderSn);

            OrderLogisticsInfoVO orderLogisticsVO = OrderLogisticsInfoVO.builder()
                    .orderSn(orderSn)
                    .deliveryId(deliveryId)
                    .logisticsCompanyName(logisticsCompanyName)
                    .orderRouteInfoList(orderRouteInfoList)
                    .build();
            orderLogisticsVOList.add(orderLogisticsVO);
        }
        return orderLogisticsVOList;
    }

    private OrderReceiverVO builderOrderReceiverVO(OrderReceiverDO orderReceiverDO) {
        return OrderReceiverVO.builder()
                .receiver(orderReceiverDO.getReceiverName())
                .phone(orderReceiverDO.getPhone())
                .province(orderReceiverDO.getProvince())
                .city(orderReceiverDO.getCity())
                .county(orderReceiverDO.getCounty())
                .addr(orderReceiverDO.getDetailAddress())
                .build();
    }

    /**
     * 查询子订单列表的物流信息(同一处方类型的订单)
     *
     * @param orderIdList 订单ID列表
     * @return
     */
    @Override
    public List<OrderLogisticsInfoVO> getOrderlogisticsDetailInfoList(List<Long> orderIdList) {
        if (CollectionUtil.isEmpty(orderIdList)) {
            return Lists.newArrayList();
        }
        List<OrderDO> orderDOList = orderService.findByOrderIds(orderIdList);
        if (CollectionUtil.isEmpty(orderDOList)) {
            return Lists.newArrayList();
        }
        Map<String, OrderDO> orderDOMap = orderDOList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        Map<String, List<OrderItemDO>> orderItemDOMap = Maps.newHashMap();
        Map<String, List<OrderItemPrescriptionDO>> orderItemPrescriptionDOMap = Maps.newHashMap();
        Map<Long, OrderPrescriptionDO> businessIdAndOrderPrescriptionDOMap = Maps.newHashMap();
        // 通过orderSnList去查询父订单编号，来查找对应的收货信息
        // 如果查出来的父订单编号为0，那就说明他就是父订单，直接拿他的订单编号来查询
        // 查询 oms_order_receiver 表
        Map<String, OrderReceiverDO> orderReceiverDOMap = orderReceiverService.findReceiverByOrderSns(
                orderDOList.stream().map(OrderDO::getParentOrderSn).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(OrderReceiverDO::getOrderSn, orderReceiverDO -> orderReceiverDO));
        orderDOList.forEach(orderDO -> {
            if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
                //协定方
                LambdaQueryWrapper<OrderItemPrescriptionDO> queryWrapper = new LambdaQueryWrapper<OrderItemPrescriptionDO>()
                        .eq(OrderItemPrescriptionDO::getBusinessType, PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())
                        .in(OrderItemPrescriptionDO::getOrderSn, orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toSet()))
                        .eq(OrderItemPrescriptionDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
                List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionMapper.selectList(queryWrapper);
                orderItemPrescriptionDOMap.putAll(orderItemPrescriptionDOList.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getOrderSn)));
                List<OrderPrescriptionDO> orderPrescriptionDOList = orderPrescriptionService.findByBusinessIdsAndType(orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet()), PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                businessIdAndOrderPrescriptionDOMap.putAll(orderPrescriptionDOList.stream().collect(Collectors.toMap(OrderPrescriptionDO::getBusinessId, dto -> dto, (v1, v2) -> v1)));
            } else if (!OrderTypeEnum.isChineseMedicineType(orderDO.getOrderType())) {
                //非中药
                List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
                orderItemDOMap.putAll(orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn)));
            }
        });
        List<OrderLogisticsInfoVO> orderLogisticsVOList = getLogisticsDetailByOrderSnList(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
        //获取协定方图片
        Set<String> businessCodes = businessIdAndOrderPrescriptionDOMap.values().stream().filter(s -> s.getBusinessType().equals(PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())).map(OrderPrescriptionDO::getBusinessCode).collect(Collectors.toSet());
        Map<String, String> urlMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(businessCodes)) {
            urlMap.putAll(prescriptionRemoteService.batchQueryXdfImage(Lists.newArrayList(businessCodes)).getData().iterator().next());
        }
        for (OrderLogisticsInfoVO orderLogisticsVO : orderLogisticsVOList) {
            OrderDO orderDO = orderDOMap.get(orderLogisticsVO.getOrderSn());
            OrderReceiverDO orderReceiverDO = orderReceiverDOMap.get(orderDO.getParentOrderSn());
            if (Objects.nonNull(orderReceiverDO)) {
                OrderReceiverVO orderReceiverVO = builderOrderReceiverVO(orderReceiverDO);
                orderLogisticsVO.setOrderReceiverVO(orderReceiverVO);
            }
            orderLogisticsVO.setOrderId(orderDO.getId());
            orderLogisticsVO.setOrderType(orderDO.getOrderType());
            if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
                List<OrderItemPrescriptionDO> orderItemPrescriptionDOS = orderItemPrescriptionDOMap.get(orderLogisticsVO.getOrderSn());
                if (CollectionUtil.isNotEmpty(orderItemPrescriptionDOS)) {
                    OrderPrescriptionDO orderPrescriptionDO = businessIdAndOrderPrescriptionDOMap.get(orderItemPrescriptionDOS.iterator().next().getBusinessId());
                    if (Objects.nonNull(orderPrescriptionDO)) {
                        orderLogisticsVO.setSkuInfoList(Lists.newArrayList(OrderLogisticsInfoVO.OrderSkuInfo.builder()
                                .skuPrice(BigDecimalUtil.F2Y(orderDO.getProductTotalAmount().longValue()))
                                .url(urlMap.get(orderPrescriptionDO.getBusinessCode()))
                                .skuName(orderPrescriptionDO.getBusinessDesc()).build()));
                    }
                }
            } else if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
                orderLogisticsVO.setSkuInfoList(Lists.newArrayList(OrderLogisticsInfoVO.OrderSkuInfo.builder()
                        .skuPrice(BigDecimalUtil.F2Y(orderDO.getProductTotalAmount().longValue()))
                        .url(productRemotePlusService.getChinesefDefaultImage(DosageTypeEnum.DISPENSING_GRANULES.getType()))
                        .skuName("中药处方").build()));
            } else {
                List<OrderItemDO> orderItemDOList = orderItemDOMap.get(orderDO.getOrderSn());
                if (CollectionUtil.isNotEmpty(orderItemDOList)) {
                    List<OrderLogisticsInfoVO.OrderSkuInfo> orderSkuInfoList = Lists.newArrayList();
                    for (OrderItemDO orderItemDO : orderItemDOList) {
                        orderSkuInfoList.add(OrderLogisticsInfoVO.OrderSkuInfo.builder()
                                .skuName(orderItemDO.getSkuName())
                                .url(orderItemDO.getMasterImageUrl())
                                .skuPrice(BigDecimalUtil.F2Y(orderItemDO.getOneSkuPayAmount().longValue()))
                                .quantity(orderItemDO.getQuantity().longValue()).build());
                    }
                    orderLogisticsVO.setSkuInfoList(orderSkuInfoList);
                }
            }
        }
        return orderLogisticsVOList.stream().sorted(Comparator.comparingLong(OrderLogisticsInfoVO::getOrderId)).collect(Collectors.toList());
    }

    private HashMap<String, List<OrderLogisticsInfoVO.OrderRouteInfo>> getTraceList(List<String> orderSnList) {
        HashMap<String, List<OrderLogisticsInfoVO.OrderRouteInfo>> deliveryTraceInfoVOMap = Maps.newHashMap();
        List<LogisticsRouteOrderEntity> logisticsRouteOrderEntityList = logisticsRouteOrderMongoRepository.getByOrderSnListOrderByCreatedAtDesc(orderSnList);
        if (CollectionUtil.isNotEmpty(logisticsRouteOrderEntityList)) {
            for (LogisticsRouteOrderEntity logisticsRouteOrderEntity : logisticsRouteOrderEntityList) {
                List<OrderRoute> orderRoutes = logisticsRouteOrderEntity.getOrderRoutes();
                if (CollectionUtil.isNotEmpty(orderRoutes)) {
                    List<OrderLogisticsInfoVO.OrderRouteInfo> deliveryTraceInfoVOList = orderRoutes.stream().map(this::buildOrderRouteInfo).collect(Collectors.toList());
                    deliveryTraceInfoVOList.sort(Comparator.comparing(OrderLogisticsInfoVO.OrderRouteInfo::getCreatedAt).reversed());
                    deliveryTraceInfoVOMap.put(logisticsRouteOrderEntity.getOrderSn(), deliveryTraceInfoVOList);
                }
            }
        }
        return deliveryTraceInfoVOMap;
    }

    private OrderLogisticsInfoVO.OrderRouteInfo buildOrderRouteInfo(OrderRoute orderRoute) {
        return OrderLogisticsInfoVO.OrderRouteInfo.builder()
                .status(orderRoute.getStatus())
                .statusName(LogisticsStatusEnum.getNameByCode(orderRoute.getStatus()))
                .content(orderRoute.getContent())
                .createdAt(orderRoute.getCreatedAt())
                .build();
    }


    private List<DeliveryTraceInfoVO> getTrace(String orderSn) {
        LogisticsRouteOrderEntity logisticsRouteOrderEntity = logisticsRouteOrderMongoRepository.getByOrderSnOrderByCreatedAtDesc(orderSn);
        if (Objects.nonNull(logisticsRouteOrderEntity)) {
            List<OrderRoute> orderRoutes = logisticsRouteOrderEntity.getOrderRoutes();
            if (CollectionUtil.isNotEmpty(orderRoutes)) {
                List<DeliveryTraceInfoVO> collect = orderRoutes.stream().map(this::buildDeliveryTraceInfo).collect(Collectors.toList());
                collect.sort(Comparator.comparing(DeliveryTraceInfoVO::getOpeTime).reversed());
                return collect;
            }
        }
        return Collections.emptyList();
    }

    private String getAddress(String orderSn) {
        String parentOrderSn = orderService.getParentOrderSn(orderSn, null);
        OrderReceiverDO orderReceiver = orderReceiverService.findReceiverByOrderSn(parentOrderSn);
        return orderReceiver.getProvince() + orderReceiver.getCity() + orderReceiver.getCounty() + orderReceiver.getDetailAddress();
    }

    private DeliveryTraceInfoVO buildDeliveryTraceInfo(OrderRoute orderRoute) {
        String title = orderRoute.getStatus() > 0 ? LogisticsStatusEnum.getNameByCode(orderRoute.getStatus()) : StringUtils.EMPTY;
        return DeliveryTraceInfoVO.builder()
                .opeTitle(title)
                .opeRemark(orderRoute.getContent())
                .opeTime(DateUtils.dateToLocalDateTime(orderRoute.getCreatedAt()))
                .build();
    }

    /**
     * 校验是否可以手动确认收货
     *
     * @param orderSn 子订单编号
     * @param userId  用户id
     * @author liuqiuyi
     * @date 2023/11/13 16:45
     */
    @Override
    public ManualReceiveOrderResponse checkManualReceiveOrder(String orderSn, Long userId) {
        // 1.判断订单是否存在，且属于当前登录人
        OrderDO orderDO = orderService.findByOrderSn(orderSn);
        if (ObjectUtil.isNull(orderDO) || ObjectUtil.notEqual(orderDO.getUserId(), userId)) {
            log.error("当前订单不存在，或者不属于当前用户，订单编号：{}，获取的用户id为：{}", orderSn, userId);
            return ManualReceiveOrderResponse.builder().receiveOrderSuccess(Boolean.FALSE).errorMsg("当前订单不存在或无权限操作").build();
        }
        // 2.判断状态
        if (ObjectUtil.equal(OrderStatusEnum.FINISHED.getCode(), orderDO.getOrderStatus())) {
            return ManualReceiveOrderResponse.builder().receiveOrderSuccess(Boolean.FALSE).errorMsg("订单物流已签收，请勿重复操作").build();
        } else if (orderDO.getOrderStatus() < OrderStatusEnum.WAIT_RECEIVING.getCode() || ObjectUtil.equal(orderDO.getOrderStatus(), OrderStatusEnum.CANCELED.getCode())) {
            log.warn("订单状态为：{}，不能手动签收，订单编号为：{}", orderDO.getOrderStatus(), orderDO.getOrderSn());
            return ManualReceiveOrderResponse.builder().receiveOrderSuccess(Boolean.FALSE).errorMsg("当前订单状态不能进行手动签收").build();
        }
        // 3.判断是否存在未结束的售后单
        Boolean hasUnfinishedSale = postSale2OrderPlusService.checkOrderHasUnfinishedSale(orderSn);
        if (Objects.equals(Boolean.TRUE, hasUnfinishedSale)) {
            return ManualReceiveOrderResponse.builder().receiveOrderSuccess(Boolean.FALSE).errorMsg("当前订单存在未结束的售后单,不能进行签收").build();
        }
        return ManualReceiveOrderResponse.builder().receiveOrderSuccess(Boolean.TRUE).build();
    }

    /**
     * 手动确认收货
     *
     * @param orderSn 子订单编号
     * @param userId  用户id
     * @author liuqiuyi
     * @date 2023/11/14 9:36
     */
    @Override
    public ManualReceiveOrderResponse manualReceiveOrder(String orderSn, Long userId) {
        // 1.校验订单状态
        ManualReceiveOrderResponse manualReceiveOrderResponse = checkManualReceiveOrder(orderSn, userId);
        if (Objects.equals(Boolean.FALSE, manualReceiveOrderResponse.getReceiveOrderSuccess())) {
            return manualReceiveOrderResponse;
        }
        // 2.手动确认收货
        manualReceiveOrderResponse = orderBusinessService.manualReceiveOrder(orderSn, userId);
        log.info("订单物流手动签收完成，订单编号为：{}", orderSn);
        return manualReceiveOrderResponse;
    }

    /**
     * 获取订单最新物流状态
     *
     * @param orderIdList
     * @return
     */
    @Override
    public Map<Long, String> getOrderTraceInfo(List<Long> orderIdList) {
        List<OrderDO> orderDOS = orderService.findByOrderIds(orderIdList);
        Map<Long, String> result = Maps.newHashMap();
        if (CollectionUtil.isEmpty(orderDOS)) {
            return result;
        }
        List<LogisticsRouteOrderEntity> byOrderSnListOrderByCreatedAtDesc = logisticsRouteOrderMongoRepository.getByOrderSnListOrderByCreatedAtDesc(orderDOS.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
        if (CollectionUtil.isNotEmpty(byOrderSnListOrderByCreatedAtDesc)) {
            for (LogisticsRouteOrderEntity logisticsRouteOrderEntity : byOrderSnListOrderByCreatedAtDesc) {
                List<OrderRoute> orderRoutes = logisticsRouteOrderEntity.getOrderRoutes();
                if (CollectionUtil.isEmpty(orderRoutes)) {
                    continue;
                }
                String title = orderRoutes.get(0).getStatus() > 0 ? LogisticsStatusEnum.getNameByCode(orderRoutes.get(0).getStatus()) : StringUtils.EMPTY;
                result.put(logisticsRouteOrderEntity.getOrderId(), title);
            }
        }
        return result;
    }
}
