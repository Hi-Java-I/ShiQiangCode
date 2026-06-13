package com.drstrong.health.order.third.supplier;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.constants.enums.LogisticsCompanyEnum;
import com.drstrong.health.order.constants.enums.OrderReceiverTypeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.model.exception.DepositExceptionCodes;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.impl.OrderBusinessServiceImpl;
import com.drstrong.health.postsale.util.BigDecimalUtil;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.third.party.model.deposit.GoodsInfo;
import com.drstrong.health.third.party.model.deposit.PharmacyOrderInfo;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import com.drstrong.health.third.party.remote.api.supplier.zk.ZkRemoteApi;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description 振康供应商的订单操作
 * @since 2023/9/8
 */
@Slf4j
@Service
public class ZkOrderOperateServiceImpl implements IOrderSupplierOperate {

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    @Resource
    private IOrderService orderService;

    @Resource
    private ZkRemoteApi zkRemoteApi;

    @Resource
    private IDepositOrderInfoService depositOrderInfoService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IDepositOrderStatusService depositOrderStatusService;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private OrderBusinessServiceImpl orderBusinessService;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private StockManageRemoteApi stockManageRemoteApi;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    private static final Integer MAX_QUERY_SIZE = 20;

    @Value("${filter.special.symbols.switch:true}")
    private Boolean filterSpecialSymbolsSwitch;

    /**
     * 供应商类型
     */
    @Override
    public SupplierNewEnum getSupplierEnum() {
        return SupplierNewEnum.ZHEN_KANG;
    }

    /**
     * 订单推送三方
     * 供应商四期需求：兼容中药+西药订单
     *
     * @param orderDOList 订单信息
     */
    @Override
    public void uploadOrder(List<OrderDO> orderDOList) {
        List<OrderDO> orderDOS = orderDOList.stream().filter(o -> PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(o.getOrderType()) ||
                PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(o.getOrderType())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(orderDOS)) {
            return;
        }
        Set<Long> storeIds = orderDOS.stream().map(OrderDO::getStoreId).collect(Collectors.toSet());
        Map<Long, Long> storeAgencyMap = chineseRemoteApi.listAgencyByStoreIds(storeIds).getData().stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, AgencyStoreVO::getAgencyId));
        orderDOS.forEach(c -> {
            IOrderSupplierOperate orderSupplierOperate = orderSupplierOperateFactory.getOrderSupplierOperate(getSupplierEnum().getCode());
            orderSupplierOperate.sendOrderRequest(c, storeAgencyMap);
        });
    }

    /**
     * 发送振康供应商处方订单
     *
     * @param order
     * @param storeAgencyMap
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendOrderRequest(OrderDO order, Map<Long, Long> storeAgencyMap) throws BusinessException {
        // 修改订单状态为推送中
        orderService.pushing(order.getOrderSn(), null);
        String orderSn = order.getOrderSn();
        try {
            //组装参数
            PharmacyOrderInfo pharmacyOrderInfo = buildDepositOrderParam(order, storeAgencyMap);
            //调用三方接口同步信息
            Result<Boolean> result = zkRemoteApi.sendOrderRequest(pharmacyOrderInfo);
            if (Objects.isNull(result) || Boolean.FALSE.equals(result.getData())) {
                log.error("发送振康供应商处方订单异常,参数{},orderSn:{}", JSONObject.toJSONString(pharmacyOrderInfo), order.getOrderSn());
                throw new com.drstrong.health.common.exception.BusinessException(DepositExceptionCodes.PHARMACY_SEND_MEDICINE_REQUEST_FAIL);
            }
            /**
             * 订单推送成功：
             *  1.保存三方供应商订单信息(oms_deposit_order_info)
             *  2.订单状态变更： 订单推送中 -- > 订单推送成功 (oms_order)
             *  3.库存变更: 扣减库存预占，增加库存占用(mq --> ware)
             *  4.父订单状态修改
             */
            log.info("发送振康进销存处方订单参数成功,参数:{},订单编号为:{}", JSONObject.toJSONString(pharmacyOrderInfo), orderSn);
            DepositOrderInfoDO depositOrderInfoDO = DepositOrderInfoDO.builder()
                    .orderId(order.getId())
                    .orderSn(order.getOrderSn())
                    .storeId(order.getStoreId())
                    .orderStatus(DepositOrderInfoDO.confirm_status)
                    .createdBy(getSupplierEnum().getName())
                    .changedBy(getSupplierEnum().getName())
                    .build();
            depositOrderInfoService.save(depositOrderInfoDO);
            orderService.pushThirdStoreSuccess(orderSn, null);
        } catch (Exception e) {
            /**
             * 订单推送失败：
             *  1.订单状态变更： 订单推送中 -- > 订单推送失败
             *  等待下次定时任务推送
             */
            log.error("发送振康供应商处方订单异常,orderSn:{}", order.getOrderSn(), e);
            orderService.pushThirdStoreFail(orderSn, null);
        }
    }

    /**
     * 组装三方接口参数对象
     */
    private PharmacyOrderInfo buildDepositOrderParam(OrderDO order, Map<Long, Long> storeAgencyMap) {
        Integer agencyId = storeAgencyMap.get(order.getStoreId()).intValue();
        //订单收货人信息
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSnAndOrderType(order.getParentOrderSn(), OrderReceiverTypeEnum.SHOPPING_ORDER.getCode());
        List<GoodsInfo> goodsInfoList = Lists.newArrayList();
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSn(order.getOrderSn());
        Set<String> skuCodeList = orderItemDOList.stream().map(OrderItemDO::getSkuCode).collect(Collectors.toSet());
        Map<String, String> skuCodeAndGoodsCodeMap = stockManageRemoteApi.getGoodsMap(skuCodeList, order.getSupplierId()).getData();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemDO orderItemDO : orderItemDOList) {
            GoodsInfo goodsInfo = new GoodsInfo();
            goodsInfo.setGoodsId(skuCodeAndGoodsCodeMap.get(orderItemDO.getSkuCode()));
            goodsInfo.setGoodsNum(orderItemDO.getQuantity().toString());
            goodsInfo.setGoodsPrice(BigDecimalUtil.F2Y(orderItemDO.getPurchasePrice()).toString());
            goodsInfo.setOrderItemId(orderItemDO.getId().toString());
            goodsInfoList.add(goodsInfo);
            totalAmount = totalAmount.add(BigDecimalUtil.F2Y(orderItemDO.getPurchasePrice()).multiply(new BigDecimal(orderItemDO.getQuantity())));
        }
        if (filterSpecialSymbolsSwitch) {
            orderReceiverDO.setDetailAddress(orderReceiverDO.getDetailAddress().replaceAll("（）_。，]", ""));
        }
        PharmacyOrderInfo pharmacyOrderInfo = PharmacyOrderInfo.builder()
                .agencyId(agencyId)
                .orderId(order.getOrderSn())
                .deliveryer(orderReceiverDO.getReceiverName())
                .phone(orderReceiverDO.getPhone())
                .address(orderReceiverDO.getDetailAddress())
                .province(orderReceiverDO.getProvince())
                .city(orderReceiverDO.getCity())
                .country(orderReceiverDO.getCounty())
                .venderRemark(order.getRemark())
                .goodsList(goodsInfoList)
                .totalAmount(totalAmount).build();
        return pharmacyOrderInfo;
    }

    /**
     * 同步订单状态
     */
    @Override
    public void syncOrderStatus(List<OrderDO> orderDOList) {
        if (CollectionUtil.isEmpty(orderDOList)) {
            return;
        }
        Set<Long> storeIds = orderDOList.stream().map(OrderDO::getStoreId).collect(Collectors.toSet());
        Map<Long, List<OrderDO>> storeIdsAndorderDOListMap = orderDOList.stream().collect(Collectors.groupingBy(OrderDO::getStoreId));
        Map<Long, Long> storeAgencyMap = chineseRemoteApi.listAgencyByStoreIds(storeIds).getData().stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, AgencyStoreVO::getAgencyId));
        storeIdsAndorderDOListMap.forEach((k, v) -> confirmOrderStatus(v, storeAgencyMap));
    }

    private void confirmOrderStatus(List<OrderDO> orderDOList, Map<Long, Long> storeAgencyMap) {
        if (CollectionUtils.isEmpty(orderDOList)) {
            return;
        }
        Integer agencyId = storeAgencyMap.get(orderDOList.get(0).getStoreId()).intValue();
        Map<String, OrderDO> orderMap = orderDOList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, o -> o, (o1, o2) -> o2));
        List<String> orderSns = orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        List<List<String>> partition = Lists.partition(orderSns, MAX_QUERY_SIZE);
        for (List<String> orderSnList : partition) {
            Result<List<ZkOrderInfoDTO>> result;
            try {
                result = zkRemoteApi.getOrderList(agencyId, orderSnList);
            } catch (Exception e) {
                log.error("振康获取订单状态异常,订单编号为:{}", JSONUtil.toJsonStr(orderSnList), e);
                return;
            }
            if (Objects.isNull(result) || CollectionUtils.isEmpty(result.getData())) {
                log.warn("振康获取订单状态为空，无需同步,订单编号为:{}", JSONUtil.toJsonStr(orderSnList));
                continue;
            }
            List<ZkOrderInfoDTO> zkOrderInfoDTOS = result.getData();
            for (ZkOrderInfoDTO zkOrderInfoDTO : zkOrderInfoDTOS) {
                OrderDO orderDO = orderMap.get(zkOrderInfoDTO.getOrderId());
                if (Objects.isNull(orderDO)) {
                    log.error("振康返回的订单编号不存在,参数为:{}", zkOrderInfoDTO.getOrderId());
                    continue;
                }
                depositOrderStatusService.confirmZkOrderStatus(orderDO, zkOrderInfoDTO);
            }
        }
    }

    /**
     * 手动更新物流信息(CMS)
     */
    @Override
    public ResultVO<Void> manualUpdateOrderLogistics(OrderDO order, Long userId, String userName) {
        String orderSn = order.getOrderSn();
        Long agencyId = chineseRemoteApi.listAgencyByStoreIds(Collections.singleton(order.getStoreId())).getData().get(0).getAgencyId();
        com.drstrong.health.ware.model.deposit.DepositParamVo depositParamVo = new com.drstrong.health.ware.model.deposit.DepositParamVo();
        depositParamVo.setBusinessIds(orderSn);
        Result<List<ZkOrderInfoDTO>> result;
        try {
            result = zkRemoteApi.getOrderList(agencyId.intValue(), Lists.newArrayList(order.getOrderSn()));
        } catch (Exception e) {
            log.error("振康同步订单状态异常,参数:{}", JSONObject.toJSON(order), e);
            orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "振康手动更新物流信息失败,供应商同步处方信息异常");
            return ResultVO.failed("更新物流信息失败");
        }
        if (Objects.isNull(result) || CollectionUtils.isEmpty(result.getData())) {
            log.warn("振康同步处方信息返回参数为空，无需同步,参数:{}", JSONObject.toJSON(order));
            orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "振康手动更新物流信息失败,供应商同步处方信息异常");
            return ResultVO.failed("更新物流信息失败");
        }
        ZkOrderInfoDTO zkOrderInfoDTO = result.getData().get(0);
        log.info("振康查询结果：{}", JsonUtils.toJSONString(zkOrderInfoDTO));
        if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
            //订单确认逻辑
            try {
                depositOrderStatusService.confirmZkOrderStatus(order, zkOrderInfoDTO);
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "振康手动更新物流信息成功,原物流公司无，原物流单号无");
                return ResultVO.success();
            } catch (Exception e) {
                log.error("振康手动供应商同步处方信息异常 orderId:{}", order, e);
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "振康手动更新物流信息失败.供应商同步处方信息异常");
                return ResultVO.failed("更新物流信息失败");
            }
        } else {
            //走更新物流信息逻辑
            String deliveryId = zkOrderInfoDTO.getExpressNo();
            if (StringUtils.isEmpty(deliveryId)) {
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "振康手动更新物流信息失败,供应商未返回物流信息");
                return ResultVO.failed("更新物流信息失败");
            }
            Long logisticsCompanyId = getZkLogisticsCompanyId(zkOrderInfoDTO);
            LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
            if (Objects.isNull(logisticsOrder)) {
                orderOperateHistoryService.saveLogisticsOrder(order.getId(), order.getOrderSn(), deliveryId, logisticsCompanyId, userName);
                String content = "振康手动更新物流信息成功,原物流公司为空，原物流单号为空";
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, content);
                return ResultVO.success();
            }
            if (logisticsOrder.getDeliveryId().equals(deliveryId) &&
                    logisticsOrder.getLogisticsCompanyId().equals(logisticsCompanyId)) {
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "振康手动更新物流信息成功,但物流信息无需更新");
            } else {
                orderOperateHistoryService.updateLogisticsOrder(deliveryId, logisticsCompanyId, logisticsOrder);
                String logisticsName = LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId());
                String content = "振康手动更新物流信息成功,原物流公司" + logisticsName + ",原物流单号" + logisticsOrder.getDeliveryId();
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, content);
                orderBusinessService.reFreshLogisticsByOrder(Collections.singletonList(order));
            }
            return ResultVO.success();
        }
    }

    /**
     * 振康物流公司转换
     */
    private Long getZkLogisticsCompanyId(ZkOrderInfoDTO zkOrderInfoDTO) {
        Long logisticsCompanyId = 5L;
        if (zkOrderInfoDTO.getExpressCompany().indexOf("顺丰") > -1) {
            logisticsCompanyId = 3L;
        } else if (zkOrderInfoDTO.getExpressCompany().indexOf("京东") > -1) {
            logisticsCompanyId = 6L;
        }
        return logisticsCompanyId;
    }
}
