package com.drstrong.health.order.third.supplier;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.config.LogisticsCompanyProperties;
import com.drstrong.health.order.constants.constant.AgencyConstant;
import com.drstrong.health.order.constants.enums.LogisticsCompanyEnum;
import com.drstrong.health.order.constants.enums.OrderReceiverTypeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.feign.IRecommendFeignClient;
import com.drstrong.health.order.model.deposit.LogisticsCompanyBO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.exception.DepositExceptionCodes;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.impl.OrderBusinessServiceImpl;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.third.party.model.deposit.*;
import com.drstrong.health.third.party.model.supplier.zb.enums.ZbEnum;
import com.drstrong.health.third.party.remote.api.supplier.zb.ZbRemoteApi;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description 海南中宝供应商的订单操作
 * @since 2023/9/8
 */
@Slf4j
@Service
public class HaiNanOrderOperateServiceImpl implements IOrderSupplierOperate {

    @Resource
    private IOrderService orderService;

    @Resource
    private ZbRemoteApi zbRemoteApi;

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private IRecommendFeignClient recommendFeignClient;

    @Resource
    private IDepositOrderInfoService depositOrderInfoService;

    @Resource
    private StockManageRemoteApi stockManageRemoteApi;

    @Resource
    private IDepositOrderStatusService depositOrderStatusService;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private LogisticsCompanyProperties logisticsCompanyProperties;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private OrderBusinessServiceImpl orderBusinessService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    private static final Integer MAX_QUERY_SIZE = 200;

    /**
     * 供应商类型
     */
    @Override
    public SupplierNewEnum getSupplierEnum() {
        return SupplierNewEnum.HAI_NAN;
    }

    /**
     * 海南中宝订单推送
     * 供应商四期需求：兼容中药+西药+健康辅助方订单
     *
     * @param orderDOList 待推送的订单信息
     */
    @Override
    public void uploadOrder(List<OrderDO> orderDOList) {
        if (CollectionUtil.isEmpty(orderDOList)) {
            return;
        }
        Set<Long> storeIds = orderDOList.stream().map(OrderDO::getStoreId).collect(Collectors.toSet());
        Map<Long, Long> storeAgencyMap = chineseRemoteApi.listAgencyByStoreIds(storeIds).getData().stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, AgencyStoreVO::getAgencyId));
        orderDOList.forEach(c -> {
            IOrderSupplierOperate orderSupplierOperate = orderSupplierOperateFactory.getOrderSupplierOperate(getSupplierEnum().getCode());
            orderSupplierOperate.sendOrderRequest(c, storeAgencyMap);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendOrderRequest(OrderDO orderDO, Map<Long, Long> storeAgencyMap) throws BusinessException {
        // 修改订单状态为推送中
        orderService.pushing(orderDO.getOrderSn(), null);
        String orderSn = orderDO.getOrderSn();
        try {
            //组装参数
            DepositOrder depositOrder = buildDepositOrderParam(orderDO, storeAgencyMap);
            //调用三方接口同步信息
            log.info("发送海南中宝进销存处方订单参数,depositOrder:{}", JSONObject.toJSONString(depositOrder));
            Result<OrderFeedbackBody> result = zbRemoteApi.sendOrderRequest(depositOrder, ZbEnum.HAI_NAN.getValue());
            if (Objects.isNull(result) || Boolean.FALSE.equals(result.isSuccess())) {
                log.error("发送海南中宝进销存处方订单异常,baseResult:{},ordersn:{}", JSONObject.toJSONString(result), orderDO.getOrderSn());
                throw new com.drstrong.health.common.exception.BusinessException(DepositExceptionCodes.DEPOSIT_SEND_MEDICINE_REQUEST_FAIL);
            }
            /**
             * 订单推送成功：
             *  1.保存三方进销存订单信息(oms_deposit_order_info)
             *  2.订单状态变更： 订单推送中 -- > 订单推送成功 (oms_order)
             *  3.库存变更: 扣减库存预占，增加库存占用(mq --> ware)
             *  4.父订单状态修改
             */
            DepositOrderInfoDO depositOrderInfoDO = DepositOrderInfoDO.builder()
                    .orderId(orderDO.getId())
                    .orderSn(orderDO.getOrderSn())
                    .storeId(orderDO.getStoreId())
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
            log.error("发送海南中宝进销存处方订单异常，订单编号:{}", orderDO.getOrderSn(), e);
            orderService.pushThirdStoreFail(orderSn, null);
        }
    }

    /**
     * 组装三方接口参数对象
     */
    private DepositOrder buildDepositOrderParam(OrderDO orderDO, Map<Long, Long> storeAgencyMap) {
        Integer agencyId = storeAgencyMap.get(orderDO.getStoreId()).intValue();
        Long patientId = orderDO.getUserId();
        //患者信息
        PatientVO patient = this.userRemotePlusService.selectByUcUserId(patientId);
        //根据订单商品获取对应的处方信息(包含处方ID)
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOS = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderDO.getOrderSn());
        List<OrderItemDO> orderItemDOList = orderItemService.findItemsByOrderSn(orderDO.getOrderSn());
        //订单收货人信息
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSnAndOrderType(orderDO.getParentOrderSn(), OrderReceiverTypeEnum.SHOPPING_ORDER.getCode());
        String expressAddress = new StringBuilder().append(orderReceiverDO.getProvince()).append(" ")
                .append(orderReceiverDO.getCity()).append(" ")
                .append(orderReceiverDO.getCounty()).append(" ")
                .append(orderReceiverDO.getDetailAddress()).toString();
        DepositPatient depositPatient = DepositPatient.builder()
                .id(patientId.toString())
                .patient_name(patient.getName())
                .id_card(patient.getIdCard())
                .patient_phone(patient.getPhone())
                .express_name(orderReceiverDO.getReceiverName())
                .express_phone(orderReceiverDO.getPhone())
                .express_address(expressAddress)
                .build();
        Map<Long, List<OrderItemPrescriptionDO>> businessIdMap = orderItemPrescriptionDOS.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
        Map<String, OrderItemDO> skuMap = orderItemDOList.stream().collect(Collectors.toMap(dto -> dto.getBusinessId() + "_" + dto.getSkuCode(), dto -> dto, (v1, v2) -> v1));
        Set<Long> recomIds = orderItemPrescriptionDOS.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet());
        String recomIdStrs = StringUtils.join(recomIds, ",");
        List<MedicationRecomBO> recomList = recommendFeignClient.getRecomList(recomIdStrs);
        Map<Long, MedicationRecomBO> recomBOMap = recomList.stream().collect(Collectors.toMap(MedicationRecomBO::getId, bo -> bo));
        DepositClinic clinic = new DepositClinic();
        clinic.setId(agencyId.toString());
        if (AgencyConstant.TONGLU_AGENCY.equals(agencyId)) {
            clinic.setName(AgencyConstant.TONGLU_AGENCY_NAME);
        } else {
            clinic.setName(AgencyConstant.HAINAN_AGENCY_NAME);
        }
        List<DepositPrescription> prescriptionList = new ArrayList<>();
        for (Long recomId : recomIds) {
            DepositPrescription prescription = new DepositPrescription();
            prescription.setId(recomId.toString());
            prescription.setClinic(clinic);
            MedicationRecomBO medicationRecomBO = recomBOMap.get(recomId);
            prescription.setDoctor_advice(medicationRecomBO.getAdvice());
            prescription.setDoctor_memo(medicationRecomBO.getPharmacyRemark());
            prescription.setSymptom(medicationRecomBO.getDiagnosis());
            prescription.setContraindications(medicationRecomBO.getTaboo());
            prescription.setTie_amount(medicationRecomBO.getPostsNum() + "");
            DepositDoctor doctor = DepositDoctor.builder()
                    .id(medicationRecomBO.getDoctorId().toString())
                    .name(medicationRecomBO.getDoctorName())
                    .build();
            prescription.setDoctor(doctor);
            if (OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
                //辅助方没有诊断
                List<DepositDiagnoses> diagnoses = Arrays.asList(DepositDiagnoses.builder().id("0").name("无").build());
                prescription.setDiagnoses(diagnoses);
            } else {
                List<DiagnosisBO> diagnosisBOList = recommendFeignClient.findByRecommendId(medicationRecomBO.getId());
                if (CollectionUtils.isEmpty(diagnosisBOList)) {
                    log.error("GSP进销存发处方异常,诊断信息异常,diagnosesStr:{},diagnosisBOList:{}", medicationRecomBO.getDiagnosis(), diagnosisBOList);
                    throw new com.drstrong.health.common.exception.BusinessException(DepositExceptionCodes.DEPOSIT_SEND_MEDICINE_REQUEST_FAIL);
                }
                List<DepositDiagnoses> diagnoses = Lists.newArrayList();
                for (DiagnosisBO bo : diagnosisBOList) {
                    DepositDiagnoses dd = DepositDiagnoses.builder()
                            .id(bo.getId().toString())
                            .name(bo.getName())
                            .build();
                    diagnoses.add(dd);
                }
                prescription.setDiagnoses(diagnoses);
            }
            List<OrderItemPrescriptionDO> recomDeatis = businessIdMap.get(recomId);
            ResultVO<Map<String, String>> resultVO = stockManageRemoteApi.getGoodsMap(recomDeatis.stream().map(OrderItemPrescriptionDO::getSkuCode).collect(Collectors.toSet()), orderDO.getSupplierId());
            Map<String, String> goodsMap = resultVO.getData();
            if (CollectionUtils.isEmpty(recomDeatis)) {
                log.error("进销存发处方异常,处方药品详情异常,recomId:{},recomDetailList:{}", recomId, JSONObject.toJSONString(recomDeatis));
                throw new com.drstrong.health.common.exception.BusinessException(DepositExceptionCodes.DEPOSIT_SEND_MEDICINE_REQUEST_FAIL);
            }
            List<DepositMedicines> medicines = Lists.newArrayList();
            Long price = 0L;
            for (OrderItemPrescriptionDO orderItemPrescriptionDO : recomDeatis) {
                OrderItemDO orderItemDO = skuMap.get(orderItemPrescriptionDO.getBusinessId() + "_" + orderItemPrescriptionDO.getSkuCode());
                if (Objects.isNull(orderItemDO)) {
                    continue;
                }
                String count = OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) ? BigDecimalUtil.mg2g(orderItemPrescriptionDO.getQuantity().longValue()).toString() : orderItemPrescriptionDO.getQuantity().toString();
                Long itemPrice = orderItemDO.getMedicineFee().longValue();
                Long itemSumamt = BigDecimal.valueOf(orderItemDO.getMedicineFee()).multiply(BigDecimalUtil.mg2g(orderItemDO.getQuantity().longValue())).longValue();
                price = price + itemSumamt;
                DepositMedicines depositMedicines = DepositMedicines.builder()
                        .medicine_id(goodsMap.get(orderItemPrescriptionDO.getSkuCode()))
                        .count(count)
                        .item_price(BigDecimalUtil.F2Y(itemPrice).toString())
                        .item_sumamt(BigDecimalUtil.F2Y(itemSumamt).toString())
                        .build();
                medicines.add(depositMedicines);
            }
            if (price == 0L) {
                price = orderDO.getProductTotalAmount().longValue();
            }
            prescription.setPrescriptionmedicines(medicines);
            prescription.setPrice(BigDecimalUtil.F2Y(price).toString());
            prescription.setPrescription_time(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now()));
            if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
                prescription.setPrescription_type(1);
            } else {
                prescription.setPrescription_type(0);
            }
            prescriptionList.add(prescription);
        }
        return DepositOrder.builder()
                .id(orderDO.getOrderSn())
                .patient(depositPatient)
                .prescription(prescriptionList)
                .build();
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
        Map<String, OrderDO> orderMap = orderDOList.stream().collect(Collectors.toMap(OrderDO::getOrderSn, o -> o, (o1, o2) -> o2));
        List<String> orderSns = orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList());
        List<List<String>> partition = Lists.partition(orderSns, MAX_QUERY_SIZE);
        for (List<String> orderSnList : partition) {
            String orderSnString = String.join(",", orderSnList);
            Result<OrderFeedbackBody> result;
            try {
                result = zbRemoteApi.getOrderState(orderSnString, ZbEnum.HAI_NAN.getValue());
            } catch (Exception e) {
                log.error("海南中宝同步订单状态异常 e:{},订单编号:{}", e, orderDOList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()));
                return;
            }
            if (Objects.isNull(result) || Objects.isNull(result.getData()) || CollectionUtils.isEmpty(result.getData().getOrderFeedback())) {
                log.warn("海南中宝同步处方信息返回参数为空,无需同步,订单编号为:{}", orderSnString);
                continue;
            }
            List<OrderFeedback> orderFeedbackList = result.getData().getOrderFeedback();
            for (OrderFeedback orderFeedback : orderFeedbackList) {
                OrderDO orderDO = orderMap.get(orderFeedback.getId());
                depositOrderStatusService.confirmOrderStatus(orderDO, BeanUtil.toBean(orderFeedback, com.drstrong.health.ware.model.deposit.OrderFeedback.class));
            }
        }
    }

    /**
     * 手动更新物流信息(CMS)
     *
     * @param order
     * @param userId
     * @param userName
     */
    @Override
    public ResultVO<Void> manualUpdateOrderLogistics(OrderDO order, Long userId, String userName) {
        String orderSn = order.getOrderSn();
        com.drstrong.health.ware.model.deposit.DepositParamVo depositParamVo = new com.drstrong.health.ware.model.deposit.DepositParamVo();
        depositParamVo.setBusinessIds(orderSn);
        Result<OrderFeedbackBody> result;
        try {
            result = zbRemoteApi.getOrderState(orderSn, ZbEnum.HAI_NAN.getValue());
        } catch (Exception e) {
            log.error("海南中宝同步订单状态异常e:{},订单编码:{}", e, order.getOrderSn());
            orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "海南中宝手动更新物流信息失败,供应商同步处方信息异常");
            return ResultVO.failed("更新物流信息失败");
        }
        if (Objects.isNull(result) || Objects.isNull(result.getData()) || CollectionUtils.isEmpty(result.getData().getOrderFeedback())) {
            log.warn("海南中宝同步处方信息返回参数为空，无需同步,参数:{}", JSONObject.toJSON(order));
            orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "海南中宝手动更新物流信息失败,供应商同步处方信息为空");
            return ResultVO.failed("更新物流信息失败,供应商返回信息为空");
        }
        OrderFeedback orderFeedback = result.getData().getOrderFeedback().get(0);
        log.info("海南中宝同步物流信息查询结果：{}", JsonUtils.toJSONString(orderFeedback));
        if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
            //订单确认逻辑
            try {
                depositOrderStatusService.confirmOrderStatus(order, BeanUtil.toBean(orderFeedback, com.drstrong.health.ware.model.deposit.OrderFeedback.class));
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "海南中宝手动更新物流信息成功,原物流公司无，原物流单号无");
                return ResultVO.success();
            } catch (Exception e) {
                log.error("海南中宝手动进销存同步处方信息异常e:{},订单编码:{}", e, order.getOrderSn());
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "海南中宝手动更新物流信息失败,供应商同步处方信息异常");
                return ResultVO.failed("物流信息获取成功,但更新订单信息失败");
            }
        } else {
            //走更新物流信息逻辑
            String deliveryId = orderFeedback.getDeliveryId();
            if (StringUtils.isEmpty(deliveryId)) {
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "海南中宝手动更新物流信息失败,供应商未返回物流信息");
                return ResultVO.failed("更新物流信息失败,供应商未返回物流信息");
            }
            Long logisticsCompanyId = getZbLogisticsCompanyId(orderFeedback.getExpressUnit(), deliveryId);
            LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
            if (Objects.isNull(logisticsOrder)) {
                orderOperateHistoryService.saveLogisticsOrder(order.getId(), order.getOrderSn(), deliveryId, logisticsCompanyId, userName);
                String content = "海南中宝手动更新物流信息成功,原物流公司为空，原物流单号为空";
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, content);
                return ResultVO.success();
            }
            if (logisticsOrder.getDeliveryId().equals(deliveryId) &&
                    logisticsOrder.getLogisticsCompanyId().equals(logisticsCompanyId)) {
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "海南中宝手动更新物流信息成功,但物流信息无需更新");
            } else {
                orderOperateHistoryService.updateLogisticsOrder(deliveryId, logisticsCompanyId, logisticsOrder);
                String logisticsName = LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId());
                String content = "海南中宝手动更新物流信息成功,原物流公司" + logisticsName + ",原物流单号" + logisticsOrder.getDeliveryId();
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, content);
                orderBusinessService.reFreshLogisticsByOrder(Collections.singletonList(order));
            }
            return ResultVO.success();
        }
    }

    /**
     * 中宝回调包含公司ID
     */
    private Long getZbLogisticsCompanyId(Long expressUnit, String deliveryId) {
        List<LogisticsCompanyBO> companys = logisticsCompanyProperties.getCompanys();
        Map<Long, Long> map = companys.stream().collect(Collectors.toMap(LogisticsCompanyBO::getExpressUnit, LogisticsCompanyBO::getCompanyId));
        return map.getOrDefault(expressUnit, this.getLogisticsCompanyIdDef(deliveryId));
    }

    /**
     * 中宝回调不包含公司ID
     */
    private Long getLogisticsCompanyIdDef(String deliveryId) {
        if (StringUtils.isBlank(deliveryId) || deliveryId.startsWith(LogisticsCompanyEnum.SF.getTag())) {
            return LogisticsCompanyEnum.SF.getId(); // 顺丰
        }
        if (deliveryId.startsWith(LogisticsCompanyEnum.JD.getTag())) {
            return LogisticsCompanyEnum.JD.getId(); // 京东
        } else {
            return LogisticsCompanyEnum.EMS.getId(); // 邮政
        }
    }

}
