package com.drstrong.health.im.feign.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2025/8/21 14:54
 */
@Slf4j
@Component
public class OrderFeignPlus {

    @Resource
    OrderRemoteApi orderRemoteApi;

    /**
     * 根据父处方查询最后一次已购订单信息，转成map
     *
     * @author liuqiuyi
     * @date 2025/8/22 13:43
     */
    public Map<Long, OrderPrescriptionInstanceVO> listLastBuyOrderByInstanceSnsToMap(List<String> instanceSns) {
        // 查询并筛选出已购处方
        Map<Long, List<OrderPrescriptionInstanceVO>> ucPatientIdBuyOrderInfoListMap = listOrderPrescriptionByInstanceSns(instanceSns).stream()
                .filter(orderPrescriptionInstanceVO -> orderPrescriptionInstanceVO.getOrderStatus() > OrderStatusEnum.WAIT_PAYMENT.getCode() && orderPrescriptionInstanceVO.getOrderStatus() < OrderStatusEnum.CANCELED.getCode())
                .collect(Collectors.groupingBy(OrderPrescriptionInstanceVO::getUcPatientId));
        if (CollectionUtil.isEmpty(ucPatientIdBuyOrderInfoListMap)) {
            return Maps.newHashMap();
        }
        Map<Long, OrderPrescriptionInstanceVO> ucPatientIdLastBuyOrderInfoListMap = Maps.newHashMapWithExpectedSize(ucPatientIdBuyOrderInfoListMap.size());
        // 获取最后一次已购订单
        ucPatientIdBuyOrderInfoListMap.forEach((ucPatientId, buyOrderInfoList) -> {
            buyOrderInfoList.sort(Comparator.comparing(OrderPrescriptionInstanceVO::getPaymentTime, Comparator.reverseOrder()));
            ucPatientIdLastBuyOrderInfoListMap.put(ucPatientId, buyOrderInfoList.get(0));
        });
        return ucPatientIdLastBuyOrderInfoListMap;
    }


    /**
     * 根据父处方获取订单信息
     *
     * @author liuqiuyi
     * @date 2025/8/21 15:00
     */
    public List<OrderPrescriptionInstanceVO> listOrderPrescriptionByInstanceSns(List<String> instanceSns) {
        log.info("根据父处方获取订单信息，参数为:{}", JSONUtil.toJsonStr(instanceSns));
        if (CollectionUtil.isEmpty(instanceSns)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<OrderPrescriptionInstanceVO>> listResult = orderRemoteApi.listOrderPrescriptionByInstanceSns(instanceSns);
            if (Objects.isNull(listResult) || !listResult.isSuccess()) {
                log.error("根据父处方获取订单信息,接口返回异常，返回值为:{}", JSONUtil.toJsonStr(listResult));
                return Lists.newArrayList();
            }
            return listResult.getData();
        } catch (Exception e) {
            log.error("根据父处方获取订单信息异常", e);
            return Lists.newArrayList();
        }
    }
}
