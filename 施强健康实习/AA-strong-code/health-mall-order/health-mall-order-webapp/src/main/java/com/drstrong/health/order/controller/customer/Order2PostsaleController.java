package com.drstrong.health.order.controller.customer;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.dao.mybatis.OrderItemMapper;
import com.drstrong.health.order.facade.ICmsOrderFacade;
import com.drstrong.health.order.facade.IOrderDeptFacade;
import com.drstrong.health.order.feign.IAdAssistantFeignClient;
import com.drstrong.health.order.model.dto.BuildOrderContentResultMapDTO;
import com.drstrong.health.order.model.dto.OrderDTO;
import com.drstrong.health.order.model.dto.SkuPrescriptionDTO;
import com.drstrong.health.order.model.request.dept.OrderDeptRequest;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.old.RecommendInfoVO;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.dept.OrderDeptResponse;
import com.drstrong.health.order.model.response.financial.FinancialResponse;
import com.drstrong.health.order.properties.EventUserProperties;
import com.drstrong.health.order.remote.api.order.OrderPostSaleRemoteApi;
import com.drstrong.health.order.remote.outer.plus.FinanceRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.IncentiveBusinessRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.service.IOrderItemPrescriptionService;
import com.drstrong.health.order.service.IOrderItemService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.service.OmsOrderSkuIncentivePolicyService;
import com.drstrong.health.order.service.eventTrace.ICalculateService;
import com.drstrong.health.order.service.eventTrace.factory.AbstractOrderEventRecordFactory;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Validated
@RestController
@RequestMapping("/inner/order/postsale")
@Slf4j
@Api(tags = {"v1.0", "order2Postsale"}, value = "订单给售后提供的相关接口")
public class Order2PostsaleController implements OrderPostSaleRemoteApi {

    @Resource
    IOrderService orderService;

    @Resource
    IOrderItemPrescriptionService prescriptionService;

    @Resource
    ICmsOrderFacade cmsOrderFacade;

    @Resource
    IOrderDeptFacade orderDeptFacade;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private ICalculateService calculateService;

    @Resource
    private IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus;

    @Resource
    private EventUserProperties eventUserProperties;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    @Value("${new.calculate.method:true}")
    private Boolean newCalculateMethod;

    /**
     * 获取订单详情信息[发起售后单获取订单信息]
     *
     * @param orderSn
     * @return
     */
    @Override
    public Result<OrderDTO> getOrderDTO(String orderSn) {
        log.info("invoke getOrderDTO orderSn:{}", orderSn);
        return Result.success(orderService.findOrderDTOByOrderSn(orderSn, false, false));
    }

    /**
     * 获取订单详情信息[发起售后单获取订单信息]
     * <p/>这个接口需要兼容供应链四期的历史数据，中药房之前的数据是没有虚拟父订单的，所以需要忽略这部分数据，不能报错影响售后查询
     * <p/>新业务不要使用这个接口，统一使用上面的 com.drstrong.health.order.controller.customer.Order2PostsaleController#getOrderDTO(java.lang.String)
     *
     * @author liuqiuyi
     * @date 2024/4/25 9:57
     */
    @Override
    public Result<OrderDTO> getOrderIgnoreOrderCombineError(String orderSn) {
        log.info("invoke getOrderIgnoreOrderCombineError orderSn:{}", orderSn);
        return Result.success(orderService.findOrderDTOByOrderSn(orderSn, false, true));
    }

    @Override
    public Result<OrderDTO> getOrderDTOWithAgreement(String orderSn, Boolean isDealAgreement) {
        log.info("invoke getOrderDTO orderSn:{}", orderSn);
        return Result.success(orderService.findOrderDTOByOrderSn(orderSn, isDealAgreement, false));
    }

    /**
     * 取消订单
     *
     * @param operateType 操作人：0：用户；2：系统；3：后台管理员
     * @param orderSn     订单编号
     * @author liuqiuyi
     * @date 2022/10/14 10:28
     */
    @Override
    public Result<String> cancelOrder(@RequestParam("orderSn") String orderSn, @RequestParam("operateType") Integer operateType, @RequestParam("userId") Long userId) {
        log.info("invoke cancelOrder orderSn:{},operateType:{},userId:{}", orderSn, operateType, userId);
        cmsOrderFacade.cancelOrder(orderSn, operateType, userId);
        return Result.success();
    }

    /**
     * 根据处方编号查询处方明细信息
     *
     * @param prescriptionSnList
     * @return
     */
    @Override
    public List<SkuPrescriptionDTO> getSkuPrescriptionByPrescriptionSnList(List<String> prescriptionSnList) {
        log.info("invoke getSkuPrescriptionByPrescriptionSnList prescriptionSnList:{}", prescriptionSnList);
        return prescriptionService.getSkuPrescriptionByPrescriptionSnList(prescriptionSnList);
    }

    @Override
    public List<FinancialResponse> getFinancialResponseByFinancialRequestAndOrderSet(FinancialRequest request) {
        if (CollectionUtils.isEmpty(request.getOrderSns())) {
            return Collections.emptyList();
        }
        return orderItemMapper.getFinancialResponseByOrderSns(request, request.getOrderSns());
    }

    @Override
    public List<OrderItemPrescriptionDO> getOrderItemPrescriptionListByOrderSn(Set<String> orderSns) {
        log.info("invoke getOrderItemPrescriptionListByOrderSn orderSns:{}", orderSns);
        if (CollectionUtils.isEmpty(orderSns)) {
            return Collections.emptyList();
        }
        return orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderSns);
    }

    @Override
    public List<OrderItemDO> findItemsByOrderSn(String orderSn) {
        log.info("invoke findItemsByOrderSn orderSn:{}", orderSn);
        if (StrUtil.isEmpty(orderSn)) {
            return Collections.emptyList();
        }
        return orderItemService.findItemsByOrderSn(orderSn);
    }

    @Override
    public OrderDO findByOrderSn(String orderSn) {
        log.info("invoke findByOrderSn orderSn:{}", orderSn);
        if (StrUtil.isEmpty(orderSn)) {
            return null;
        }
        return orderService.findByOrderSn(orderSn);
    }

    @Override
    public List<OmsOrderSkuIncentivePolicyDO> findSkuIncentivePolicyDOByOrderSn(String orderSn) {
        log.info("invoke findSkuIncentivePolicyDOByOrderSn orderSn:{}", orderSn);

        return omsOrderSkuIncentivePolicyService.getByOrderSn(orderSn);
    }

    @Override
    public Map<String, String> buildOrderContentResultMap(BuildOrderContentResultMapDTO buildOrderContentResultMapDTO) {

        log.info("invoke buildOrderContentResultMap, buildOrderContentResultMapDTO={}", buildOrderContentResultMapDTO);

//        List<Long> recommendIds = buildOrderContentResultMapDTO.getOmsOrderSkuIncentivePolicyList()
//                .stream().map(OmsOrderSkuIncentivePolicyDO::getBusinessId).collect(Collectors.toList());

        OrderDO orderDO = buildOrderContentResultMapDTO.getOrderDO();
        List<OrderItemDO> orderItemList = buildOrderContentResultMapDTO.getOrderItemList();
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList = buildOrderContentResultMapDTO.getOmsOrderSkuIncentivePolicyList();

        List<OmsOrderSkuIncentivePolicyDO> recommendPolicies = omsOrderSkuIncentivePolicyList.stream().filter(policy -> policy.getSourceType() == 4).collect(Collectors.toList());
        List<OmsOrderSkuIncentivePolicyDO> otherPolicies = omsOrderSkuIncentivePolicyList.stream().filter(policy -> policy.getSourceType() != 4).collect(Collectors.toList());
        Map<String, Long> policySerialNumberMap = new AbstractOrderEventRecordFactory().getPolicySerialNumberMap(omsOrderSkuIncentivePolicyList);

        if (CollectionUtil.isNotEmpty(recommendPolicies)) {
            List<OrderDO> orderDOS = orderService.findRelationOrderByOrderSn(orderDO.getOrderSn());
            List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyLists = omsOrderSkuIncentivePolicyService.getByOrderSns(orderDOS.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()), 4);
            List<OmsOrderSkuIncentivePolicyDO> recommendFinalPolicies = new AbstractOrderEventRecordFactory().distinctRecommendPolicies(omsOrderSkuIncentivePolicyLists, policySerialNumberMap);
            otherPolicies.addAll(recommendFinalPolicies);
        }

        Map<String, String> resultMap = new AbstractOrderEventRecordFactory().buildOrderContentResultMap(adAssistantFeignClient, calculateService,
                incentiveBusinessRemoteApiPlus, eventUserProperties, userRemotePlusService, orderDO, orderItemList, otherPolicies, true, buildOrderContentResultMapDTO.isCompensation(), financeRemoteApiPlus);
        log.info("resultMap:{}", resultMap);
        return resultMap;
    }

    @Override
    public List<OrderDeptResponse> getOrderDeptResponseByOrderDeptRequestAndOrderSns(OrderDeptRequest request) {
        if (CollectionUtils.isEmpty(request.getOrderSns())) {
            return Collections.emptyList();
        }
        return orderDeptFacade.getOrderDeptRelationByOrderSns(request.getOrderSns());
    }
}
