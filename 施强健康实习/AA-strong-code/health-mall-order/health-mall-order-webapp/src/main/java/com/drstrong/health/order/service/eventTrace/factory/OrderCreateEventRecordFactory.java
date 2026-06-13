package com.drstrong.health.order.service.eventTrace.factory;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.feign.IAdAssistantFeignClient;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.order.SubmitOrderDTO;
import com.drstrong.health.order.properties.EventUserProperties;
import com.drstrong.health.order.remote.outer.plus.FinanceRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.IncentiveBusinessRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.service.eventTrace.ICalculateService;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/9/10 14:50
 */
@Slf4j
public class OrderCreateEventRecordFactory extends AbstractOrderEventRecordFactory implements BusinessEventRecordFactory {

    private SubmitOrderDTO submitOrderDTO;
    private EventUserProperties eventUserProperties;
    private IAdAssistantFeignClient adAssistantFeignClient;
    private UserRemotePlusService userRemotePlusService;
    private IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus;
    private ICalculateService calculateService;
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    public OrderCreateEventRecordFactory(SubmitOrderDTO submitOrderDTO, EventUserProperties eventUserProperties, IAdAssistantFeignClient adAssistantFeignClient, UserRemotePlusService userRemotePlusService, IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus, ICalculateService calculateService, FinanceRemoteApiPlus financeRemoteApiPlus) {
        this.submitOrderDTO = submitOrderDTO;
        this.eventUserProperties = eventUserProperties;
        this.adAssistantFeignClient = adAssistantFeignClient;
        this.userRemotePlusService = userRemotePlusService;
        this.incentiveBusinessRemoteApiPlus = incentiveBusinessRemoteApiPlus;
        this.calculateService = calculateService;
        this.financeRemoteApiPlus = financeRemoteApiPlus;
    }

    /**
     * 根据事件类型生成工单相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            List<OrderDO> subOrderDOList = submitOrderDTO.getSubOrderDOList();
            List<OrderDO> finalSubList = CollectionUtil.isNotEmpty(subOrderDOList) ? subOrderDOList.stream().filter(o -> !Objects.equals(o.getOrderType(), OrderTypeEnum.VIRTUAL_ORDER.getCode())).collect(Collectors.toList()) : new ArrayList<>();
            log.info("开始处理订单创建埋点,combineOrderSn={}, subOrderDOList={}", submitOrderDTO.getCombineOrderSn(), finalSubList);

            if (CollectionUtil.isEmpty(finalSubList)) {
                log.info("开始处理订单创建埋点，子订单为空，结束");
                return businessEventRecordAddRequests;
            }
            Map<String, List<OrderItemDO>> orderItemMap = submitOrderDTO.getOrderItemDOList().stream().collect(Collectors.groupingBy(OrderItemDO::getOrderSn));
            List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList = submitOrderDTO.getOmsOrderSkuIncentivePolicyDOList();
            Map<String, List<OmsOrderSkuIncentivePolicyDO>> orderSkuIncentivePolicyMap = omsOrderSkuIncentivePolicyDOList.stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getOrderSn));
            Map<String, Long> policySerialNumberMap = getPolicySerialNumberMap(omsOrderSkuIncentivePolicyDOList);

            for (OrderDO orderDO : finalSubList) {
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList = orderSkuIncentivePolicyMap.get(orderDO.getOrderSn());
                List<OrderItemDO> orderItemList = orderItemMap.get(orderDO.getOrderSn());
                processOrder(orderDO, businessEventRecordAddRequests, omsOrderSkuIncentivePolicyList, orderItemList, policySerialNumberMap);
            }

            log.info("订单创建埋点处理结束：共生成埋点事件记录 businessEventRecordAddRequests:{}", JSON.toJSONString(businessEventRecordAddRequests));
        } catch (Exception e) {
            log.error("处理处方创建订单埋点失败", e);
        }

        return businessEventRecordAddRequests;
    }

    private void processOrder(OrderDO orderDO, List<BusinessEventRecordAddRequest> eventRecords, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, List<OrderItemDO> orderItems, Map<String, Long> policySerialNumberMap) {

        List<OmsOrderSkuIncentivePolicyDO> recommendPolicies = distinctRecommendPolicies(filterPolicies(omsOrderSkuIncentivePolicyList, policy -> policy.getSourceType() == 4), policySerialNumberMap);
        List<OmsOrderSkuIncentivePolicyDO> chinesePolicies = distinctPolicies(filterPolicies(omsOrderSkuIncentivePolicyList, policy -> policy.getBusinessType() == 2));
        List<OmsOrderSkuIncentivePolicyDO> otherPolicies = filterPolicies(omsOrderSkuIncentivePolicyList, policy -> policy.getSourceType() != 4 && policy.getBusinessType() != 2);

        List<OmsOrderSkuIncentivePolicyDO> result = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(chinesePolicies)) {
            result.addAll(chinesePolicies);
        }
        if (CollectionUtil.isNotEmpty(recommendPolicies)) {
            result.addAll(recommendPolicies);
        }
        if (CollectionUtil.isNotEmpty(otherPolicies)) {
            result.addAll(otherPolicies);
        }
        handleEvent(eventRecords, orderDO, result, orderItems);

    }

    private void handleEvent(List<BusinessEventRecordAddRequest> eventRecords, OrderDO orderDO, List<OmsOrderSkuIncentivePolicyDO> policies, List<OrderItemDO> orderItems) {
        handle(eventRecords, orderDO, policies, orderItems, EventTraceConstant.RECOMMEND_TRACE_TYPE_ORDER_CREAT,
                eventUserProperties, adAssistantFeignClient, userRemotePlusService, incentiveBusinessRemoteApiPlus, calculateService, false, financeRemoteApiPlus);
    }
}
