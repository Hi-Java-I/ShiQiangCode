package com.drstrong.health.order.service.eventTrace.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.finance.model.enums.calculate.CalculateTypeEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.service.eventTrace.ICalculateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/9/11
 */
@Slf4j
@Service
public class CalculateServiceImpl implements ICalculateService {

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Override
    public Map<String, String> matchCalculationDimensions(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, List<OrderItemDO> childOrderItemList, List<OrderDO> childOrderList) {
        Map<String, String> result = new HashMap<>();
        try {
            if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyList)) {
                log.error("获取处方政策明细信息失败");
            }
            if (CollectionUtil.isEmpty(childOrderList)) {
                log.error("获取处方订单信息失败");
            }

            Map<String, OrderDO> orderMap = childOrderList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, order -> order, (k1, k2) -> k1));
            Map<String, List<OrderItemDO>> orderItemMap = childOrderItemList.stream().collect(Collectors.groupingBy(o -> o.getOrderSn() + o.getSkuCode()));
            List<String> businessList = recommendRemotePlus.getBusinessByScene(CalculateTypeEnum.CNXDF_INCOME.getValue());

            log.info("准备开始匹配计算维度 omsOrderSkuIncentivePolicyList：{}", omsOrderSkuIncentivePolicyList);
            for (OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO : omsOrderSkuIncentivePolicyList) {
                log.info("开始匹配计算维度 SkuIncentivePolicyId:{}", omsOrderSkuIncentivePolicyDO.getId());
                String key = omsOrderSkuIncentivePolicyDO.getOrderSn() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getSkuCode() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getIncentivePolicyId();
                if (result.containsKey(key)) {
                    log.info("已经匹配计算维度 key:{}", key);
                    continue;
                }
                if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 7 && CollectionUtil.isNotEmpty(businessList) && businessList.contains(omsOrderSkuIncentivePolicyDO.getSkuCode())) {
                    // Step 1  CNXDF_INCOME
                    putMap(result, key, CalculateTypeEnum.CNXDF_INCOME.getValue());
                } else if (omsOrderSkuIncentivePolicyDO.getSourceType() == 6) {
                    // Step 2  EVENT_PACKAGE_INCOME
                    putMap(result, key, CalculateTypeEnum.EVENT_PACKAGE_INCOME.getValue());
                } else if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 1) {
                    // Step 3  NO_RECOMMEND_XDF_INCOME
                    putMap(result, key, CalculateTypeEnum.NO_RECOMMEND_XDF_INCOME.getValue());
                } else if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 5) {
                    // Step 4  MAIN_HL_INCOME
                    for (OrderItemDO orderItemDO : orderItemMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn() + omsOrderSkuIncentivePolicyDO.getSkuCode())) {
                        List<OrderItemDO.SkuLabelInfo> labelDetail = orderItemDO.getLabelDetail();
                        if (CollectionUtil.isNotEmpty(labelDetail)) {
                            if (labelDetail.stream().map(OrderItemDO.SkuLabelInfo::getLabelName).collect(Collectors.toList()).contains("主推")) {
                                putMap(result, orderItemDO.getOrderSn() + StrUtil.UNDERLINE + orderItemDO.getSkuCode() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getIncentivePolicyId(), CalculateTypeEnum.MAIN_HL_INCOME.getValue());
                            }
                        }
                    }
                } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 7) {
                    // Step 5  XTY_INCOME
                    putMap(result, key, CalculateTypeEnum.XTY_INCOME.getValue());
                } else {
                    putMap(result, key, CalculateTypeEnum.DEFAULT_DIMENSION.getValue());
                }
            }
            return result;
        } catch (Exception e) {
            log.error("匹配计算维度失败 e", e);
        }
        return result;
    }

    private void putMap(Map<String, String> result, String key, String value) {
        result.put(key, value);
        log.info("匹配计算维度成功 key:{} , value:{}", key, value);
    }
}
