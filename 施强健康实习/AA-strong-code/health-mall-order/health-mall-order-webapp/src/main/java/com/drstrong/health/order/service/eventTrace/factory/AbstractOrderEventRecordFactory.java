package com.drstrong.health.order.service.eventTrace.factory;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.model.trace.recommend.PrescriptionInfo;
import com.drstrong.health.common.model.trace.recommend.SaleFeeInfo;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionEventContent;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.finance.model.enums.calculate.CalculateTypeEnum;
import com.drstrong.health.finance.model.enums.calculate.indicator.CalculateOwnerTypeEnum;
import com.drstrong.health.finance.model.enums.policy.PolicyCommissionTypeEnum;
import com.drstrong.health.finance.model.enums.policy.PolicyTypeEnum;
import com.drstrong.health.finance.model.request.policy.CommonPolicyInfoRequest;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.feign.IAdAssistantFeignClient;
import com.drstrong.health.order.model.dto.SkuPolicyDTO;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.properties.EventUserProperties;
import com.drstrong.health.order.remote.outer.plus.FinanceRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.IncentiveBusinessRemoteApiPlus;
import com.drstrong.health.order.remote.outer.plus.UserRemotePlusService;
import com.drstrong.health.order.service.eventTrace.ICalculateService;
import com.drstrong.health.product.model.enums.EarningPolicyTypeEnum;
import com.drstrong.health.product.model.request.sku.QueryRecommendPolicyResponse;
import com.drstrong.health.product.model.request.sku.QuerySkuIncentivePolicyResponse;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/9/10 14:50
 */
@Slf4j
public class AbstractOrderEventRecordFactory {

    public Map<String, String> buildOrderContentResultMap(IAdAssistantFeignClient adAssistantFeignClient, ICalculateService calculateService,
                                                          IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus, EventUserProperties eventUserProperties, UserRemotePlusService userRemotePlusService,
                                                          OrderDO orderDO, List<OrderItemDO> orderItemList, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, Boolean refundFlag, boolean isCompensation, FinanceRemoteApiPlus financeRemoteApiPlus) {
        DoctorVO doctorVO = userRemotePlusService.selectDoctorById(orderItemList.get(0).getDoctorId());
        Map<String, String> resultMap = buildBaseMap(orderItemList, Collections.singletonList(orderDO), omsOrderSkuIncentivePolicyList, adAssistantFeignClient, doctorVO);
        if (CollectionUtil.isEmpty(omsOrderSkuIncentivePolicyList)) {
            log.warn("No incentive policies found. Skipping new income calculation.");
            return resultMap;
        }

        try {
            log.info("--- 启用 新收入模式计算规则方法 start newIncomeCalculateMethod ---");
            buildNewIncomeResultMap(resultMap, omsOrderSkuIncentivePolicyList, refundFlag, Date.from(Optional.ofNullable(orderDO.getPaymentTime()).orElse(orderDO.getCreatedAt()).atZone(ZoneId.systemDefault()).toInstant()), financeRemoteApiPlus, doctorVO, isCompensation);
        } catch (Exception e) {
            log.error("--- 启用 新收入模式计算规则方法 error ---", e);
        }

        try {
            log.info("--- 启用 新计算规则方法 start newCalculateMethod ---");
            buildResultMap(resultMap, omsOrderSkuIncentivePolicyList, refundFlag, Date.from(Optional.ofNullable(orderDO.getPaymentTime()).orElse(orderDO.getCreatedAt()).atZone(ZoneId.systemDefault()).toInstant()), financeRemoteApiPlus, doctorVO, isCompensation);
        } catch (Exception e) {
            log.error("--- 启用 新计算规则方法 error ---", e);
        }

        try {
            log.info("--- 启用 旧计算规则方法 start oldCalculateMethod ---");
            buildOldResultMap(calculateService, incentiveBusinessRemoteApiPlus, eventUserProperties, userRemotePlusService, orderDO, orderItemList, omsOrderSkuIncentivePolicyList, refundFlag, resultMap, doctorVO);
        } catch (Exception e) {
            log.error("--- 启用 旧计算规则方法 error ---", e);
        }

        return resultMap;
    }

    private void buildNewIncomeResultMap(Map<String, String> resultMap, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, Boolean refundFlag, Date eventTime, FinanceRemoteApiPlus financeRemoteApiPlus, DoctorVO doctorVO, boolean isCompensation) {
        Map<String, CommonPolicyInfoResponse> skuPolicyMap = getSkuPolicyMap(omsOrderSkuIncentivePolicyList, financeRemoteApiPlus, doctorVO);

        List<PrescriptionInfo> prescriptionInfos = getPrescriptionInfos(omsOrderSkuIncentivePolicyList, refundFlag, eventTime, isCompensation, skuPolicyMap);

        PrescriptionEventContent prescriptionEventContent = new PrescriptionEventContent();
        prescriptionEventContent.setPrescriptionInfo(prescriptionInfos);
        prescriptionEventContent.setRefundFlag(refundFlag);
        prescriptionEventContent.setOnlyPrescriptionFlag(isCompensation);
        resultMap.put("newIncomePrescriptionEventContent", JSON.toJSONString(prescriptionEventContent));

    }

    private List<PrescriptionInfo> getPrescriptionInfos(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, Boolean refundFlag, Date eventTime, boolean isCompensation, Map<String, CommonPolicyInfoResponse> skuPolicyMap) {
        List<PrescriptionInfo> prescriptionInfos = new ArrayList<>();
        for (OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO : omsOrderSkuIncentivePolicyList) {
            SaleFeeInfo saleFeeInfo =  JSON.parseObject(omsOrderSkuIncentivePolicyDO.getSaleFeeInfo(), SaleFeeInfo.class);
            if (CollectionUtil.isEmpty(saleFeeInfo.getPolicyInfoOwnerIds())) {
                log.error("未检索到新收入模式政策信息，不进行结算，return ID:{}", omsOrderSkuIncentivePolicyDO.getId());
                return null;
            }

            for (String policyId : saleFeeInfo.getPolicyInfoOwnerIds()) {
                CommonPolicyInfoResponse commonPolicyInfoResponse = skuPolicyMap.get(policyId);
                if (commonPolicyInfoResponse != null) {
                    PrescriptionInfo prescriptionInfo = buildPrescriptionInfo(refundFlag, eventTime, isCompensation, omsOrderSkuIncentivePolicyDO, policyId, commonPolicyInfoResponse, saleFeeInfo);
                    prescriptionInfos.add(prescriptionInfo);
                }
            }
        }
        return prescriptionInfos;
    }

    private PrescriptionInfo buildPrescriptionInfo(Boolean refundFlag, Date eventTime, boolean isCompensation, OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO, String policyId, CommonPolicyInfoResponse commonPolicyInfoResponse,SaleFeeInfo saleFeeInfo) {
        log.info("开始构建 PrescriptionInfo  commonPolicyInfoResponse ：{}", commonPolicyInfoResponse);
        PrescriptionInfo prescriptionInfo = BeanUtil.toBean(omsOrderSkuIncentivePolicyDO, PrescriptionInfo.class);
        prescriptionInfo.setCorrelationId(omsOrderSkuIncentivePolicyDO.getOrderSn());
        prescriptionInfo.setPolicyId(Long.valueOf(policyId));
        prescriptionInfo.setPolicyType(commonPolicyInfoResponse.getPolicyMode().longValue());
        prescriptionInfo.setPolicyValue(new BigDecimal(commonPolicyInfoResponse.getSimplePolicyValue()));
        prescriptionInfo.setCalculateType((Objects.equals(PolicyTypeEnum.DOCTOR.getCode(), commonPolicyInfoResponse.getPolicyType()) && Objects.equals(PolicyCommissionTypeEnum.OWNER.getCode(), commonPolicyInfoResponse.getPolicyCommissionType())) ? CalculateTypeEnum.NEW_CQXDF_INCOME.getValue() : saleFeeInfo.getCalculationDimensions());
        prescriptionInfo.setAmountRelationKeys(commonPolicyInfoResponse.getAmountRelationKeys());
        prescriptionInfo.setAmount(new BigDecimal(refundFlag ? omsOrderSkuIncentivePolicyDO.getReturnPrice() : omsOrderSkuIncentivePolicyDO.getPayAmount()));
        prescriptionInfo.setQuantity(refundFlag ? new BigDecimal(omsOrderSkuIncentivePolicyDO.getReturnQuantity()) : omsOrderSkuIncentivePolicyDO.getQuantity());
        prescriptionInfo.setDoctorPolicyValue(commonPolicyInfoResponse.getDoctorPolicyValue());

        Pair<String, Integer> pair = getPolicyOwnerInfo(commonPolicyInfoResponse,saleFeeInfo);
        prescriptionInfo.setUserId(pair.getKey());
        prescriptionInfo.setUserRoleType(pair.getValue());

        prescriptionInfo.setEventTime(eventTime);
        prescriptionInfo.setOnlyPrescription(isCompensation ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());

        if (refundFlag && omsOrderSkuIncentivePolicyDO.getReturnPrice() > 0) {
            prescriptionInfo.setEventTime(Date.from(omsOrderSkuIncentivePolicyDO.getReturnCreateTime().atZone(ZoneId.systemDefault()).toInstant()));
        }
        return prescriptionInfo;
    }

    private Pair<String, Integer> getPolicyOwnerInfo(CommonPolicyInfoResponse commonPolicyInfoResponse, SaleFeeInfo saleFeeInfo) {
        if (Objects.equals(PolicyTypeEnum.DOCTOR.getCode(), commonPolicyInfoResponse.getPolicyType()) && Objects.equals(PolicyCommissionTypeEnum.SALE.getCode(), commonPolicyInfoResponse.getPolicyCommissionType())) {
            return Pair.of(saleFeeInfo.getUcDoctorId().toString(), CalculateOwnerTypeEnum.DOCTOR.getResultValue());
        } else if (Objects.equals(PolicyTypeEnum.DOCTOR.getCode(), commonPolicyInfoResponse.getPolicyType()) && Objects.equals(PolicyCommissionTypeEnum.OWNER.getCode(), commonPolicyInfoResponse.getPolicyCommissionType())) {
            return Pair.of(saleFeeInfo.getPropertyOwnerId().toString(), CalculateOwnerTypeEnum.DOCTOR.getResultValue());
        } else if (Objects.equals(PolicyTypeEnum.DEPT.getCode(), commonPolicyInfoResponse.getPolicyType())) {
            return Pair.of(saleFeeInfo.getDepartmentId().toString(), CalculateOwnerTypeEnum.DEPT.getResultValue());
        } else if (Objects.equals(PolicyTypeEnum.HOSPITAL.getCode(), commonPolicyInfoResponse.getPolicyType())) {
            return Pair.of(saleFeeInfo.getHospitalId().toString(), CalculateOwnerTypeEnum.HOSPITAL.getResultValue());
        } else if (Objects.equals(PolicyTypeEnum.DOCTOR_TEAM.getCode(), commonPolicyInfoResponse.getPolicyType())) {
            return Pair.of(saleFeeInfo.getDoctorTeamId().toString(), CalculateOwnerTypeEnum.DOCTOR_TEAM.getResultValue());
        }
        return Pair.of(StrUtil.EMPTY, -1);
    }

    private Map<String, CommonPolicyInfoResponse> getSkuPolicyMap(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, FinanceRemoteApiPlus financeRemoteApiPlus, DoctorVO doctorVO) {
        List<Long> uniquePolicyInfoOwnerIds = omsOrderSkuIncentivePolicyList.stream().map(OmsOrderSkuIncentivePolicyDO::getSaleFeeInfo).filter(Objects::nonNull).map(info -> JSON.parseObject(info, SaleFeeInfo.class))
                .filter(Objects::nonNull).flatMap(saleFeeInfo -> saleFeeInfo.getPolicyInfoOwnerIds().stream()).map(Long::valueOf).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(uniquePolicyInfoOwnerIds)) {
            log.error("未检索到新政策信息， return ID:{}", omsOrderSkuIncentivePolicyList.stream().map(OmsOrderSkuIncentivePolicyDO::getId).distinct().collect(Collectors.toList()));
            return new HashMap<>();
        }

        CommonPolicyInfoRequest commonPolicyInfoRequest = new CommonPolicyInfoRequest();
        commonPolicyInfoRequest.setUcDoctorId(doctorVO.getUcUserId());
        commonPolicyInfoRequest.setPolicyInfoOwnerIds(uniquePolicyInfoOwnerIds);
        List<CommonPolicyInfoResponse> skuPolicyList = financeRemoteApiPlus.simpleQueryRecommendPolicy(commonPolicyInfoRequest);


        return skuPolicyList.stream().collect(Collectors.toMap(CommonPolicyInfoResponse::getPolicyInfoOwnerId, o -> o, (v1, v2) -> v1));
    }



    private void buildOldResultMap(ICalculateService calculateService, IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus, EventUserProperties eventUserProperties, UserRemotePlusService userRemotePlusService, OrderDO orderDO, List<OrderItemDO> orderItemList, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, Boolean refundFlag, Map<String, String> resultMap, DoctorVO doctorVO) {
        Map<String, String> calculationMap = calculateService.matchCalculationDimensions(omsOrderSkuIncentivePolicyList, orderItemList, Collections.singletonList(orderDO));

        List<QueryRecommendPolicyResponse> queryRecommendPolicyResponses = queryRecommendPolicy(omsOrderSkuIncentivePolicyList, incentiveBusinessRemoteApiPlus);

        buildIncentivePolicyMap(resultMap, calculationMap, queryRecommendPolicyResponses, omsOrderSkuIncentivePolicyList, eventUserProperties, userRemotePlusService, refundFlag, Date.from(Optional.ofNullable(orderDO.getPaymentTime()).orElse(orderDO.getCreatedAt()).atZone(ZoneId.systemDefault()).toInstant()), doctorVO);
    }

    public void handle(List<BusinessEventRecordAddRequest> businessEventRecordAddRequests, OrderDO orderDO, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, List<OrderItemDO> orderItemList, String eventType, EventUserProperties eventUserProperties,
                       IAdAssistantFeignClient adAssistantFeignClient, UserRemotePlusService userRemotePlusService, IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus, ICalculateService calculateService, boolean isCompensation, FinanceRemoteApiPlus financeRemoteApiPlus) {
        Map<String, String> resultMap = buildOrderContentResultMap(adAssistantFeignClient, calculateService, incentiveBusinessRemoteApiPlus, eventUserProperties, userRemotePlusService, orderDO, orderItemList, omsOrderSkuIncentivePolicyList, false, isCompensation, financeRemoteApiPlus);

        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setBusinessId(CollectionUtil.isNotEmpty(omsOrderSkuIncentivePolicyList) ? omsOrderSkuIncentivePolicyList.get(0).getBusinessId().toString() : orderItemList.get(0).getBusinessId().toString())
                .setCorrelationId(CollectionUtil.isNotEmpty(orderItemList) ? orderDO.getOrderSn() : omsOrderSkuIncentivePolicyList.get(0).getSerialNumber())
                .setEventUser(orderDO.getUserId())
                .setEventReason(OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) ? EventTraceConstant.RECOMMEND_TRACE_REASON_PURCHASE_HEALTH : EventTraceConstant.RECOMMEND_TRACE_REASON_PURCHASE_RECOMMEND)
                .setBusinessType(OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) ? EventTraceConstant.BUSINESS_TYPE_HEALTH_PRESCRIPTION : EventTraceConstant.BUSINESS_TYPE_RECOMMEND)
                .setEventContent(JSON.toJSONString(resultMap))
                .setEventCategory(EventCategoryEnum.PRESCRIPTION.getCategory())
                .setEventType(eventType)
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventTime(isCompensation ? orderDO.getPaymentTime() : LocalDateTimeUtil.now())
                .setRemarks(StrUtil.EMPTY);
        if (EventTraceConstant.RECOMMEND_TRACE_TYPE_ORDER_CREAT.equals(eventType)) {
            request.setEventReason(OrderTypeEnum.HEALTH_MEDICINE_TYPE.getCode().equals(orderDO.getOrderType()) ? EventTraceConstant.RECOMMEND_TRACE_REASON_CREAT_ORDER_HEALTH : EventTraceConstant.RECOMMEND_TRACE_REASON_CREAT_ORDER_RECOMMEND);
        }
        businessEventRecordAddRequests.add(request);
    }

    public List<QueryRecommendPolicyResponse> queryRecommendPolicy(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, IncentiveBusinessRemoteApiPlus incentiveBusinessRemoteApiPlus) {
        List<QueryRecommendPolicyResponse> queryRecommendPolicyResult = new ArrayList<>();
        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyFilterList = omsOrderSkuIncentivePolicyList.stream().filter(o -> o.getIncentivePolicyId() != 0).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(omsOrderSkuIncentivePolicyFilterList)) {
            Set<Long> policyIds = omsOrderSkuIncentivePolicyFilterList.stream().map(OmsOrderSkuIncentivePolicyDO::getIncentivePolicyId).collect(Collectors.toSet());
            List<QueryRecommendPolicyResponse> queryRecommendPolicyResponses = incentiveBusinessRemoteApiPlus.queryRecommendPolicy(policyIds);
            if (CollectionUtil.isNotEmpty(queryRecommendPolicyResponses)) {
                Map<Long, QueryRecommendPolicyResponse> skuPolicyMap = queryRecommendPolicyResponses.stream().collect(Collectors.toMap(QueryRecommendPolicyResponse::getPolicyId, i -> i, (k1, k2) -> k2));
                for (OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO : omsOrderSkuIncentivePolicyFilterList) {
                    QueryRecommendPolicyResponse queryRecommendPolicyResponse = BeanUtil.toBean(skuPolicyMap.get(omsOrderSkuIncentivePolicyDO.getIncentivePolicyId()), QueryRecommendPolicyResponse.class);
                    queryRecommendPolicyResponse.setSkuCode(omsOrderSkuIncentivePolicyDO.getSkuCode());
                    queryRecommendPolicyResult.add(queryRecommendPolicyResponse);
                }
            }
        }
        return queryRecommendPolicyResult;
    }

    private void buildResultMap(Map<String, String> resultMap, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, Boolean refundFlag, Date eventTime, FinanceRemoteApiPlus financeRemoteApiPlus, DoctorVO doctorVO, boolean isCompensation) {
        List<Long> allPolicyIdList = omsOrderSkuIncentivePolicyList.stream().map(OmsOrderSkuIncentivePolicyDO::getPolicyValueInfo).filter(Objects::nonNull).map(this::extractValues).flatMap(List::stream).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(allPolicyIdList)) {
            log.error("新计算规则方法 失败， 未检索到新政策信息， return ID:{}", omsOrderSkuIncentivePolicyList.stream().map(OmsOrderSkuIncentivePolicyDO::getId).distinct().collect(Collectors.toList()));
            return;
        }
        CommonPolicyInfoRequest commonPolicyInfoRequest = new CommonPolicyInfoRequest();
        commonPolicyInfoRequest.setUcDoctorId(doctorVO.getUcUserId());
        commonPolicyInfoRequest.setPolicyInfoOwnerIds(allPolicyIdList);
        Map<String, SkuPolicyDTO> skuPolicyMap = financeRemoteApiPlus.queryRecommendPolicy(commonPolicyInfoRequest);

        List<PrescriptionInfo> prescriptionInfos = new ArrayList<>();
        for (OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO : omsOrderSkuIncentivePolicyList) {
            List<Long> policyIdList = extractValues(omsOrderSkuIncentivePolicyDO.getPolicyValueInfo());
            if (CollectionUtil.isEmpty(policyIdList)) {
                log.error("新计算规则方法 失败， 未检索到新政策信息，return ID:{}", omsOrderSkuIncentivePolicyDO.getId());
                return;
            }
            for (Long policyId : policyIdList) {
                SkuPolicyDTO skuPolicyDTO = skuPolicyMap.get(policyId.toString());
                if (skuPolicyDTO != null) {
                    log.info("开始构建 PrescriptionInfo  skuPolicyList ：{}", skuPolicyDTO);
                    PrescriptionInfo prescriptionInfo = BeanUtil.toBean(skuPolicyDTO, PrescriptionInfo.class);
                    if (CalculateTypeEnum.REAL_WORLD_COLLECT_INCOME.getValue().equals(skuPolicyDTO.getCalculationDimensions())) {
                        prescriptionInfo.setCorrelationId(omsOrderSkuIncentivePolicyDO.getOrderSn());
                        prescriptionInfo.setSkuCode(omsOrderSkuIncentivePolicyDO.getSerialNumber() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getSourceCode());
                    } else if (CalculateTypeEnum.EVENT_PACKAGE_INCOME.getValue().equals(skuPolicyDTO.getCalculationDimensions())) {
                        prescriptionInfo.setCorrelationId(omsOrderSkuIncentivePolicyDO.getOrderSn());
                        prescriptionInfo.setSkuCode(omsOrderSkuIncentivePolicyDO.getSourceCode() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getSkuCode());
                    } else if (CalculateTypeEnum.CN_INCOME.getValue().equals(skuPolicyDTO.getCalculationDimensions())) {
                        prescriptionInfo.setCorrelationId(omsOrderSkuIncentivePolicyDO.getOrderSn());
                        prescriptionInfo.setSkuCode(omsOrderSkuIncentivePolicyDO.getSerialNumber());
                    } else {
                        prescriptionInfo.setCorrelationId(omsOrderSkuIncentivePolicyDO.getOrderSn());
                        prescriptionInfo.setSkuCode(omsOrderSkuIncentivePolicyDO.getSkuCode());
                    }
                    prescriptionInfo.setPolicyId(policyId);
                    prescriptionInfo.setCalculateType(skuPolicyDTO.getCalculationDimensions());
                    prescriptionInfo.setAmount(new BigDecimal(omsOrderSkuIncentivePolicyDO.getPayAmount()));
                    prescriptionInfo.setQuantity(omsOrderSkuIncentivePolicyDO.getQuantity());
                    prescriptionInfo.setEventTime(eventTime);
                    prescriptionInfo.setUserId(skuPolicyDTO.getSkuPolicyOwnerId());
                    prescriptionInfo.setUserRoleType(CalculateOwnerTypeEnum.getResultValueByValue(skuPolicyDTO.getSkuPolicyOwnerType()));
                    prescriptionInfo.setPolicyType(skuPolicyDTO.getSkuPolicyType().longValue());
                    prescriptionInfo.setPolicyValue(skuPolicyDTO.getSkuPolicyValue());
                    prescriptionInfo.setCalculateType(skuPolicyDTO.getCalculationDimensions());
                    prescriptionInfo.setOnlyPrescription(isCompensation ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());

                    if (EarningPolicyTypeEnum.SCALE.getCode().equals(skuPolicyDTO.getSkuPolicyType())) {
                        prescriptionInfo.setPolicyValue(skuPolicyDTO.getSkuPolicyValue().divide(new BigDecimal(100)));
                    }
                    if (EarningPolicyTypeEnum.FIXEDNESS.getCode().equals(skuPolicyDTO.getSkuPolicyType())) {
                        prescriptionInfo.setPolicyValue(skuPolicyDTO.getSkuPolicyValue().multiply(new BigDecimal(100)));
                    }
                    if (refundFlag && omsOrderSkuIncentivePolicyDO.getReturnPrice() > 0) {
                        prescriptionInfo.setEventTime(Date.from(omsOrderSkuIncentivePolicyDO.getReturnCreateTime().atZone(ZoneId.systemDefault()).toInstant()));
                        prescriptionInfo.setAmount(new BigDecimal(omsOrderSkuIncentivePolicyDO.getReturnPrice()));
                        // 数量 = 退款金额(returnPrice)*原数量(quantity) / 购买金额(payAmount)
                        prescriptionInfo.setQuantity(new BigDecimal(omsOrderSkuIncentivePolicyDO.getReturnPrice()).multiply(omsOrderSkuIncentivePolicyDO.getQuantity())
                                .divide(new BigDecimal(omsOrderSkuIncentivePolicyDO.getPayAmount()), 4, BigDecimal.ROUND_HALF_UP));
                        log.info("当为退款时, 金额设置为退款金额，数量设置为退款数量(按金额比例折算 退款金额/购买金额*原数量 )， omsOrderSkuIncentivePolicyDO={}, prescriptionInfo={}", omsOrderSkuIncentivePolicyDO, prescriptionInfo);
                    }
                    prescriptionInfos.add(prescriptionInfo);
                }
            }
        }
        PrescriptionEventContent prescriptionEventContent = new PrescriptionEventContent();
        prescriptionEventContent.setPrescriptionInfo(mergePrescriptions(prescriptionInfos));
        prescriptionEventContent.setRefundFlag(refundFlag);
        prescriptionEventContent.setOnlyPrescriptionFlag(isCompensation);
        resultMap.put("newPrescriptionEventContent", JSON.toJSONString(prescriptionEventContent));
    }

    private List<PrescriptionInfo> mergePrescriptions(List<PrescriptionInfo> infos) {
        Map<String, PrescriptionInfo> mergedMap = infos.stream()
                .collect(Collectors.toMap(
                        info -> info.getSkuCode() + StrUtil.UNDERLINE + info.getCorrelationId() + StrUtil.UNDERLINE + info.getPolicyId(),
                        info -> info,
                        (info1, info2) -> {
                            info1.setAmount(info1.getAmount().add(info2.getAmount()));
                            info1.setQuantity(info1.getQuantity().add(info2.getQuantity()));
                            return info1;
                        }
                ));

        return new ArrayList<>(mergedMap.values());
    }

    public List<Long> extractValues(String policyValueInfoJson) {
        List<Long> values = new ArrayList<>();
        if (StrUtil.isEmpty(policyValueInfoJson)) {
            return values;
        }
        JSONObject jsonObject = JSON.parseObject(policyValueInfoJson);

        for (String key : jsonObject.keySet()) {
            JSONArray jsonArray = jsonObject.getJSONArray(key);
            for (int i = 0; i < jsonArray.size(); i++) {
                values.add(jsonArray.getLong(i));
            }
        }
        return values;
    }

    public void buildIncentivePolicyMap(Map<String, String> resultMap, Map<String, String> calculationMap, List<QueryRecommendPolicyResponse> queryRecommendPolicyResponses,
                                        List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, EventUserProperties eventUserProperties,
                                        UserRemotePlusService userRemotePlusService, Boolean refundFlag, Date eventTime, DoctorVO doctorVO) {
        Map<String, QueryRecommendPolicyResponse> skuPolicyMap = queryRecommendPolicyResponses.stream().collect(Collectors.toMap(o -> o.getSkuCode() + o.getPolicyId(), i -> i, (k1, k2) -> k2));
        List<PrescriptionInfo> prescriptionInfos = new ArrayList<>();
        for (OmsOrderSkuIncentivePolicyDO omsOrderSkuIncentivePolicyDO : omsOrderSkuIncentivePolicyList) {
            QueryRecommendPolicyResponse queryRecommendPolicyResponse = skuPolicyMap.get(omsOrderSkuIncentivePolicyDO.getSkuCode() + omsOrderSkuIncentivePolicyDO.getIncentivePolicyId());
            String calculateType = calculationMap.get(omsOrderSkuIncentivePolicyDO.getOrderSn() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getSkuCode() + StrUtil.UNDERLINE + omsOrderSkuIncentivePolicyDO.getIncentivePolicyId());
            if (queryRecommendPolicyResponse != null) {
                List<QuerySkuIncentivePolicyResponse> querySkuIncentivePolicyResponses = queryRecommendPolicyResponse.getQuerySkuIncentivePolicyResponseList();
                boolean allNonPropertyEarnings = queryRecommendPolicyResponse.getQuerySkuIncentivePolicyResponseList().stream().allMatch(response -> eventUserProperties.getNonProperty().equals(response.getEarningName()));
                if (allNonPropertyEarnings) {
                    querySkuIncentivePolicyResponses = queryRecommendPolicyResponse.getQuerySkuIncentivePolicyResponseList().stream()
                            // 先过滤出 relationId 与 userId 相同的条目
                            .filter(response -> Objects.equals(response.getRelationId(), doctorVO.getUcUserId()))
                            // 如果没有找到相同 relationId 的条目，则查找 relationId 为 2 的条目
                            .findFirst()
                            .map(Collections::singletonList)
                            .orElseGet(() -> queryRecommendPolicyResponse.getQuerySkuIncentivePolicyResponseList().stream()
                                    .filter(response -> response.getRelationId() == 2)
                                    .collect(Collectors.toList()));
                }
                log.info("开始构建 PrescriptionInfo  querySkuIncentivePolicyResponses ：{}", querySkuIncentivePolicyResponses);
                for (QuerySkuIncentivePolicyResponse querySkuIncentivePolicyResponse : querySkuIncentivePolicyResponses) {
                    if (eventUserProperties.basicPolicyConfiguration().contains(querySkuIncentivePolicyResponse.getEarningName())
                            || eventUserProperties.getProperty().equals(querySkuIncentivePolicyResponse.getEarningName())
                            || (!allNonPropertyEarnings && doctorVO.getUcUserId().equals(querySkuIncentivePolicyResponse.getRelationId()) && eventUserProperties.getPropertySale().equals(querySkuIncentivePolicyResponse.getEarningName()))
                            || (!allNonPropertyEarnings && !doctorVO.getUcUserId().equals(querySkuIncentivePolicyResponse.getRelationId()) && eventUserProperties.getNonProperty().equals(querySkuIncentivePolicyResponse.getEarningName()))
                            || allNonPropertyEarnings) {
                        PrescriptionInfo prescriptionInfo = BeanUtil.toBean(querySkuIncentivePolicyResponse, PrescriptionInfo.class);
                        prescriptionInfo.setSkuCode(omsOrderSkuIncentivePolicyDO.getSkuCode());
                        prescriptionInfo.setBusinessId(omsOrderSkuIncentivePolicyDO.getBusinessId().toString());
                        prescriptionInfo.setCorrelationId(omsOrderSkuIncentivePolicyDO.getOrderSn());
                        prescriptionInfo.setPolicyId(queryRecommendPolicyResponse.getPolicyId());
                        prescriptionInfo.setCalculateType(calculateType);
                        prescriptionInfo.setAmount(new BigDecimal(omsOrderSkuIncentivePolicyDO.getPayAmount()));
                        prescriptionInfo.setQuantity(omsOrderSkuIncentivePolicyDO.getQuantity());
                        prescriptionInfo.setEventTime(eventTime);
                        buildCommonEventUser(prescriptionInfo, querySkuIncentivePolicyResponse, doctorVO.getUcUserId(), doctorVO.getUcUserId(), eventUserProperties, userRemotePlusService);
                        if (StrUtil.isEmpty(prescriptionInfo.getUserId())) {
                            continue;
                        }
                        if (EarningPolicyTypeEnum.SCALE.getCode().equals(querySkuIncentivePolicyResponse.getPolicyType())) {
                            prescriptionInfo.setPolicyValue(querySkuIncentivePolicyResponse.getPolicyValue().divide(new BigDecimal(100)));
                        }
                        if (refundFlag && omsOrderSkuIncentivePolicyDO.getReturnPrice() > 0) {
                            prescriptionInfo.setEventTime(Date.from(omsOrderSkuIncentivePolicyDO.getReturnCreateTime().atZone(ZoneId.systemDefault()).toInstant()));
                            prescriptionInfo.setAmount(new BigDecimal(omsOrderSkuIncentivePolicyDO.getReturnPrice()));
                            // 数量 = 退款金额(returnPrice)*原数量(quantity) / 购买金额(payAmount)
                            prescriptionInfo.setQuantity(new BigDecimal(omsOrderSkuIncentivePolicyDO.getReturnPrice()).multiply(omsOrderSkuIncentivePolicyDO.getQuantity())
                                    .divide(new BigDecimal(omsOrderSkuIncentivePolicyDO.getPayAmount()), 4, BigDecimal.ROUND_HALF_UP));
                            log.info("当为退款时, 金额设置为退款金额，数量设置为退款数量(按金额比例折算 退款金额/购买金额*原数量 )， omsOrderSkuIncentivePolicyDO={}, prescriptionInfo={}", omsOrderSkuIncentivePolicyDO, prescriptionInfo);
                        }
                        prescriptionInfos.add(prescriptionInfo);
                    }
                }
            }
        }
        PrescriptionEventContent prescriptionEventContent = new PrescriptionEventContent();
        prescriptionEventContent.setPrescriptionInfo(prescriptionInfos);
        prescriptionEventContent.setRefundFlag(refundFlag);
        resultMap.put("prescriptionEventContent", JSON.toJSONString(prescriptionEventContent));
    }

    public Map<String, String> buildBaseMap(List<OrderItemDO> orderItemList, List<OrderDO> subOrderDOList, List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyDOList, IAdAssistantFeignClient adAssistantFeignClient, DoctorVO doctorVO) {
        Map<String, String> purchaseInfoMap = new HashMap<>();
        purchaseInfoMap.put("childOrderItemList", JSONArray.toJSONString(orderItemList));
        purchaseInfoMap.put("childOrderList", JSONArray.toJSONString(subOrderDOList));
        purchaseInfoMap.put("childOrderItemPrescriptionList", JSONArray.toJSONString(omsOrderSkuIncentivePolicyDOList));
        purchaseInfoMap.put("eventUser", JSONArray.toJSONString(buildCommonEventUser(doctorVO.getId(), doctorVO.getUcUserId(), subOrderDOList.get(0).getUserId(), adAssistantFeignClient)));
        return purchaseInfoMap;
    }

    public List<EventUser> buildCommonEventUser(Long doctorId, Long ucDoctorId, Long ucPatientId, IAdAssistantFeignClient adAssistantFeignClient) {
        // 添加医生, 患者, 和BD以及其领导信息
        List<EventUser> eventUsers = new ArrayList<>();
        EventUser doctorEventUser = new EventUser().setUserId(ucDoctorId).setUserType(AccountTypeEnum.DOCTOR.getValue());
        EventUser patientEventUser = new EventUser().setUserId(ucPatientId).setUserType(AccountTypeEnum.PATIENT.getValue());
        eventUsers.add(doctorEventUser);
        eventUsers.add(patientEventUser);

        Result<List<EventUser>> result = adAssistantFeignClient.getAllBdAndLeaderInfoByDoctorInfo(doctorId);
        if (result == null || CollectionUtil.isEmpty(result.getData())) {
            log.error("获取BD及其组织架构失败,doctorId={}, result:{}", doctorId, JSONObject.toJSONString(result));
            return eventUsers;
        }
        eventUsers.addAll(result.getData());
        return eventUsers;
    }

    public void buildCommonEventUser(PrescriptionInfo prescriptionInfo, QuerySkuIncentivePolicyResponse querySkuIncentivePolicyResponse, Long doctorId, Long ucDoctorId, EventUserProperties eventUserProperties, UserRemotePlusService userRemotePlusService) {
        if (eventUserProperties.getDoctor().equals(querySkuIncentivePolicyResponse.getEarningName())) {
            prescriptionInfo.setUserId(ucDoctorId.toString());
            prescriptionInfo.setUserRoleType(AccountTypeEnum.DOCTOR.getValue());
        } else if (eventUserProperties.getAssistant().equals(querySkuIncentivePolicyResponse.getEarningName())) {
            BsUserInfoVO bsUserInfoVO = userRemotePlusService.selectBDByOldDoctorId(doctorId);
            if (bsUserInfoVO != null) {
                prescriptionInfo.setUserId(bsUserInfoVO.getErpId());
                prescriptionInfo.setUserRoleType(AccountTypeEnum.ASSISTANT.getValue());
            }
        } else if (eventUserProperties.getPropertySale().equals(querySkuIncentivePolicyResponse.getEarningName())) {
            prescriptionInfo.setUserId(querySkuIncentivePolicyResponse.getRelationId().toString());
            prescriptionInfo.setUserRoleType(AccountTypeEnum.DOCTOR.getValue());
        } else if (eventUserProperties.getNonProperty().equals(querySkuIncentivePolicyResponse.getEarningName())) {
            prescriptionInfo.setUserId(ucDoctorId.toString());
            prescriptionInfo.setUserRoleType(AccountTypeEnum.DOCTOR.getValue());
        } else if (eventUserProperties.getProperty().equals(querySkuIncentivePolicyResponse.getEarningName())) {
            prescriptionInfo.setUserId(querySkuIncentivePolicyResponse.getRelationId().toString());
            prescriptionInfo.setUserRoleType(AccountTypeEnum.DOCTOR.getValue());
            prescriptionInfo.setCalculateType(CalculateTypeEnum.CQXDF_INCOME.getValue());
        }
    }

    public List<OmsOrderSkuIncentivePolicyDO> filterPolicies(List<OmsOrderSkuIncentivePolicyDO> policies, java.util.function.Predicate<OmsOrderSkuIncentivePolicyDO> condition) {
        return policies.stream().filter(condition).collect(Collectors.toList());
    }

    public List<OmsOrderSkuIncentivePolicyDO> distinctPolicies(List<OmsOrderSkuIncentivePolicyDO> policies) {
        if (CollectionUtil.isEmpty(policies)) {
            return new ArrayList<>();
        }
        return policies.stream().collect(Collectors.collectingAndThen(Collectors.toMap(o -> o.getOrderSn() + StrUtil.UNDERLINE + o.getSerialNumber() + StrUtil.UNDERLINE + o.getBusinessId() + StrUtil.UNDERLINE + o.getSourceCode() + StrUtil.UNDERLINE + o.getSkuCode(), policy -> policy, (o1, o2) -> {
            o1.setPayAmount(o1.getPayAmount() + o2.getPayAmount());
            o1.setQuantity(o1.getQuantity().add(o2.getQuantity()));
            return o1;
        }), map -> new ArrayList<>(map.values())));
    }

    public List<OmsOrderSkuIncentivePolicyDO> distinctRecommendPolicies(List<OmsOrderSkuIncentivePolicyDO> policies, Map<String, Long> policySerialNumberMap) {
        if (true) {
            // 结算中心 2.0版本 去除真实世界研究数，1.5版本才有处理，1.0版本大数据处理
            return policies;
        }
        if (CollectionUtil.isEmpty(policies)) {
            return new ArrayList<>();
        }
        // 累计分配的总数量
        BigDecimal[] totalExpectedQuantity = {BigDecimal.ZERO};
        BigDecimal[] totalDistributedQuantity = {BigDecimal.ZERO};

        List<OmsOrderSkuIncentivePolicyDO> result = policies.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(o -> o.getSerialNumber() + StrUtil.UNDERLINE + o.getSourceCode(),
                                policy -> {
                                    return BeanUtil.toBean(policy, OmsOrderSkuIncentivePolicyDO.class);
                                },
                                (o1, o2) -> {
                                    o1.setPayAmount(o1.getPayAmount() + o2.getPayAmount());
                                    return o1;
                                }
                        ),
                        map -> {
                            // 分配逻辑
                            List<OmsOrderSkuIncentivePolicyDO> policyList = new ArrayList<>(map.values());
                            for (OmsOrderSkuIncentivePolicyDO policy : policyList) {
                                BigDecimal quantity = policy.getQuantity();
                                BigDecimal divisor = new BigDecimal(policySerialNumberMap.get(policy.getSerialNumber() + StrUtil.UNDERLINE + policy.getSourceCode()));
                                BigDecimal distributedQuantity = quantity.divide(divisor, 10, RoundingMode.DOWN);
                                policy.setQuantity(distributedQuantity);
                                totalExpectedQuantity[0] = totalExpectedQuantity[0].add(quantity);
                                totalDistributedQuantity[0] = totalDistributedQuantity[0].add(distributedQuantity);
                            }
                            return policyList;
                        }
                ));

        // 计算误差（总目标 - 累计分配数量）
        BigDecimal difference = totalExpectedQuantity[0].subtract(totalDistributedQuantity[0]);

        // 将误差分配到第一条记录
        if (difference.compareTo(BigDecimal.ZERO) != 0 && !result.isEmpty()) {
            OmsOrderSkuIncentivePolicyDO firstPolicy = result.get(0);
            firstPolicy.setQuantity(firstPolicy.getQuantity().add(difference));
        }

        return result;
    }

    public Map<String, Long> getPolicySerialNumberMap(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList) {
        return omsOrderSkuIncentivePolicyList.stream()
                .collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getOrderSn))
                .values().stream()
                .flatMap(group -> group.stream()
                        .collect(Collectors.toMap(
                                o -> o.getSerialNumber() + StrUtil.UNDERLINE + o.getSourceCode(), // 去重条件
                                o -> o,
                                (o1, o2) -> o1
                        )).keySet().stream()).collect(Collectors.groupingBy(key -> key, Collectors.counting()));
    }

}
