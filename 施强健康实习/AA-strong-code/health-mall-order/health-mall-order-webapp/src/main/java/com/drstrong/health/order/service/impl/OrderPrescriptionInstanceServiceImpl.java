package com.drstrong.health.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.dao.mybatis.OrderPrescriptionInstanceMapper;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.entity.OrderPrescriptionInstanceDO;
import com.drstrong.health.order.model.request.TreatmentPlanDetailRequest;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.order.model.vo.TreatmentPlanPurchaseDetailVO;
import com.drstrong.health.order.service.IOrderCombineService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.service.IOrderItemPrescriptionService;
import com.drstrong.health.order.service.OrderPrescriptionInstanceService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;

/**
 * @author huangpeng
 * @description OrderPrescriptionInstanceServiceImpl
 * @since 2025/1/13
 */
@Service
@Slf4j
public class OrderPrescriptionInstanceServiceImpl extends CustomServiceImpl<OrderPrescriptionInstanceMapper, OrderPrescriptionInstanceDO> implements OrderPrescriptionInstanceService {

    @Resource
    IOrderCombineService orderCombineService;

    @Resource
    IOrderService orderService;

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Override
    public Page<TreatmentPlanPurchaseDetailVO> pageQueryTreatmentPlan(TreatmentPlanDetailRequest queryParam) {
        Page<OrderPrescriptionInstanceDO> entityPage = new Page<>(queryParam.getPageNo(), queryParam.getPageSize());
        if (queryParam.getPageSize() > 100) {
            entityPage.setSize(-1);
        }
        return baseMapper.pageQueryTreatmentPlan(entityPage, queryParam);
    }

    @Override
    public List<TreatmentPlanPurchaseDetailVO> queryTreatmentPlanList(TreatmentPlanDetailRequest queryParam) {
        return baseMapper.queryTreatmentPlanList(queryParam);
    }

    @Override
    public List<OrderPrescriptionInstanceVO> queryByInstanceSns(List<String> instanceSns) {
        log.info("invoke OrderPrescriptionInstanceServiceImpl.queryByInstanceSn  instanceSn:{}", instanceSns);
        if (CollUtil.isEmpty(instanceSns)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OrderPrescriptionInstanceDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderPrescriptionInstanceDO::getDelFlag, false)
                .in(OrderPrescriptionInstanceDO::getInstanceSn, instanceSns)
                .orderByDesc(OrderPrescriptionInstanceDO::getId);
        List<OrderPrescriptionInstanceDO> list = this.list(queryWrapper);
        if (CollUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        List<OrderPrescriptionInstanceVO> orderPrescriptionInstanceVOList = BeanUtil.copyToList(list, OrderPrescriptionInstanceVO.class);
        // 查询用于支付的虚拟父订单编号
        Set<String> orderParentSnList = orderPrescriptionInstanceVOList.stream().map(OrderPrescriptionInstanceVO::getOrderParentSn).collect(Collectors.toSet());
        Map<String, String> orderParentSnCombineSnMap = orderCombineService.findByMallOrderSns(orderParentSnList).stream().collect(Collectors.toMap(OrderCombineDO::getMallOrderSn, OrderCombineDO::getOrderSn, (v1, v2) -> v1));
        // 查询父订单的状态
        Map<String, OrderDO> orderSnOrderInfoMap = orderService.findByOrderSnList(orderParentSnList).stream().collect(Collectors.toMap(OrderDO::getOrderSn, dto -> dto, (v1, v2) -> v1));

        orderPrescriptionInstanceVOList.forEach(orderPrescriptionInstanceVO -> {
            orderPrescriptionInstanceVO.setCombineOrderSn(orderParentSnCombineSnMap.get(orderPrescriptionInstanceVO.getOrderParentSn()));
            OrderDO orderDO = orderSnOrderInfoMap.getOrDefault(orderPrescriptionInstanceVO.getOrderParentSn(), new OrderDO());
            orderPrescriptionInstanceVO.setOrderStatus(orderDO.getOrderStatus());
            orderPrescriptionInstanceVO.setOrderSubStatus(orderDO.getOrderSubStatus());
            orderPrescriptionInstanceVO.setPaymentTime(orderDO.getPaymentTime());
            orderPrescriptionInstanceVO.setUcPatientId(orderDO.getUserId());
        });
        return orderPrescriptionInstanceVOList;
    }
    @Override
    public Map<String, String> queryParentInstanceSnByCompleteOrder(List<String> parentInstanceSnList) {
        if (CollectionUtil.isEmpty(parentInstanceSnList)) {
            return Maps.newHashMap();
        }
        // 通过父处方查询下面的子处方
        Map<String, List<PrescriptionSimpleInstanceBO>> simpleInstanceMap = recommendRemotePlus.querySimpleByParentSn(parentInstanceSnList);
        if (MapUtil.isEmpty(simpleInstanceMap)) {
            return Maps.newHashMap();
        }
        // 获取所有的子处方，查询对应的子订单List
        Set<String> instanceSnList = simpleInstanceMap.values().stream().flatMap(List::stream).map(PrescriptionSimpleInstanceBO::getInstanceSn).collect(Collectors.toSet());
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOList = orderItemPrescriptionService.listByBusinessSnList(instanceSnList);
        if (CollectionUtil.isEmpty(orderItemPrescriptionDOList)) {
            return Maps.newHashMap();
        }
        // 所有子订单编码
        List<String> subOrderSnList = orderItemPrescriptionDOList.stream().map(OrderItemPrescriptionDO::getOrderSn).collect(Collectors.toList());
        // 查询子订单
        List<OrderDO> allSubOrderList = orderService.findByOrderSnList(subOrderSnList);
        // 创建订单SN到订单对象的映射
        Map<String, OrderDO> orderSnToOrderMap = allSubOrderList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, Function.identity()));
        // 创建子处方SN到订单SN列表的映射（一个子处方可能对应多个订单项）
        Map<String, List<String>> instanceSnToOrderSnMap = orderItemPrescriptionDOList.stream()
                .collect(Collectors.groupingBy(
                        OrderItemPrescriptionDO::getBusinessSn,
                        Collectors.mapping(OrderItemPrescriptionDO::getOrderSn, Collectors.toList())
                ));
        // 构建最终结果：父处方SN -> 子订单列表
        Map<String, List<OrderDO>> subOrderMap = new HashMap<>();
        simpleInstanceMap.forEach((parentSn, childList) -> {
            List<OrderDO> childOrders = childList.stream()
                    .map(child -> instanceSnToOrderSnMap.get(child.getInstanceSn())) // 获取子处方对应的订单SN列表
                    .filter(ObjectUtil::isNotNull)
                    .flatMap(List::stream)
                    .map(orderSnToOrderMap::get) // 通过订单SN获取订单对象
                    .filter(ObjectUtil::isNotNull)
                    .collect(Collectors.toList());
            subOrderMap.put(parentSn, childOrders);
        });

        Map<String, String> result = Maps.newHashMap();
        for (String parentInstance : parentInstanceSnList) {
            // 获取父处方下的子订单
            List<OrderDO> subOrderList = subOrderMap.get(parentInstance);
            if (CollectionUtil.isEmpty(subOrderList)) {
                log.error("当前父处方没有对应的子订单，parentInstance:{}", parentInstance);
                continue;
            }
            // 按父订单分组，并找出已完成子订单的最大签收时间
            LocalDateTime maxReceiveTime = subOrderList.stream()
                    .filter(o -> OrderStatusEnum.FINISHED.getCode().equals(o.getOrderStatus()))
                    .map(OrderDO::getReceiverTime)
                    .filter(Objects::nonNull)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);
            if (maxReceiveTime != null) {
                String formattedTime = maxReceiveTime.format(FORMATTER);
                result.put(parentInstance, formattedTime);
            }
        }
        return result;
    }
}
