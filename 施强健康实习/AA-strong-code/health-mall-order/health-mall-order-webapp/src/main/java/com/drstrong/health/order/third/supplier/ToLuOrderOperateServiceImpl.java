package com.drstrong.health.order.third.supplier;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.order.config.LogisticsCompanyProperties;
import com.drstrong.health.order.constants.constant.AgencyConstant;
import com.drstrong.health.order.constants.enums.*;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.feign.IRecommendFeignClient;
import com.drstrong.health.order.model.deposit.LogisticsCompanyBO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.model.exception.DepositExceptionCodes;
import com.drstrong.health.order.model.vo.MedicationRecomInfoVO;
import com.drstrong.health.order.model.vo.OrderPrescriptionDetailVO;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.remote.outer.plus.WareRemotePlusService;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.service.impl.OrderBusinessServiceImpl;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.ware.enums.SupplierEnum;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.drstrong.health.ware.model.deposit.*;
import com.drstrong.health.ware.model.result.ResultVO;
import com.drstrong.health.ware.remote.api.DepositRemoteApi;
import com.drstrong.health.ware.remote.api.StockManageRemoteApi;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.b2c.mall.HealthPrescriptionVO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 桐庐供应商的订单操作
 *
 * @author liuqiuyi
 * @date 2022/8/20 15:01
 */
@Slf4j
@Service
public class ToLuOrderOperateServiceImpl implements IOrderSupplierOperate {

    @Resource
    private ChineseRemoteApi chineseRemoteApi;

    @Resource
    private DepositRemoteApi depositRemoteApi;

    @Resource
    private IDepositOrderInfoService depositOrderInfoService;

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemPrescriptionService orderItemPrescriptionService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private IOrderReceiverService orderReceiverService;

    @Resource
    private IRecommendFeignClient recommendFeignClient;

    @Resource
    private StockManageRemoteApi stockManageRemoteApi;

    @Resource
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;

    @Resource
    private IDepositOrderStatusService depositOrderStatusService;

    @Resource
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Resource
    private OrderBusinessServiceImpl orderBusinessService;

    @Resource
    private LogisticsCompanyProperties logisticsCompanyProperties;

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private RecommendRemotePlus recommendRemotePlus;

    @Resource
    private WareRemotePlusService wareRemotePlusService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;

    private static final String OPERATOR = SupplierEnum.TOLU_SUPPLIER.getValue();

    private static final Integer MAX_QUERY_SIZE = 20;

    /**
     * 供应商
     */
    @Override
    public SupplierNewEnum getSupplierEnum() {
        return SupplierNewEnum.TONG_LU;
    }

    /**
     * 上传订单到供应商
     * 供应商四期需求：兼容中药+西药+健康订单
     */
    @Override
    public void uploadOrder(List<OrderDO> orderDOList) {
        Set<Long> storeIds = orderDOList.stream().map(OrderDO::getStoreId).collect(Collectors.toSet());
        Map<Long, Long> storeAgencyMap = chineseRemoteApi.listAgencyByStoreIds(storeIds).getData().stream().collect(Collectors.toMap(AgencyStoreVO::getStoreId, AgencyStoreVO::getAgencyId));
        orderDOList.forEach(c -> {
            IOrderSupplierOperate orderSupplierOperate = orderSupplierOperateFactory.getOrderSupplierOperate(getSupplierEnum().getCode());
            orderSupplierOperate.sendOrderRequest(c, storeAgencyMap);
        });
    }

    /**
     * 发送桐庐进销存处方订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendOrderRequest(OrderDO orderDO, Map<Long, Long> storeAgencyMap) {
        // 修改订单状态为推送中
        orderService.pushing(orderDO.getOrderSn(), null);
        String orderSn = orderDO.getOrderSn();
        try {
            Integer agencyId = storeAgencyMap.get(orderDO.getStoreId()).intValue();
            //封装参数
            DepositOrder depositOrder = buildDepositOrderParam(orderDO, agencyId);
            //调用三方同步信息
            log.info("invoke ToLuOrderOperateServiceImpl.sendOrderRequest depositOrder:{}", JSONObject.toJSONString(depositOrder));
            BaseResult baseResult = depositRemoteApi.sendOrderRequest(agencyId, depositOrder);
            if (!"OK".equals(baseResult.getResult()) && !baseResult.getErrorDescription().endsWith("重复")) {
                log.error("发送桐庐进销存发处方异常,baseResult:{},ordersn:{}", JSONObject.toJSONString(baseResult), orderDO.getOrderSn());
                throw new BusinessException(DepositExceptionCodes.DEPOSIT_SEND_MEDICINE_REQUEST_FAIL);
            }
            /**
             * 订单推送成功：
             *  1.保存三方进销存订单信息(oms_deposit_order_info)
             *  2.订单状态变更： 订单推送中 -- > 订单推送成功 (oms_order)
             *  3.库存变更: 扣减库存预占，增加库存占用(mq --> ware)
             *  4.父订单状态修改
             */
            log.info("发送桐庐中宝进销存处方订单参数成功,订单编号为:{}", orderSn);
            DepositOrderInfoDO depositOrderInfoDO = new DepositOrderInfoDO();
            depositOrderInfoDO.setStoreId(orderDO.getStoreId());
            depositOrderInfoDO.setOrderId(orderDO.getId());
            depositOrderInfoDO.setOrderSn(orderSn);
            depositOrderInfoDO.setCreatedBy(OPERATOR);
            depositOrderInfoDO.setChangedBy(OPERATOR);
            depositOrderInfoDO.setOrderStatus(DepositOrderInfoDO.confirm_status);
            depositOrderInfoService.save(depositOrderInfoDO);
            orderService.pushThirdStoreSuccess(orderSn, null);
        } catch (Exception e) {
            /**
             * 订单推送失败：
             *  1.订单状态变更： 订单推送中 -- > 订单推送失败
             *  等待下次定时任务推送
             */
            log.error("发送桐庐进销存发处方异常,orderSn:{}", orderDO.getOrderSn(), e);
            orderService.pushThirdStoreFail(orderSn, null);
        }
    }

    /**
     * 组装中药参数,复制的之前的
     *
     * @author liuqiuyi
     * @date 2024/3/25 16:44
     */
    private DepositOrder buildChineseOrderParam(OrderDO orderDO, Integer agencyId) {
        Long patientId = orderDO.getUserId();
        String orderSn = orderDO.getOrderSn();
        String parentOrderSn = orderDO.getParentOrderSn();
        List<OrderItemPrescriptionDO> orderItemPrescriptionDOS = orderItemPrescriptionService.getOrderItemPrescriptionListByOrderSn(orderSn);
        List<OrderItemDO> itemsByOrderSn = orderItemService.findItemsByOrderSn(orderSn);
        PatientVO patient = this.userRemotePlusService.selectByUcUserId(patientId);
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSnAndOrderType(parentOrderSn, OrderReceiverTypeEnum.SHOPPING_ORDER.getCode());
        StringBuilder expressAddress = new StringBuilder();
        expressAddress.append(orderReceiverDO.getProvince()).append(" ").append(orderReceiverDO.getCity()).append(" ")
                .append(orderReceiverDO.getCounty()).append(" ").append(orderReceiverDO.getDetailAddress());
        MedicationRecomInfoVO recomInfo = recommendFeignClient.getRecomInfo(orderItemPrescriptionDOS.get(0).getBusinessId());
        DepositPatient depositPatient = DepositPatient.builder()
                .id(patientId.toString())
                .patient_name(recomInfo.getPatientName())
                .id_card(patient.getIdCard())
                .patient_phone(patient.getPhone())
                .express_name(orderReceiverDO.getReceiverName())
                .express_phone(orderReceiverDO.getPhone())
                .express_address(expressAddress.toString())
                .sex(recomInfo.getPatientGender() + "")
                .age(String.valueOf(recomInfo.getPatientAge()))
                .build();
        Map<Long, List<OrderItemPrescriptionDO>> businessIdMap = orderItemPrescriptionDOS.stream().collect(Collectors.groupingBy(OrderItemPrescriptionDO::getBusinessId));
        Map<String, OrderItemDO> skuMap = itemsByOrderSn.stream().collect(Collectors.toMap(OrderItemDO::getSkuCode, Function.identity()));
        Set<Long> recomIds = orderItemPrescriptionDOS.stream().map(OrderItemPrescriptionDO::getBusinessId).collect(Collectors.toSet());
        StringBuilder sb = new StringBuilder();
        recomIds.forEach(recomId -> sb.append(recomId + ","));
        String recomIdStrs = sb.substring(0, sb.length() - 1);
        log.info("invoke recommendFeignClient.getRecomList param:{}", JSONUtil.toJsonStr(recomIdStrs));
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
        Map<Long, PrescriptionSimpleInstanceBO> instanceBOMap = recommendRemotePlus.getByInstantIds(recomIds);
        for (Long recomId : recomIds) {
            PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO = instanceBOMap.get(recomId);
            DepositPrescription prescription = new DepositPrescription();
            prescription.setId(recomId.toString());
            prescription.setClinic(clinic);
            MedicationRecomBO medicationRecomBO = recomBOMap.get(recomId);
            prescription.setDosage(getUsageStr(medicationRecomBO.getUsageDosage()).toString());
            prescription.setDoctor_advice(medicationRecomBO.getAdvice());
            prescription.setDoctor_memo(medicationRecomBO.getPharmacyRemark());
            prescription.setSymptom(medicationRecomBO.getDiagnosis());
            if (null != prescriptionSimpleInstanceBO && PrescriptionBusinessTypeEnum.isAgreementPrescriptionType(prescriptionSimpleInstanceBO.getInstanceBusinessType())) {
                prescription.setPrescription_form(String.valueOf(prescriptionSimpleInstanceBO.getDosageType()));
                prescription.setPrescription_name(prescriptionSimpleInstanceBO.getPrescriptionName());
                prescription.setGoodsno_precompounded(prescriptionSimpleInstanceBO.getZbProductCode());
            } else {
                prescription.setPrescription_form(String.valueOf(Optional.ofNullable(prescriptionSimpleInstanceBO).map(PrescriptionSimpleInstanceBO::getDosageType).orElse(1)));
            }
            prescription.setContraindications(medicationRecomBO.getTaboo());
            prescription.setTie_amount(medicationRecomBO.getPostsNum() + "");
            DepositDoctor doctor = DepositDoctor.builder().id(medicationRecomBO.getDoctorId().toString()).name(medicationRecomBO.getDoctorName()).build();
            prescription.setDoctor(doctor);
            List<DiagnosisBO> diagnosisBOList = recommendFeignClient.findByRecommendId(medicationRecomBO.getId());
            if (CollectionUtils.isEmpty(diagnosisBOList)) {
                log.error("进销存发处方异常,诊断信息异常,diagnosesStr:{},diagnosisBOList:{}", medicationRecomBO.getDiagnosis(), diagnosisBOList);
                throw new BusinessException(DepositExceptionCodes.DEPOSIT_SEND_MEDICINE_REQUEST_FAIL);
            }
            List<DepositDiagnoses> diagnoses = new ArrayList<>();
            for (DiagnosisBO bo : diagnosisBOList) {
                DepositDiagnoses dd = DepositDiagnoses.builder().id(bo.getId().toString()).name(bo.getName()).build();
                diagnoses.add(dd);
            }
            prescription.setDiagnoses(diagnoses);
            List<OrderItemPrescriptionDO> recomDeatis = businessIdMap.get(recomId);
            ResultVO<Map<String, String>> resultVO = stockManageRemoteApi.getGoodsMap(recomDeatis.stream().map(OrderItemPrescriptionDO::getSkuCode).collect(Collectors.toSet()), orderDO.getSupplierId());
            Map<String, String> goodsMap = resultVO.getData();
            if (CollectionUtils.isEmpty(recomDeatis)) {
                log.error("进销存发处方异常,处方药品详情异常,recomId:{},recomDetailList:{}", recomId, JSONObject.toJSONString(recomDeatis));
                throw new BusinessException(DepositExceptionCodes.DEPOSIT_SEND_MEDICINE_REQUEST_FAIL);
            }
            List<DepositMedicines> medicines = new ArrayList<>();
            Long price = 0L;
            for (OrderItemPrescriptionDO bo : recomDeatis) {
                OrderItemDO orderItemDO = skuMap.get(bo.getSkuCode());
                if (Objects.isNull(orderItemDO)) {
                    continue;
                }
                Long itemPrice = orderItemDO.getMedicineFee().longValue();
                Long itemSumamt = BigDecimal.valueOf(orderItemDO.getMedicineFee()).multiply(BigDecimalUtil.mg2g(orderItemDO.getQuantity().longValue())).longValue();
                price = price + itemSumamt;
                DepositMedicines dm = DepositMedicines.builder().medicine_id(goodsMap.get(bo.getSkuCode()))
                        .count(BigDecimalUtil.mg2g(bo.getQuantity().longValue()).toString())
                        .item_price(BigDecimalUtil.F2Y(itemPrice).toString())
                        .item_sumamt(BigDecimalUtil.F2Y(itemSumamt).toString())
                        .build();
                medicines.add(dm);
            }
            if (OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
                List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOS = omsOrderSkuIncentivePolicyService.getByOrderSn(orderSn);
                if (CollectionUtils.isNotEmpty(omsOrderSkuIncentivePolicyDOS)) {
                    OmsOrderSkuIncentivePolicyDO orderSkuIncentivePolicyDO = omsOrderSkuIncentivePolicyDOS.iterator().next();
                    if (StrUtil.isNotEmpty(orderSkuIncentivePolicyDO.getSaleFeeInfo())) {
                        OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSONObject.parseObject(orderSkuIncentivePolicyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
                        price = saleFeeInfo.getMedicineFee().longValue();
                    }
                }
            }
            if (price == 0L) {
                price = orderDO.getProductTotalAmount().longValue();
            }
            prescription.setPrescriptionmedicines(medicines);
            prescription.setPrice(BigDecimalUtil.F2Y(price).toString());
            prescription.setPrescription_time(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(LocalDateTime.now()));
            prescription.setPrescription_type(1);
            // prescriptionSimpleInstanceBO.prescriptionSn是处方编号，那可以通过处方编号去查找对应的处方来获取功效和适用人群
            // 调用远程接口获取中药处方扩展信息（用效、适用人群）
            if (ObjectUtil.isNotNull(prescriptionSimpleInstanceBO) && ObjectUtil.isNotNull(prescriptionSimpleInstanceBO.getPrescriptionSn())) {
                Map<String, ChinesePrescriptionInfoVO> chinesePrescriptionInfoVOMap = recommendRemotePlus.getMapByPrescriptionSnList(Collections.singletonList(prescriptionSimpleInstanceBO.getPrescriptionSn()));
                ChinesePrescriptionInfoVO chinesePrescriptionInfoVO = chinesePrescriptionInfoVOMap.get(prescriptionSimpleInstanceBO.getPrescriptionSn());
                if (Objects.nonNull(chinesePrescriptionInfoVO)) {
                    if (Objects.nonNull(chinesePrescriptionInfoVO.getEfficacy())) {
                        prescription.setEffect(chinesePrescriptionInfoVO.getEfficacy());
                    }
                    if (Objects.nonNull(chinesePrescriptionInfoVO.getIndications())) {
                        prescription.setIndications(chinesePrescriptionInfoVO.getIndications());
                    }
                }
            }
            prescriptionList.add(prescription);
        }
        return DepositOrder.builder()
                .id(orderSn)
                .patient(depositPatient)
                .prescription(prescriptionList)
                .build();
    }

    /**
     * 组装西药或者健康辅助方数据
     *
     * @author liuqiuyi
     * @date 2024/3/25 16:45
     */
    private DepositOrder buildWesternOrHealthOrderParam(OrderDO orderDO, Integer agencyId) {
        Long patientId = orderDO.getUserId();
        String orderSn = orderDO.getOrderSn();
        // 1.获取收货人信息
        PatientVO patient = userRemotePlusService.selectByUcUserId(patientId);
        OrderReceiverDO orderReceiverDO = orderReceiverService.findReceiverByOrderSnAndOrderType(orderDO.getParentOrderSn(), OrderReceiverTypeEnum.SHOPPING_ORDER.getCode());
        String expressAddress = orderReceiverDO.getProvince() + " " + orderReceiverDO.getCity() + " " + orderReceiverDO.getCounty() + " " + orderReceiverDO.getDetailAddress();
        DepositPatient depositPatient = DepositPatient.builder()
                .id(patientId.toString())
                .patient_name(patient.getName())
                .id_card(patient.getIdCard())
                .patient_phone(patient.getPhone())
                .express_name(orderReceiverDO.getReceiverName())
                .express_phone(orderReceiverDO.getPhone())
                .express_address(expressAddress)
                .build();
        // 2.获取处方信息和药品详情
        Map<Long, List<OrderItemDO>> recommendIdOrderItemListMap = orderItemService.findItemsByOrderSn(orderSn).stream().collect(Collectors.groupingBy(OrderItemDO::getBusinessId));
        Map<Long, List<OmsOrderSkuIncentivePolicyDO>> orderSkuIncentivePolicyDOMap = omsOrderSkuIncentivePolicyService.getByOrderSn(orderSn).stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getBusinessId));
        Set<Long> recommendIds = recommendIdOrderItemListMap.keySet();
        Map<Long, MedicationRecomBO> recommendIdRecomBoMap = null;
        Map<Long, HealthPrescriptionVO> healthRecommendIdRecomBoMap = null;
        if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
            recommendIdRecomBoMap = recommendFeignClient.getRecomList(CollectionUtil.join(recommendIds, ","))
                    .stream().collect(Collectors.toMap(MedicationRecomBO::getId, bo -> bo));
        } else {
            healthRecommendIdRecomBoMap = recommendFeignClient.getHealthPrescription(recommendIds).getData()
                    .stream().collect(Collectors.toMap(HealthPrescriptionVO::getPrescriptionId, bo -> bo));
        }
        // 3.查询三方编码
        Set<String> skuCodes = recommendIdOrderItemListMap.values().stream().flatMap(Collection::stream).map(OrderItemDO::getSkuCode).collect(Collectors.toSet());
        Map<String, String> skuCodeThreeCodeMap = wareRemotePlusService.getGoodsMap(skuCodes, orderDO.getSupplierId());
        // 4.医院信息
        DepositClinic clinic = new DepositClinic();
        clinic.setId(agencyId.toString());
        if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
            clinic.setName(AgencyContant.TONGLU_AGENCY_NAME);
        } else {
            clinic.setName(AgencyContant.HAINAN_AGENCY_NAME);
        }
        // 5.开始组装处方数据
        List<DepositPrescription> prescriptionList = Lists.newArrayListWithCapacity(recommendIds.size());
        for (Long recomId : recommendIds) {
            DepositPrescription prescription = new DepositPrescription();
            prescription.setId(recomId.toString());
            prescription.setClinic(clinic);
            if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
                MedicationRecomBO medicationRecomBO = recommendIdRecomBoMap.get(recomId);
                DepositDoctor doctor = DepositDoctor.builder().id(medicationRecomBO.getDoctorId().toString()).name(medicationRecomBO.getDoctorName()).build();
                prescription.setDoctor(doctor);
                // 诊断数据
                List<DepositDiagnoses> diagnosisBOList = recommendFeignClient.findByRecommendId(medicationRecomBO.getId())
                        .stream().map(diagnosisBO -> DepositDiagnoses.builder().id(diagnosisBO.getId().toString()).name(diagnosisBO.getName()).build())
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(diagnosisBOList)) {
                    log.error("进销存发处方异常,诊断信息异常,处方id:{}", medicationRecomBO.getId());
                    throw new BusinessException(DepositExceptionCodes.DEPOSIT_SEND_MEDICINE_REQUEST_FAIL);
                }
                prescription.setDiagnoses(diagnosisBOList);
            } else {
                HealthPrescriptionVO healthPrescriptionVO = healthRecommendIdRecomBoMap.get(recomId);
                DepositDoctor doctor = DepositDoctor.builder().id(healthPrescriptionVO.getDoctorId().toString()).name(healthPrescriptionVO.getDoctorName()).build();
                prescription.setDoctor(doctor);
                // 辅助方没有诊断
                prescription.setDiagnoses(Lists.newArrayList(DepositDiagnoses.builder().id("0").name("无").build()));
            }
            // 药品详情
            List<DepositMedicines> medicines = Lists.newArrayListWithCapacity(recommendIdOrderItemListMap.values().size());
            int price = 0;
            List<OrderItemDO> orderItemDOS = recommendIdOrderItemListMap.get(recomId);
            Map<String, List<OmsOrderSkuIncentivePolicyDO>> policyDOMap = orderSkuIncentivePolicyDOMap.get(recomId).stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getSkuCode));
            for (OrderItemDO orderItemDO : orderItemDOS) {
                Integer productAmount = orderItemDO.getMedicineFee();
                int sumAmt = 0;
                List<OmsOrderSkuIncentivePolicyDO> policyDOS = policyDOMap.get(orderItemDO.getSkuCode());
                if (CollectionUtil.isNotEmpty(policyDOS)) {
                    for (OmsOrderSkuIncentivePolicyDO policyDO : policyDOS) {
                        OrderPrescriptionDetailVO.SaleFeeInfo saleFeeInfo = JSON.parseObject(policyDO.getSaleFeeInfo(), OrderPrescriptionDetailVO.SaleFeeInfo.class);
                        sumAmt = sumAmt + saleFeeInfo.getMedicineFee().setScale(0, RoundingMode.HALF_UP).intValue();
                    }
                }
                DepositMedicines dm = DepositMedicines.builder()
                        .medicine_id(skuCodeThreeCodeMap.get(orderItemDO.getSkuCode()))
                        .count(orderItemDO.getQuantity().toString())
                        .item_price(BigDecimalUtil.F2Y(Long.valueOf(productAmount)).toString())
                        .item_sumamt(BigDecimalUtil.F2Y((long) sumAmt).toString())
                        .build();
                medicines.add(dm);
                price += sumAmt;
            }
            prescription.setPrescriptionmedicines(medicines);
            prescription.setPrice(BigDecimalUtil.F2Y((long) price).toString());
            prescription.setPrescription_time(DateUtils.dateToStr(LocalDateTime.now(), DateUtils.YYMMDD_HHMMSS));
            prescriptionList.add(prescription);
        }
        return DepositOrder.builder()
                .id(orderSn)
                .patient(depositPatient)
                .prescription(prescriptionList)
                .build();
    }

    /**
     * 组装三方接口参数对象
     */
    private DepositOrder buildDepositOrderParam(OrderDO orderDO, Integer agencyId) {
        DepositOrder depositOrder = null;
        if (OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) || OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(orderDO.getOrderType())) {
            depositOrder = buildChineseOrderParam(orderDO, agencyId);
        } else if (OrderTypeEnum.WESTERN_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) || OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType())) {
            depositOrder = buildWesternOrHealthOrderParam(orderDO, agencyId);
        }
        return depositOrder;
    }

    private StringBuilder getUsageStr(String usageDosage) {
        StringBuilder sb = new StringBuilder();
        UsageBO usage = JSONObject.parseObject(usageDosage, UsageBO.class);
        sb.append(usage.getMode() + "；");
//        sb.append(usage.getPostsNum() + "帖；");
        sb.append(usage.getTakeMode() + "；");
        sb.append(usage.getTakeTime());
        return sb;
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
            String orderSnString = String.join(",", orderSnList);
            DepositParamVo depositParamVo = new DepositParamVo();
            depositParamVo.setBusinessIds(orderSnString);
            OrderFeedbackResult normalResult = depositRemoteApi.getOrderState(agencyId, depositParamVo);

            if (!"OK".equals(normalResult.getResult())) {
                log.error("进销存同步处方信息异常,订单编号为:{},normalResult:{}", orderSnString, JSONObject.toJSONString(normalResult));
                return;
            }
            if (normalResult.getBody() == null) {
                log.warn("进销存同步处方信息失败,订单编号为:{},normalResult:{}", orderSnString, JSONObject.toJSONString(normalResult));
                return;
            }
            List<OrderFeedback> orderFeedbackList = normalResult.getBody().getOrderFeedback();
            if (CollectionUtils.isEmpty(orderFeedbackList)) {
                log.warn("进销存同步处方信息失败,订单编号为:{},normalResult:{}", orderSnString, JSONObject.toJSONString(normalResult));
                return;
            }
            for (OrderFeedback orderFeedback : orderFeedbackList) {
                String id = orderFeedback.getId();
                OrderDO orderDO = orderMap.get(id);
                if (Objects.isNull(orderDO)) {
                    log.error("桐庐中宝返回的订单编号不存在,参数为:{}", id);
                    continue;
                }
                depositOrderStatusService.confirmOrderStatus(orderDO, orderFeedback);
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
        DepositParamVo depositParamVo = new DepositParamVo();
        depositParamVo.setBusinessIds(orderSn);
        OrderFeedbackResult normalResult = depositRemoteApi.getOrderState(agencyId.intValue(), depositParamVo);
        if (!"OK".equals(normalResult.getResult())) {
            log.error("桐庐中宝同步处方信息失败,normalResult:{}", JSONObject.toJSONString(normalResult));
            orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息失败。供应商同步处方信息异常");
            return ResultVO.failed("更新物流信息失败");
        }
        if (normalResult.getBody() == null) {
            log.warn("供应商同步处方信息失败,normalResult:{}", JSONObject.toJSONString(normalResult));
            orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息失败。供应商同步处方信息异常");
            return ResultVO.failed("更新物流信息失败");
        }
        List<OrderFeedback> orderFeedbackList = normalResult.getBody().getOrderFeedback();
        if (CollectionUtils.isEmpty(orderFeedbackList)) {
            log.warn("供应商同步处方信息失败,normalResult:{}", JSONObject.toJSONString(normalResult));
            orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息失败。供应商同步处方信息异常");
            return ResultVO.failed("更新物流信息失败");
        }
        OrderFeedback orderFeedback = orderFeedbackList.get(0);
        log.info("桐庐中宝物流查询结果：{}", JsonUtils.toJSONString(orderFeedback));
        if (OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode().equals(order.getOrderSubStatus())) {
            //走定时任务确认订单逻辑
            try {
                depositOrderStatusService.confirmOrderStatus(order, orderFeedback);
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息成功。原物流公司无，原物流单号无");
                return ResultVO.success();
            } catch (Exception e) {
                log.error("进销存同步处方信息异常 orderId:{}", order, e);
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息失败,供应商同步处方信息异常");
                return ResultVO.failed("更新物流信息失败");
            }
        } else {
            //走更新物流信息逻辑
            String deliveryId = orderFeedback.getDeliveryId();
            if (StringUtils.isEmpty(deliveryId)) {
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "更新物流信息失败。供应商未返回物流信息");
                return ResultVO.failed("更新物流信息失败");
            }
            Long logisticsCompanyId = getZbLogisticsCompanyId(orderFeedback.getExpressUnit(), deliveryId);
            LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
            if (Objects.isNull(logisticsOrder)) {
                orderOperateHistoryService.saveLogisticsOrder(order.getId(), order.getOrderSn(), deliveryId, logisticsCompanyId, userName);
                String content = "桐庐更新物流信息成功。原物流公司为空，原物流单号为空";
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, content);
                return ResultVO.success();
            }
            boolean flag = logisticsOrder.getDeliveryId().equals(deliveryId) && logisticsOrder.getLogisticsCompanyId().equals(logisticsCompanyId);
            if (flag) {
                orderOperateHistoryService.sendLog(userId, order.getOrderSubStatus(), orderSn, "桐庐获取物流信息成功。但物流信息无更新");
            } else {
                orderOperateHistoryService.updateLogisticsOrder(deliveryId, logisticsCompanyId, logisticsOrder);
                String logisticsName = LogisticsCompanyEnum.getNameById(logisticsOrder.getLogisticsCompanyId());
                String content = "桐庐更新物流信息成功。原物流公司" + logisticsName + "，原物流单号" + logisticsOrder.getDeliveryId();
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
