//package com.naiterui.ehp.bs.recommend.util;
//
//import cn.hutool.core.collection.CollectionUtil;
//import cn.hutool.core.util.StrUtil;
//import com.alibaba.fastjson.JSONArray;
//import com.drstrong.health.finance.model.enums.calculate.CalculateTypeEnum;
//import com.drstrong.health.order.constants.enums.OrderTypeEnum;
//import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
//import com.drstrong.health.order.model.entity.OrderDO;
//import com.drstrong.health.order.model.entity.OrderItemDO;
//import com.naiterui.ehp.bs.recommend.mapper.SpecialDataConfigurationMapper;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//import java.util.*;
//import java.util.stream.Collectors;
//
///**
// * @author gujiadi@cnstrong.cn
// * @since 2024/9/2
// */
//@Slf4j
//@Component
//public class CalculateTypeUtil {
//
//    @Resource
//    private SpecialDataConfigurationMapper specialDataConfigurationMapper;
//
//    public Map<String, String> matchCalculationDimensions(Map<String, String> map) {
//        Map<String, String> result = new HashMap<>();
//        try {
//            List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList = JSONArray.parseArray(map.get("policyResult"), OmsOrderSkuIncentivePolicyDO.class);
//            List<OrderItemDO> childOrderItemList = JSONArray.parseArray(map.get("childOrderItemList"), OrderItemDO.class);
//            List<OrderDO> childOrderList = JSONArray.parseArray(map.get("childOrderList"), OrderDO.class);
//            if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyList)) {
//                log.error("获取处方政策明细信息失败");
//            }
//            if (CollectionUtil.isEmpty(childOrderList)) {
//                log.error("获取处方订单信息失败");
//            }
//
//            Map<String, OrderDO> orderMap = childOrderList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, order -> order, (k1, k2) -> k1));
//            Map<String, List<OrderItemDO>> orderItemMap = childOrderItemList.stream().collect(Collectors.groupingBy(OrderItemDO::getSkuCode));
//            List<String> businessList = specialDataConfigurationMapper.getBusinessByScene(CalculateTypeEnum.CNXDF_INCOME.getValue());
//
//            for (OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO : omsOrderSkuIncentivePolicyList) {
//                log.info("开始匹配计算维度 SkuIncentivePolicyId:{}", omsOrderSkuIncentivePolicyDO.getId());
//                String key = omsOrderSkuIncentivePolicyDO.getOrderSn() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getSkuCode();
//                if (result.containsKey(key)) {
//                    log.info("已经匹配计算维度 key:{}", key);
//                    continue;
//                }
//                if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 7 && CollectionUtil.isNotEmpty(businessList) && businessList.contains(omsOrderSkuIncentivePolicyDO.getSkuCode())) {
//                    // Step 1  CNXDF_INCOME
//                    putMap(result, key, CalculateTypeEnum.CNXDF_INCOME.getValue());
//                } else if (omsOrderSkuIncentivePolicyDO.getSourceType() == 6) {
//                    // Step 2  EVENT_PACKAGE_INCOME
//                    putMap(result, key, CalculateTypeEnum.EVENT_PACKAGE_INCOME.getValue());
//                } else if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 1) {
//                    // Step 3  NO_RECOMMEND_XDF_INCOME
//                    putMap(result, key, CalculateTypeEnum.XTY_INCOME.getValue());
//                } else if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 5 && orderItemMap.get(omsOrderSkuIncentivePolicyDO.getSkuCode()).get(0).getMedicineAttributeId() == 0) {
//                    // Step 4  MAIN_HL_INCOME
//                    putMap(result, key, CalculateTypeEnum.XTY_INCOME.getValue());
//                } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn()).getOrderType()) && omsOrderSkuIncentivePolicyDO.getSourceType() == 7) {
//                    // Step 5  XTY_INCOME
//                    putMap(result, key, CalculateTypeEnum.XTY_INCOME.getValue());
//                }
//            }
//            return result;
//        } catch (Exception e) {
//            log.error("匹配计算维度失败 e", e);
//        }
//        return result;
//    }
//
//    private void putMap(Map<String, String> result, String key, String value) {
//        result.put(key, value);
//        log.info("匹配计算维度成功 key:{} , value:{}", key, value);
//    }
//}