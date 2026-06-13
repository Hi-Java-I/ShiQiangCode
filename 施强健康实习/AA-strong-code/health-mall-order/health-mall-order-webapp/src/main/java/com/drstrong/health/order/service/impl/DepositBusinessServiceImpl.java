package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.config.OrderPausePushConfig;
import com.drstrong.health.order.constants.constant.AgencyConstant;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.remote.outer.plus.SupplierRemotePlusService;
import com.drstrong.health.order.service.IDepositBusinessService;
import com.drstrong.health.order.service.IDepositOrderStatusService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.third.supplier.IOrderSupplierOperate;
import com.drstrong.health.product.remote.api.store.StoreFacade;
import com.drstrong.health.ware.enums.SupplierStatusEnum;
import com.drstrong.health.ware.model.deposit.DepositParamVo;
import com.drstrong.health.ware.model.deposit.OrderFeedback;
import com.drstrong.health.ware.model.deposit.OrderFeedbackResult;
import com.drstrong.health.ware.model.response.SupplierInfoDTO;
import com.drstrong.health.ware.mq.model.SupplierStatusChangeEvent;
import com.drstrong.health.ware.remote.api.DepositRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Slf4j
@Service
public class DepositBusinessServiceImpl implements IDepositBusinessService {

    private static final List<Integer> ASSIGN_PUSH_ORDER_STATUS_LIST = Lists.newArrayList(OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS.getCode()
            , OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS.getCode(), OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED.getCode());

    @Autowired
    private IOrderService orderService;

    @Resource
    private IDepositOrderStatusService depositOrderStatusService;

    @Resource
    private StoreFacade storeFacade;

    @Resource
    private DepositRemoteApi depositRemoteApi;

    @Resource
    private SupplierRemotePlusService supplierRemotePlusService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    @Resource
    private OrderPausePushConfig orderPausePushConfig;

    /**
     * 推送三方处方订单接口
     */
    @Override
    public void sendOrderDeposit(List<Integer> orderStatusList, Long assignSupplierId) {
        // 1.通过动态配置查询订单,默认查询订单的orderSubStatus = 26 -- 订单推送失败
        List<Integer> orderStatus = CollectionUtil.isEmpty(orderStatusList) ? orderPausePushConfig.getConfirmChineseOrderSubStatusList() : orderStatusList;
        List<OrderDO> orders = orderService.queryOrderByStatuesAndTypeAndSupplierId(orderStatus, OrderTypeEnum.getAllSubOrderTypeCode(), assignSupplierId, LocalDateTime.now().minusMonths(3L));
        if (CollectionUtil.isEmpty(orders)) {
            log.info("invoke sendOrderDeposit,推送三方处方订单接口,orders is null");
            return;
        }
        // 3.按照订单供应商分组,校验供应商状态后推送到三方
        Map<Long, List<OrderDO>> supplierIdOrderDoListMap = orders.stream().collect(Collectors.groupingBy(OrderDO::getSupplierId));
        // 查询供应商编码
        Map<Long, String> supplierIdCodeMap = supplierRemotePlusService.getSupplierCodeToMap(supplierIdOrderDoListMap.keySet());
        supplierIdOrderDoListMap.forEach((supplierId, orderDoList) -> {
            // 获取供应商并判断供应商状态
            IOrderSupplierOperate orderSupplierOperate = orderSupplierOperateFactory.getOrderSupplierOperateAndCheckStatus(supplierIdCodeMap.get(supplierId));
            if (Objects.isNull(orderSupplierOperate)) {
                log.warn("当前供应商为暂停派单状态,不推送订单,供应商id为:{}", supplierId);
                return;
            }
            log.info("invoke sendOrderDeposit,推送三方处方订单接口,orders:{},供应商id:{}", JSONObject.toJSONString(orderDoList), supplierId);
            // 推送订单到三方
            orderSupplierOperate.uploadOrder(orderDoList);
        });
    }

    @Override
    public void systemAutoConfirmChinese() {
        //查询订单状态为25，27的订单  供应商id为1
        //此处拿到所有的AgencyId  和店铺id
        List<Integer> agencyList = AgencyConstant.getAllAgencyId();
        agencyList.forEach(agencyId -> {
            //将agencyId转为店铺id
            Long agencyIdLong = Long.valueOf(agencyId);
            Long storeId = storeFacade.getStoreByAgencyId(agencyIdLong);
            if (storeId == null) {
                throw new BusinessException("获取店铺id失败");
            }
            long agencyIdToInt = agencyId;
            List<OrderDO> orders = orderService.selectByStoreId(storeId);
            confirmChineseOrderStatus((int) agencyIdToInt, orders);
        });
    }

    /**
     * 同步三方订单状态
     */
    @Override
    public void syncOrderStatue() {
        /**
         * 查询中西订单:
         * 25:订单推送成功
         * 27:三方药店已接收
         * 或者 进销存订单：returned - 未退货
         */
        Set<Integer> orderStatus = Sets.newHashSet(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode(), OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED.getCode());
        List<OrderDO> orders = orderService.queryDepositOrderInfoByStatues(orderStatus, Sets.newHashSet(OrderTypeEnum.getAllSubOrderTypeCode()), LocalDateTime.now().minusMonths(3L));
        //订单所属供应商的状态判断
        orders = checkOrderSupplierStatus(orders);
        if (CollectionUtil.isEmpty(orders)) {
            log.info("invoke syncOrderStatue,同步三方订单状态,orders is null");
            return;
        }
        List<String> orderSnList = orders.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        log.info("invoke syncOrderStatue,同步三方订单状态,orders:{}", JSONObject.toJSON(orderSnList));
        //同步订单到三方
        Map<Long, List<OrderDO>> supplierMap = orders.stream().collect(Collectors.groupingBy(OrderDO::getSupplierId));
        // 查询供应商编码,因为不同环境供应商 id 是错乱的
        Map<Long, String> supplierIdCodeMap = supplierRemotePlusService.getSupplierCodeToMap(supplierMap.keySet());
        supplierMap.forEach((k, v) -> orderSupplierOperateFactory.getOrderSupplierOperate(supplierIdCodeMap.get(k)).syncOrderStatus(v));
    }

    /**
     * 订单信息调用三方接口前进行供应商状态的过滤
     *
     * @param orderDOList
     * @return
     */
    private List<OrderDO> checkOrderSupplierStatus(List<OrderDO> orderDOList) {
        List<OrderDO> result = Lists.newArrayList();
        if (CollectionUtil.isEmpty(orderDOList)) {
            return Lists.newArrayList();
        }
        Set<Long> supplierIdList = orderDOList.stream().map(OrderDO::getSupplierId).collect(Collectors.toSet());
        //启用状态下的供应商ID信息
        List<Long> enableSupplierIds = supplierRemotePlusService.getSupplierNameByIds(supplierIdList).stream()
                .filter(s -> SupplierStatusEnum.ENABLE.getCode().equals(s.getSupplierStatus()))
                .map(SupplierInfoDTO::getSupplierId)
                .collect(Collectors.toList());
        for (OrderDO orderDO : orderDOList) {
            if (enableSupplierIds.contains(orderDO.getSupplierId())) {
                result.add(orderDO);
            } else {
                log.warn("该订单所属供应商处于暂停派单状态,无法调用三方接口,orderSn:{},supplierId:{}", orderDO.getOrderSn(), orderDO.getSupplierId());
            }
        }
        return result;
    }

    private void confirmChineseOrderStatus(Integer agencyId, List<OrderDO> orderList) {
        if (CollectionUtils.isEmpty(orderList)) {
            return;
        }
        int pageSize = 200;
        List<String> orderSns = orderList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        int page = (orderSns.size() - 1) / pageSize;
        for (int i = 0; i < page + 1; i++) {
            int start = pageSize * i;
            int end = pageSize * (i + 1);
            if (end > orderSns.size()) {
                end = orderSns.size();
            }
            List<String> orderSnSub = orderSns.subList(start, end);
            String orderSnString = String.join(",", orderSnSub);
            DepositParamVo depositParamVo = new DepositParamVo();
            depositParamVo.setBusinessIds(orderSnString);
            OrderFeedbackResult normalResult = depositRemoteApi.getOrderState(agencyId, depositParamVo);
            if (!"OK".equals(normalResult.getResult())) {
                log.error("进销存同步处方信息异常,normalResult:{}", JSONObject.toJSONString(normalResult));
                return;
            }
            if (normalResult.getBody() == null) {
                log.warn("进销存同步处方信息失败,normalResult:{}", JSONObject.toJSONString(normalResult));
                return;
            }
            List<OrderFeedback> orderFeedbackList = normalResult.getBody().getOrderFeedback();
            if (CollectionUtils.isEmpty(orderFeedbackList)) {
                log.warn("进销存同步处方信息失败,normalResult:{}", JSONObject.toJSONString(normalResult));
                return;
            }
            Map<String, OrderDO> orderMap = orderList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, o -> o, (o1, o2) -> o2));
            for (OrderFeedback orderFeedback : orderFeedbackList) {
                String id = orderFeedback.getId();
                OrderDO orderDO = orderMap.get(id);
                depositOrderStatusService.confirmOrderStatus(orderDO, orderFeedback);
            }
        }
    }

    /**
     * 供应商状态变更后,自动触发订单重新推送供应商
     *
     * @author liuqiuyi
     * @date 2024/3/6 15:27
     */
    @Override
    public void doSupplierStatusChange(SupplierStatusChangeEvent supplierStatusChangeEvent) {
        SpringUtil.getBean(IDepositBusinessService.class).sendOrderDeposit(ASSIGN_PUSH_ORDER_STATUS_LIST, supplierStatusChangeEvent.getSupplierId());
    }
}
