package com.drstrong.health.order.service.eventTrace.factory;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.dto.recommend.WesternMedicationDrugCycleDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MindBodyEventTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOnlineReq;
import com.drstrong.health.common.vo.recom.WesternMedicationDrugCycleVO;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.content.DiagnosisActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.content.ItemActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.order.constants.enums.BuyWayEnum;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.feign.IAdAssistantFeignClient;
import com.drstrong.health.order.model.dto.MedicationDiagnosisDTO;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.old.DrMedicationRecomDiagnosis;
import com.drstrong.health.order.model.old.PrescriptionInstanceRelation;
import com.drstrong.health.order.model.vo.OrderMedicationRecomDrugCycleVO;
import com.drstrong.health.order.properties.EventUserProperties;
import com.drstrong.health.order.remote.outer.plus.FinanceRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.IncentiveBusinessRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.RecommendRemotePlus;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.service.IOrderItemService;
import com.drstrong.health.order.service.OmsOrderSkuIncentivePolicyService;
import com.drstrong.health.order.service.eventTrace.ICalculateService;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/9/10 14:50
 */
@Slf4j
@Configurable
public class OrderBuyEventRecordFactory extends AbstractOrderEventRecordFactory implements BusinessEventRecordFactory {

    private String orderSn;
    private List<OrderDO> subOrderDOList;
    private RecommendRemotePlus recommendRemotePlus;
    private OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService;
    private IOrderItemService orderItemService;
    private EventUserProperties eventUserProperties;
    private IAdAssistantFeignClient adAssistantFeignClient;
    private UserRemotePlusService userRemotePlusService;
    private IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus;
    private ICalculateService calculateService;
    private boolean isCompensation;
    private FinanceRemoteApiPlus financeRemoteApiPlus;


    public OrderBuyEventRecordFactory(String orderSn, List<OrderDO> subOrderDOList, OmsOrderSkuIncentivePolicyService omsOrderSkuIncentivePolicyService, IOrderItemService orderItemService, EventUserProperties eventUserProperties, IAdAssistantFeignClient adAssistantFeignClient, UserRemotePlusService userRemotePlusService, IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus, ICalculateService calculateService, boolean isCompensation, FinanceRemoteApiPlus financeRemoteApiPlus, RecommendRemotePlus recommendRemotePlus) {
        this.orderSn = orderSn;
        this.subOrderDOList = subOrderDOList;
        this.omsOrderSkuIncentivePolicyService = omsOrderSkuIncentivePolicyService;
        this.orderItemService = orderItemService;
        this.eventUserProperties = eventUserProperties;
        this.adAssistantFeignClient = adAssistantFeignClient;
        this.userRemotePlusService = userRemotePlusService;
        this.incentiveBusinessRemoteApiPlus = incentiveBusinessRemoteApiPlus;
        this.calculateService = calculateService;
        this.isCompensation = isCompensation;
        this.financeRemoteApiPlus = financeRemoteApiPlus;
        this.recommendRemotePlus = recommendRemotePlus;
    }

    /**
     * 根据事件类型生成工单相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            log.info("开始处理订单购买埋点, orderSn={}, subOrderList={}", orderSn, subOrderDOList);
            List<OrderDO> finalSubList = CollectionUtil.isNotEmpty(subOrderDOList) ? subOrderDOList.stream().filter(o -> !Objects.equals(o.getOrderType(), OrderTypeEnum.VIRTUAL_ORDER.getCode())).collect(Collectors.toList()) : new ArrayList<>();
            if (CollectionUtil.isEmpty(finalSubList)) {
                log.info("订单购买埋点处理结束：子订单为空");
                return businessEventRecordAddRequests;
            }

            List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList = omsOrderSkuIncentivePolicyService.getByOrderSns(finalSubList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList()), null);
            Map<String, List<OmsOrderSkuIncentivePolicyDO>> orderSkuIncentivePolicyMap = omsOrderSkuIncentivePolicyList.stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getOrderSn));
            Map<String, Long> policySerialNumberMap = getPolicySerialNumberMap(omsOrderSkuIncentivePolicyList);


            for (OrderDO orderDO : finalSubList) {
                processOrder(orderDO, businessEventRecordAddRequests, orderSkuIncentivePolicyMap, policySerialNumberMap);
            }

            BusinessEventRecordAddRequest businessEventRecordAddRequest = buildMindBodyObservationRecord(omsOrderSkuIncentivePolicyList, orderItemService.findItemsByOrderSns(finalSubList.stream().map(OrderDO::getOrderSn).collect(Collectors.toList())));
            if (!Objects.isNull(businessEventRecordAddRequest)) {
                businessEventRecordAddRequests.add(businessEventRecordAddRequest);
            }
            log.info("订单购买埋点处理结束：共生成埋点事件记录 businessEventRecordAddRequests:{}", JSON.toJSONString(businessEventRecordAddRequests));

            //更新用药周期
            if (CollectionUtils.isNotEmpty(omsOrderSkuIncentivePolicyList)){
                recommendRemotePlus.handleOnlineMedicationCyclePlanPurchase(
                        BeanUtil.copyToList(omsOrderSkuIncentivePolicyList, MedicationCyclePlanOnlineReq.class).stream().distinct().collect(Collectors.toList())
                );
            }
        } catch (Exception e) {
            log.error("处理订单 {} 时发生错误", orderSn, e);
        }

        return businessEventRecordAddRequests;
    }

    private void processOrder(OrderDO orderDO, List<BusinessEventRecordAddRequest> eventRecords, Map<String, List<OmsOrderSkuIncentivePolicyDO>> orderSkuIncentivePolicyMap, Map<String, Long> policySerialNumberMap) {
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList = orderSkuIncentivePolicyMap.get(orderDO.getOrderSn());
        List<OmsOrderSkuIncentivePolicyDO> recommendPolicies = distinctRecommendPolicies(filterPolicies(omsOrderSkuIncentivePolicyList, policy -> policy.getSourceType() == 4), policySerialNumberMap);
        List<OmsOrderSkuIncentivePolicyDO> chinesePolicies = distinctPolicies(filterPolicies(omsOrderSkuIncentivePolicyList, policy -> policy.getBusinessType() == 2));
        List<OmsOrderSkuIncentivePolicyDO> otherPolicies = filterPolicies(omsOrderSkuIncentivePolicyList, policy -> policy.getSourceType() != 4 && policy.getBusinessType() != 2);

        List<OmsOrderSkuIncentivePolicyDO> result = new ArrayList<>();
        List<OrderItemDO> orderItems = orderItemService.findItemsByOrderSn(orderDO.getOrderSn());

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
        handle(eventRecords, orderDO, policies, orderItems, EventTraceConstant.RECOMMEND_TRACE_TYPE_ORDER_BUY, eventUserProperties, adAssistantFeignClient, userRemotePlusService,
                incentiveBusinessRemoteApiPlus, calculateService, isCompensation, financeRemoteApiPlus);
    }

    private BusinessEventRecordAddRequest buildMindBodyObservationRecord(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, List<OrderItemDO> orderItemList) {
        if (CollectionUtils.isEmpty(omsOrderSkuIncentivePolicyList) || CollectionUtils.isEmpty(orderItemList)) {
            return null;
        }

        // 获取处方实例关系
        PrescriptionInstanceRelation prescriptionInstanceRelation = getPrescriptionInstanceRelation(omsOrderSkuIncentivePolicyList.get(0));
        if (prescriptionInstanceRelation == null) {
            return null;
        }

        // 筛选符合条件的商品
        List<OmsOrderSkuIncentivePolicyDO> filteredList = filterValidPolicies(omsOrderSkuIncentivePolicyList);
        if (CollectionUtils.isEmpty(filteredList)) {
            return null;
        }

        // 查询药品周期
        List<ItemActionProcessEventContent> itemList = new ArrayList<>();
        itemList.addAll(fetchChineseMedicineCycles(filteredList));
        itemList.addAll(fetchWesternMedicineCycles(filteredList));

        if (CollectionUtils.isEmpty(itemList)) {
            return null;
        }

        // 构建事件内容
        ActionProcessEventContent eventContent = new ActionProcessEventContent();
        eventContent.setBusinessId(orderSn);
        eventContent.setBusinessType(ActivityUserBindSourceEnum.PATIENT_BUY_TYPE.getCode().toString());
        eventContent.setDoctorId(prescriptionInstanceRelation.getDoctorId());
        eventContent.setUcDoctorId(prescriptionInstanceRelation.getUcDoctorId());
        eventContent.setPatientId(prescriptionInstanceRelation.getPatientId());
        eventContent.setUcPatientId(prescriptionInstanceRelation.getUcPatientId());
        eventContent.setItemList(itemList);

        // 查询诊断信息
        List<DiagnosisActionProcessEventContent> diagnosisList = fetchDiagnosisList(filteredList);
        if (CollectionUtils.isNotEmpty(diagnosisList)) {
            eventContent.setDiagnosisList(diagnosisList);
        }

        eventContent.setBusinessDetail(JSON.toJSONString(subOrderDOList));

        // 构建 BusinessEventRecordAddRequest
        return buildBusinessEventRequest(eventContent, prescriptionInstanceRelation);
    }

    // 获取处方实例关系
    private PrescriptionInstanceRelation getPrescriptionInstanceRelation(OmsOrderSkuIncentivePolicyDO policy) {
        if (policy == null || policy.getSerialNumber() == null) {
            return null;
        }
        return recommendRemotePlus.queryByInstanceSn(policy.getSerialNumber());
    }

    // 筛选符合业务类型的商品
    private List<OmsOrderSkuIncentivePolicyDO> filterValidPolicies(List<OmsOrderSkuIncentivePolicyDO> policies) {
        return policies.stream()
                .filter(policy -> policy.getBusinessType() == 1 || policy.getBusinessType() == 21)
                .collect(Collectors.toList());
    }

    // 查询中药周期
    private List<ItemActionProcessEventContent> fetchChineseMedicineCycles(List<OmsOrderSkuIncentivePolicyDO> policies) {
        List<ItemActionProcessEventContent> itemList = new ArrayList<>();
        List<OmsOrderSkuIncentivePolicyDO> chineseMedical = policies.stream()
                .filter(i -> i.getBusinessType() == 21)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(chineseMedical)) {
            return itemList;
        }

        List<String> serialNumbers = chineseMedical.stream()
                .map(OmsOrderSkuIncentivePolicyDO::getSerialNumber)
                .distinct()
                .collect(Collectors.toList());

        List<OrderMedicationRecomDrugCycleVO> medicationCycles = recommendRemotePlus.getMedicationDrugCycleBySerialNumbers(serialNumbers);
        if (CollectionUtils.isEmpty(medicationCycles)) {
            return itemList;
        }

        Map<String, OrderMedicationRecomDrugCycleVO> cycleMap = medicationCycles.stream()
                .collect(Collectors.toMap(OrderMedicationRecomDrugCycleVO::getSerialNumber, dto -> dto, (v1, v2) -> v1));

        for (OmsOrderSkuIncentivePolicyDO data : chineseMedical) {
            OrderMedicationRecomDrugCycleVO cycleVO = cycleMap.get(data.getSerialNumber());
            if (cycleVO != null) {
                ItemActionProcessEventContent item = new ItemActionProcessEventContent();
                item.setSerialNumber(data.getSerialNumber());
                item.setSkuCode(data.getSkuCode());
                item.setCycle(cycleVO.getDrugCycleResult());
                itemList.add(item);
            }
        }

        return itemList;
    }

    // 查询西药周期
    private List<ItemActionProcessEventContent> fetchWesternMedicineCycles(List<OmsOrderSkuIncentivePolicyDO> policies) {
        List<ItemActionProcessEventContent> itemList = new ArrayList<>();
        List<OmsOrderSkuIncentivePolicyDO> westernMedical = policies.stream()
                .filter(i -> i.getBusinessType() == 1)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(westernMedical)) {
            return itemList;
        }

        List<WesternMedicationDrugCycleDTO> cycleDTOList = westernMedical.stream()
                .map(data -> {
                    WesternMedicationDrugCycleDTO dto = new WesternMedicationDrugCycleDTO();
                    dto.setSerialNumber(data.getSerialNumber());
                    dto.setSkuCode(data.getSkuCode());
                    dto.setSourceCode(data.getSourceCode());
                    return dto;
                })
                .collect(Collectors.toList());

        List<WesternMedicationDrugCycleVO> medicationCycles = recommendRemotePlus.getWesternMedicationDrugCycle(cycleDTOList);
        if (CollectionUtils.isEmpty(medicationCycles)) {
            return itemList;
        }

        Map<String, WesternMedicationDrugCycleVO> cycleMap = medicationCycles.stream()
                .collect(Collectors.toMap(
                        vo -> vo.getSerialNumber() + "_" + vo.getSourceCode() + "_" + vo.getSkuCode(),
                        vo -> vo,
                        (existing, replacement) -> replacement
                ));

        for (OmsOrderSkuIncentivePolicyDO data : westernMedical) {
            WesternMedicationDrugCycleVO cycleVO = cycleMap.get(data.getSerialNumber() + "_" + data.getSourceCode() + "_" + data.getSkuCode());
            if (cycleVO != null) {
                ItemActionProcessEventContent item = new ItemActionProcessEventContent();
                item.setSerialNumber(cycleVO.getSerialNumber());
                item.setSkuCode(cycleVO.getSkuCode());
                item.setCycle(cycleVO.getDrugCycleResult());
                itemList.add(item);
            }
        }

        return itemList;
    }

    // 查询诊断信息
    private List<DiagnosisActionProcessEventContent> fetchDiagnosisList(List<OmsOrderSkuIncentivePolicyDO> policies) {
        List<String> serialNumbers = policies.stream()
                .map(OmsOrderSkuIncentivePolicyDO::getSerialNumber)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(serialNumbers)) {
            return Collections.emptyList();
        }

        MedicationDiagnosisDTO diagnosisDTO = new MedicationDiagnosisDTO();
        diagnosisDTO.setInstanceSns(serialNumbers);
        List<DrMedicationRecomDiagnosis> diagnoses = recommendRemotePlus.listDiagnosisBySerialNumber(diagnosisDTO);

        if (CollectionUtils.isEmpty(diagnoses)) {
            return Collections.emptyList();
        }

        return diagnoses.stream()
                .map(d -> {
                    DiagnosisActionProcessEventContent diagnosisContent = new DiagnosisActionProcessEventContent();
                    diagnosisContent.setDiagnosesId(String.valueOf(d.getDiagnosisId()));
                    return diagnosisContent;
                })
                .distinct()
                .collect(Collectors.toList());
    }

    // 构建 BusinessEventRecordAddRequest
    private BusinessEventRecordAddRequest buildBusinessEventRequest(ActionProcessEventContent eventContent, PrescriptionInstanceRelation prescriptionInstanceRelation) {
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.MIND_BODY_OBSERVATION.getCategory())
                .setBusinessType(EventTraceConstant.MIND_BODY_RECOMMEND_TRACE_TYPE_ORDER_BUY)
                .setBusinessId(orderSn)
                .setEventContent(JSON.toJSONString(eventContent))
                .setEventTime(LocalDateTimeUtil.now())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventUser(prescriptionInstanceRelation.getUcPatientId())
                .setEventType(MindBodyEventTypeEnum.MIND_BODY_PATIENT_BUY_PRESCRIPTION.getEventType())
                .setEventReason(MindBodyEventTypeEnum.MIND_BODY_PATIENT_BUY_PRESCRIPTION.getEventDesc());
        return request;
    }
}
