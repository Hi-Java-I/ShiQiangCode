package com.drstrong.health.order.facade.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.facade.AssistantOrderFacade;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import com.drstrong.health.order.model.response.order.AssistantOrderInfoResponse;
import com.drstrong.health.order.service.ILogisticsCompanyService;
import com.drstrong.health.order.service.ILogisticsOrderService;
import com.drstrong.health.order.service.IOrderItemPrescriptionService;
import com.drstrong.health.order.service.IOrderItemService;
import com.drstrong.health.order.service.IOrderService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * 提供给销售端调用的远程接口
 *
 * @author liuqiuyi
 * @date 2022/8/23 15:24
 */
@Slf4j
@Service
public class AssistantOrderFacadeImpl implements AssistantOrderFacade {

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private ILogisticsCompanyService logisticsCompanyService;

    @Resource
    IOrderItemPrescriptionService orderItemPrescriptionService;

    /**
     * 根据处方编号查询销售端订单基本信息
     *
     * @param businessIds 业务 id 集合
     * @return 订单基本信息
     * @author liuqiuyi
     * @date 2022/8/23 15:23
     */
    @Deprecated
    @Override
    public List<AssistantOrderInfoResponse> listByBusinessIds(Set<Long> businessIds) {
        if (CollectionUtils.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByBusinessIds(businessIds);
        return getAssistantOrderInfoResponseList(orderItemDOList);
    }

    private List<AssistantOrderInfoResponse> getAssistantOrderInfoResponseList(List<OrderItemDO> orderItemDOList) {
        if (CollectionUtils.isEmpty(orderItemDOList)) {
            return Lists.newArrayList();
        }
        Map<String, List<OrderItemDO>> orderItemDOMap = orderItemDOList.stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
        List<OrderDO> orderDOList = orderService.findByOrderSnList(orderItemDOList.stream().map(OrderItemDO::getOrderSn).distinct().collect(Collectors.toList()));
        List<LogisticsOrderDO> logisticsOrderDOList = logisticsOrderService.getLogisticsOrderByOrderSnList(orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
        Map<String, LogisticsOrderDO> orderSnAndLogisticsOrderDOMap = logisticsOrderDOList.stream().collect(toMap(LogisticsOrderDO::getOrderSn, dto -> dto, (v1, v2) -> v2));
        List<LogisticsCompanyDO> logisticsCompanyDOList = logisticsCompanyService.getLogisticsCompanyByIds(logisticsOrderDOList.stream().map(LogisticsOrderDO::getLogisticsCompanyId).collect(Collectors.toSet()));
        Map<Long, LogisticsCompanyDO> logisticsCompanyDOMap = logisticsCompanyDOList.stream().collect(toMap(LogisticsCompanyDO::getId, Function.identity()));
        List<AssistantOrderInfoResponse> assistantOrderInfoResponseList = Lists.newArrayListWithCapacity(orderDOList.size());
        for (OrderDO orderDO : orderDOList) {
            if (OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(orderDO.getOrderType())) {
                continue;
            }
            List<OrderItemDO> itemDOList = orderItemDOMap.get(orderDO.getOrderSn());
            AssistantOrderInfoResponse orderInfoResponse = AssistantOrderInfoResponse.builder()
                    .orderId(orderDO.getId())
                    .orderSn(orderDO.getOrderSn())
                    .businessIdList(itemDOList.stream().map(OrderItemDO::getBusinessId).distinct().collect(Collectors.toList()))
                    .reviewContent(orderDO.getReviewContent())
                    .orderType(orderDO.getOrderType())
                    .orderStatus(orderDO.getOrderStatus())
                    .orderStatusName(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()))
                    .orderSubStatus(orderDO.getOrderSubStatus())
                    .orderSubStatusName(OrderStatusEnum.getNameByCode(orderDO.getOrderSubStatus()))
                    .orderCreateTime(orderDO.getCreatedAt())
                    .paymentTime(!orderDO.getPayStatus().equals(PayStatusEnum.NOT_PAID.getCode()) ? orderDO.getPaymentTime() : null)
                    .build();
            if (Objects.nonNull(orderSnAndLogisticsOrderDOMap.get(orderDO.getOrderSn()))) {
                LogisticsOrderDO logisticsOrderDO = orderSnAndLogisticsOrderDOMap.get(orderDO.getOrderSn());
                orderInfoResponse.setLogisticsCompanyId(logisticsOrderDO.getLogisticsCompanyId());
                orderInfoResponse.setDeliveryId(logisticsOrderDO.getDeliveryId());
                orderInfoResponse.setRouteStatus(logisticsOrderDO.getRouteStatus());
                orderInfoResponse.setRouteStatusName(LogisticsStatusEnum.getNameByCode(logisticsOrderDO.getRouteStatus()));
                if (Objects.nonNull(logisticsCompanyDOMap.get(logisticsOrderDO.getLogisticsCompanyId()))) {
                    orderInfoResponse.setLogisticsCompanyName(logisticsCompanyDOMap.get(logisticsOrderDO.getLogisticsCompanyId()).getName());
                }
            }
            assistantOrderInfoResponseList.add(orderInfoResponse);
        }
        return assistantOrderInfoResponseList;
    }

    @Override
    public List<AssistantOrderInfoResponse> listByBusinessSnList(Set<String> businessSnList) {
        if (CollectionUtils.isEmpty(businessSnList)) {
            return Lists.newArrayList();
        }
        log.info("根据处方编号查询订单信息的入参：{}", JSONUtil.toJsonStr(businessSnList));
        List<String> orderSnList = orderItemPrescriptionService.listByBusinessSnList(businessSnList).stream().map(OrderItemPrescriptionDO::getOrderSn).distinct().collect(Collectors.toList());
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSns(orderSnList);
        return getAssistantOrderInfoResponseList(orderItemDOList);
    }

    /**
     * 根据订单 id 获取订单信息
     *
     * @param orderId 订单 id
     * @return 订单基本信息
     * @author liuqiuyi
     * @date 2022/8/25 10:20
     */
    @Override
    public AssistantOrderInfoResponse getOrderInfoByOrderId(Long orderId) {
        OrderDO orderDO = orderService.findByOrderId(orderId);
        if (Objects.isNull(orderDO)) {
            return null;
        }
        AssistantOrderInfoResponse assistantOrderInfoResponse = new AssistantOrderInfoResponse();
        assistantOrderInfoResponse.setOrderType(orderDO.getOrderType());
        assistantOrderInfoResponse.setOrderId(orderDO.getId());
        assistantOrderInfoResponse.setOrderSn(orderDO.getOrderSn());
        assistantOrderInfoResponse.setOrderStatus(orderDO.getOrderStatus());
        assistantOrderInfoResponse.setOrderStatusName(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()));
        assistantOrderInfoResponse.setOrderSubStatus(orderDO.getOrderSubStatus());
        assistantOrderInfoResponse.setOrderSubStatusName(OrderStatusEnum.getNameByCode(orderDO.getOrderSubStatus()));
        assistantOrderInfoResponse.setOrderCreateTime(orderDO.getCreatedAt());
        return assistantOrderInfoResponse;
    }

    /**
     * 根据订单 id 获取订单信息
     * <p/>一些老业务中需要使用订单id查询，新业务建议使用 orderSn
     *
     * @param orderIds 订单id
     * @author liuqiuyi
     * @date 2024/4/9 10:10
     */
    @Override
    public List<AssistantOrderInfoResponse> listOrderInfoByOrderIds(Set<Long> orderIds) {
        List<OrderDO> orderDOList = orderService.findByOrderIds(Lists.newArrayList(orderIds));
        if (CollUtil.isEmpty(orderDOList)) {
            log.info("根据订单id未查询到订单信息，订单id为：{}", JSONUtil.toJsonStr(orderIds));
            return Lists.newArrayList();
        }
        // 1.查询订单物流信息
        List<String> orderSnList = orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        Map<String, LogisticsOrderDO> orderSnLogisticsOrderDoMap = logisticsOrderService.getLogisticsOrderByOrderSnList(orderSnList).stream().collect(toMap(LogisticsOrderDO::getOrderSn, dto -> dto, (v1, v2) -> v1));
        // 2.组装数据
        return orderDOList.stream().map(orderDO -> {
            LogisticsOrderDO logisticsOrderDO = orderSnLogisticsOrderDoMap.getOrDefault(orderDO.getOrderSn(), new LogisticsOrderDO());
            return AssistantOrderInfoResponse.builder()
                    .orderId(orderDO.getId())
                    .orderSn(orderDO.getOrderSn())
                    .reviewContent(orderDO.getReviewContent())
                    .orderStatus(orderDO.getOrderStatus())
                    .orderStatusName(OrderStatusEnum.getNameByCode(orderDO.getOrderStatus()))
                    .orderSubStatus(orderDO.getOrderSubStatus())
                    .orderSubStatusName(OrderStatusEnum.getNameByCode(orderDO.getOrderSubStatus()))
                    .orderCreateTime(orderDO.getCreatedAt())
                    .paymentTime(orderDO.getPaymentTime())
                    .logisticsCompanyName(LogisticsCompanyEnum.getNameById(logisticsOrderDO.getLogisticsCompanyId()))
                    .deliveryId(logisticsOrderDO.getDeliveryId())
                    .build();
        }).collect(Collectors.toList());
    }
}
