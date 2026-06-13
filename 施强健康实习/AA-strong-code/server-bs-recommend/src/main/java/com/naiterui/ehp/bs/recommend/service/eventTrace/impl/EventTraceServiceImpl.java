package com.naiterui.ehp.bs.recommend.service.eventTrace.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PrescriptionActionEventTraceMqMsg;
import com.drstrong.health.common.request.prescription.RecommendationModifiedReq;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.common.vo.prescription.CombinationPrescriptionDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.ProtocolPrescriptionVO;
import com.drstrong.health.common.vo.recom.ChineseUsageDosageVO;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordUpdateRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionVirtualEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionEventRecordConstant;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomAuditLogDao;
import com.naiterui.ehp.bs.recommend.dto.CombinationPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.CombinationPrescriptionItemDTO;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.BusinessEventRecordFacadePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionVirtualService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.EventTraceService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.prescriptionActionFactory.PrescriptionActionEvent;
import com.naiterui.ehp.bs.recommend.service.eventTrace.prescriptionActionFactory.PrescriptionActionEventRecordFactory;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class EventTraceServiceImpl implements EventTraceService {

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private IDrMedicationRecomDetailService medicationRecomDetailService;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private IDrHealthPrescriptionDetailDao healthPrescriptionDetailDao;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private RecommendedPrescriptionService recommendedPrescriptionService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private BusinessEventRecordFacadePlus businessEventRecordFacadePlus;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private IRecomAuditLogDao recomAuditLogDao;

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private IPrescriptionRecommendationRelationService prescriptionRecommendationRelationService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ICombinationPrescriptionVirtualService combinationPrescriptionVirtualService;

    @Value("${prescription.action.delay.seconds:50}")
    private Long prescriptionActionDelaySeconds;


    @Override
    public void prescriptionActionRecord(PrescriptionActionEventContent actionEventContent) {
        log.info("医生开方行为埋点参数:{}", JSONUtil.toJsonStr(actionEventContent));
        Long ucDoctorId = actionEventContent.getUcDoctorId();
        String preParentInstanceSn = actionEventContent.getUserActionBusinessCode();

        // redis锁 幂等性校验  使用 MD5 加密 actionEventContent 作为key  redis版本较低，无法一次性设置过期时间 暂时问题不大
        String lockKey = RedisKeyGenerator.genTraceRepeat(DigestUtil.md5Hex(preParentInstanceSn));
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, "DEALING");
        try {
            if (absent == null || !absent) {
                log.error("已处理该请求 不需要重复处理 preParentInstanceSn={}", preParentInstanceSn);
                return;
            }
            BusinessEventRecordResponse eventRecordResponse = queryLastPrescriptionAction(preParentInstanceSn);
            if (ObjectUtil.isNotNull(eventRecordResponse)) {
                log.warn("处方埋点数据已存在,preParentInstanceSn:{}", preParentInstanceSn);
                return;
            }
            PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(preParentInstanceSn);
            if (ObjectUtil.isNull(prescriptionInstanceRelation)) {
                log.error("联合父处方不存在,preParentInstanceSn:{}", preParentInstanceSn);
                return;
            }
            actionEventContent.setUcDoctorId(ucDoctorId);
            actionEventContent.setDoctorId(prescriptionInstanceRelation.getDoctorId());
            actionEventContent.setUcPatientId(prescriptionInstanceRelation.getUcPatientId());
            actionEventContent.setPatientId(prescriptionInstanceRelation.getPatientId());
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.queryByParentInstanceSn(preParentInstanceSn);
            if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
                log.error("处方实例关联关系不存在,preParentInstanceSn:{}", preParentInstanceSn);
                return;
            }

            Set<Long> instanceIds = prescriptionInstanceRelations.stream().filter(p -> p.getInstanceSn().startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE)).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
            if (CollUtil.isNotEmpty(instanceIds)) {
                //校验是否全部审核通过
                List<RecomAuditLog> recomAuditLogs = recomAuditLogDao.findByRecomIds(instanceIds);
                // 检查是否存在任何 instanceId 不在 recomAuditLogs 中，或存在 status = 0 的记录，审核未通过
                boolean result = instanceIds.stream().allMatch(recomId -> recomAuditLogs.stream()
                        .anyMatch(log -> log.getRecomId().equals(recomId) && log.getStatus() != 0));
                if (BooleanUtil.isFalse(result)) {
                    log.error("存在审核未通过的处方实例,instanceIds:{}", instanceIds);
                    return;
                }
            }

            List<PrescriptionActionEventContent.SkuInfo> skuSourceList = Optional.of(actionEventContent).map(PrescriptionActionEventContent::getExtraInfo)
                    .map(PrescriptionActionEventContent.ExtraInfo::getSkuSourceList).orElse(Lists.newArrayList());

            PrescriptionActionEventContent.ExtraInfo extraInfo = actionEventContent.getExtraInfo();
            if (ObjectUtil.isNull(extraInfo)) {
                extraInfo = new PrescriptionActionEventContent.ExtraInfo();
            }
            extraInfo.setRecommendSkuInfos(Lists.newArrayList());
            extraInfo.setCombinationPres(Lists.newArrayList());
            extraInfo.setVirtualCombinationPres(Lists.newArrayList());
            extraInfo.setRecommendModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
            extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
            extraInfo.setContainRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
            extraInfo.setContainVirtualRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
            extraInfo.setPreCreateAt(DateUtil.date(prescriptionInstanceRelation.getCreatedAt()));
            extraInfo.setChildPreInstanceSns(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList()));
            actionEventContent.setExtraInfo(extraInfo);
            if (CollUtil.isNotEmpty(skuSourceList)) {
                //组合方埋点
                handlePreEventRecord(actionEventContent);
                return;
            }
            List<PrescriptionActionEventContent.SkuInfo> skuInfos = new ArrayList<>();
            for (PrescriptionInstanceRelation instanceRelation : prescriptionInstanceRelations) {
                if (ObjectUtil.equal(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                    List<DrHealthPrescriptionDetail> prescriptionDetails = healthPrescriptionDetailDao.findByPrescriptionId(instanceRelation.getInstanceId());
                    Map<Long, SkuBaseDetailInfoResponse> skuBaseDetailInfoMap = getSkuBaseDetailInfoMapByPreDetails(prescriptionDetails, Long.valueOf(instanceRelation.getAgencyId()), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                    for (DrHealthPrescriptionDetail prescriptionDetail : prescriptionDetails) {
                        PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                        skuInfo.setSkuId(prescriptionDetail.getSkuId());
                        skuInfo.setSkuCode(skuBaseDetailInfoMap.getOrDefault(prescriptionDetail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode());
                        skuInfo.setSkuName(prescriptionDetail.getSkuName());
                        skuInfo.setSkuNum(BigDecimal.valueOf(prescriptionDetail.getQuantity()));
                        skuInfo.setProductType(ProductTypeEnum.HEALTH.getCode());
                        skuInfos.add(skuInfo);
                    }
                } else {
                    MedicationRecom medicationRecomInfo = medicationRecomService.getMedicationRecomInfo(instanceRelation.getInstanceId());
                    if (ObjectUtil.equal(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                        String prescriptionSn = instanceRelation.getPrescriptionSn();
                        PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionSn);
                        PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                        skuInfo.setSkuId(Optional.ofNullable(prescriptionEntity).map(PrescriptionEntity::getId).orElse(0L));
                        skuInfo.setSkuCode(prescriptionSn);
                        skuInfo.setSkuName(Optional.ofNullable(prescriptionEntity).map(PrescriptionEntity::getPrescriptionName).orElse(StrUtil.EMPTY));
                        skuInfo.setSkuNum(BigDecimal.valueOf(medicationRecomInfo.getPostsNum()));
                        skuInfo.setProductType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
                        skuInfos.add(skuInfo);
                        continue;
                    }
                    List<MedicationRecomDetail> recomDetails = medicationRecomDetailService.getSpuNamesByPresIdAndType(Collections.singletonList(instanceRelation.getInstanceId()), PrescriptionConstant.PRES_ONLINE);
                    if (CollUtil.isEmpty(recomDetails)) {
                        log.error("处方实例药品信息为空,instanceId:{}", instanceRelation.getInstanceId());
                        continue;
                    }
                    Map<Long, SkuBaseDetailInfoResponse> skuBaseDetailInfoMap = getSkuBaseDetailInfoMapByRecomDetails(recomDetails, Long.valueOf(medicationRecomInfo.getAgencyId()), medicationRecomInfo.getRecomType());
                    for (MedicationRecomDetail medicationRecomDetail : recomDetails) {
                        PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                        skuInfo.setSkuId(medicationRecomDetail.getSkuId());
                        skuInfo.setSkuCode(skuBaseDetailInfoMap.getOrDefault(medicationRecomDetail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode());
                        skuInfo.setSkuNum(BigDecimal.valueOf(medicationRecomDetail.getQuantity()));
                        skuInfo.setSkuName(medicationRecomDetail.getName());
                        skuInfo.setProductType(medicationRecomInfo.getRecomType());
                        skuInfos.add(skuInfo);
                    }
                }
            }
            extraInfo.setSkuInfos(skuInfos);
            handleRecommendPre(actionEventContent);
            eventTraceSDK.preSaveBusinessEventRecord(new PrescriptionActionEvent(), new PrescriptionActionEventRecordFactory(adAssistantFeignClient, instanceRelationService, actionEventContent));
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    @Override
    public void sendPrescriptionActionRecordMq(Long ucDoctorId, PrescriptionActionEventContent actionEventContent) {
        actionEventContent.setUcDoctorId(ucDoctorId);
        PrescriptionActionEventTraceMqMsg prescriptionActionEventTraceMqMsg = BeanUtil.copyProperties(actionEventContent, PrescriptionActionEventTraceMqMsg.class);
        log.info("医生开方行为埋点发送延时mq,param:{}", JSONUtil.toJsonStr(prescriptionActionEventTraceMqMsg));
        mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getPrescriptionActionTraceTopic(), null, prescriptionActionDelaySeconds, prescriptionActionEventTraceMqMsg);
    }

    private void handleRecommendPre(PrescriptionActionEventContent actionEventContent) {

        PrescriptionActionEventContent.ExtraInfo extraInfo = actionEventContent.getExtraInfo();

        //本次如果是续方，查询上次开方行为埋点
        BusinessEventRecordResponse lastEventRecordResponse = queryLastPrescriptionAction(extraInfo.getLastParentInstanceSn());
        List<PrescriptionActionEventContent.PreAction> userActionList = actionEventContent.getUserActionList();

        // 获取最后一次选推荐方的行为
        Optional<PrescriptionActionEventContent.PreAction> lastRecommendPreActionOpt = getLastRecommendPreAction(userActionList);

        //本次开方是否存在选用推荐方
        if (lastRecommendPreActionOpt.isPresent()) {
            // 最后一次选推荐方的行为
            PrescriptionActionEventContent.PreAction preAction = lastRecommendPreActionOpt.get();
            checkRecommendModify(preAction, actionEventContent.getPatientId(), extraInfo, actionEventContent.getUcDoctorId());
        } else {
            log.info("医生开方行为不包含选用推荐方, parentInstanceSn: {}", actionEventContent.getUserActionBusinessCode());
            if (ObjectUtil.isNull(lastEventRecordResponse)) {
                return;
            }
            String eventContent = lastEventRecordResponse.getEventContent();
            PrescriptionActionEventContent prescriptionActionEventContent = JSONUtil.toBean(eventContent, PrescriptionActionEventContent.class);
            PrescriptionActionEventContent.ExtraInfo lastExtraInfo = Optional.ofNullable(prescriptionActionEventContent).map(PrescriptionActionEventContent::getExtraInfo).orElse(null);
            if (ObjectUtil.isNull(lastExtraInfo)) {
                return;
            }
            List<PrescriptionActionEventContent.SkuInfo> lastRecommendSkuInfos = lastExtraInfo.getRecommendSkuInfos();
            if (CollUtil.isEmpty(lastRecommendSkuInfos)) {
                return;
            }
            extraInfo.setRecommendSkuInfos(lastRecommendSkuInfos);
            extraInfo.setSystemRecommend(lastExtraInfo.getSystemRecommend());
            compareRecommend(extraInfo);
        }
    }

    private void checkRecommendModify(PrescriptionActionEventContent.PreAction preAction, Long patientId, PrescriptionActionEventContent.ExtraInfo extraInfo, Long ucDoctorId) {
        List<PrescriptionActionEventContent.SkuInfo> recommendSkuInfos = new ArrayList<>();
        PrescriptionRecommendedDetailVO detail = recommendedPrescriptionService.recommendedPrescriptionDetail(preAction.getBusinessType(), preAction.getBusinessCode(), 1, patientId, Boolean.TRUE, ucDoctorId, preAction.getAssociatedId());
        if (ObjectUtil.isNull(detail)) {
            log.error("未查询到推荐方信息,preAction:{}", JSONUtil.toJsonStr(preAction));
            return;
        }
        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = detail.getRecommendedDetailVOList();
        List<PrescriptionRecommendedDetailVO> relationPrescriptionRecommendedVOList = detail.getRelationPrescriptionRecommendedVOList();
        // 推荐协定方处理
        if (ObjectUtil.equal(detail.getPrescriptionBusinessType(), RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION.getType())) {
            handleProtocolPrescription(recommendSkuInfos, relationPrescriptionRecommendedVOList, detail);
        } else {
            handleRecommendedDetails(recommendSkuInfos, recommendedDetailVOList);
        }
        extraInfo.setRecommendSkuInfos(recommendSkuInfos);
        //比较推荐方药品和结果，判断推荐方是否修改
        compareRecommend(extraInfo);
    }

    // 获取最后一次选推荐方的行为
    private Optional<PrescriptionActionEventContent.PreAction> getLastRecommendPreAction(List<PrescriptionActionEventContent.PreAction> userActionList) {
        return userActionList.stream()
                .filter(action -> action.getButtonName().contains("导入推荐方"))
                .reduce((first, second) -> second);
    }

    // 处理推荐协定方
    private void handleProtocolPrescription(List<PrescriptionActionEventContent.SkuInfo> recommendSkuInfos,
                                            List<PrescriptionRecommendedDetailVO> relationPrescriptionRecommendedVOList,
                                            PrescriptionRecommendedDetailVO detail) {
        String prescriptionSn = detail.getBusinessCode();
        PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionSn);
        PrescriptionActionEventContent.SkuInfo skuInfo = createSkuInfo(prescriptionEntity.getId(), prescriptionSn, detail.getRecommendedAmount(), ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
        recommendSkuInfos.add(skuInfo);

        if (CollUtil.isNotEmpty(relationPrescriptionRecommendedVOList)) {
            for (PrescriptionRecommendedDetailVO prescriptionRecommendedDetailVO : relationPrescriptionRecommendedVOList) {
                handleRecommendedDetails(recommendSkuInfos, prescriptionRecommendedDetailVO.getRecommendedDetailVOList());
            }
        }
    }

    // 处理推荐药品列表
    private void handleRecommendedDetails(List<PrescriptionActionEventContent.SkuInfo> recommendSkuInfos, List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList) {
        if (CollUtil.isEmpty(recommendedDetailVOList)) {
            return;
        }

        for (PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO : recommendedDetailVOList) {
            PrescriptionActionEventContent.SkuInfo skuInfo = createSkuInfo(recommendedDetailVO.getSkuId(), recommendedDetailVO.getSkuCode(), recommendedDetailVO.getQuantity(), recommendedDetailVO.getProductType());
            recommendSkuInfos.add(skuInfo);
        }
    }

    // 创建SkuInfo对象
    private PrescriptionActionEventContent.SkuInfo createSkuInfo(Long skuId, String skuCode, Number quantity, Integer productType) {
        PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
        skuInfo.setSkuId(skuId);
        skuInfo.setSkuCode(skuCode);
        skuInfo.setSkuNum(NumberUtil.toBigDecimal(quantity));
        skuInfo.setProductType(productType);
        return skuInfo;
    }

    private Map<Long, SkuBaseDetailInfoResponse> getSkuBaseDetailInfoMapByRecomDetails(List<MedicationRecomDetail> recomDetails, Long agencyId, Integer recomType) {
        if (CollUtil.isEmpty(recomDetails)) {
            return MapUtil.empty();
        }
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = Lists.newArrayListWithCapacity(recomDetails.size());
        for (MedicationRecomDetail recomDetail : recomDetails) {
            QueryAgencySkuRequest skuRequest = QueryAgencySkuRequest.builder()
                    .skuId(recomDetail.getSkuId()).agencyId(agencyId)
                    .quantity(1).recommendType(recomType).build();
            queryAgencySkuRequestList.add(skuRequest);
        }
        List<SkuBaseDetailInfoResponse> skuBaseDetailInfoResponses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
        return Stream.of(
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(SkuBaseDetailInfoResponse::getSkuId, detail -> detail, (v1, v2) -> v1)),
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(SkuBaseDetailInfoResponse::getOldSkuId, detail -> detail, (v1, v2) -> v1))
        ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
    }

    private Map<Long, SkuBaseDetailInfoResponse> getSkuBaseDetailInfoMapByPreDetails(List<DrHealthPrescriptionDetail> prescriptionDetails, Long agencyId, Integer recomType) {
        if (CollUtil.isEmpty(prescriptionDetails)) {
            return MapUtil.empty();
        }
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = Lists.newArrayListWithCapacity(prescriptionDetails.size());
        for (DrHealthPrescriptionDetail detail : prescriptionDetails) {
            QueryAgencySkuRequest skuRequest = QueryAgencySkuRequest.builder()
                    .skuId(detail.getSkuId()).agencyId(agencyId)
                    .quantity(1).recommendType(recomType).build();
            queryAgencySkuRequestList.add(skuRequest);
        }
        List<SkuBaseDetailInfoResponse> skuBaseDetailInfoResponses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
        return Stream.of(
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(SkuBaseDetailInfoResponse::getSkuId, detail -> detail, (v1, v2) -> v1)),
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(SkuBaseDetailInfoResponse::getOldSkuId, detail -> detail, (v1, v2) -> v1))
        ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
    }


    private void compareRecommend(PrescriptionActionEventContent.ExtraInfo extraInfo) {

        int containRecommend = 0;
        int recommendModify = 0;

        List<PrescriptionActionEventContent.SkuInfo> recommendSkuInfos = extraInfo.getRecommendSkuInfos();
        List<PrescriptionActionEventContent.SkuInfo> skuInfos = extraInfo.getSkuInfos();

        Set<String> skuCodes = skuInfos.stream()
                .map(PrescriptionActionEventContent.SkuInfo::getSkuCode).collect(Collectors.toSet());

        boolean anyFound = recommendSkuInfos.stream()
                .map(PrescriptionActionEventContent.SkuInfo::getSkuCode).anyMatch(skuCodes::contains);
        if (anyFound) {
            containRecommend = 1;
        }

        boolean allFound = recommendSkuInfos.stream()
                .map(PrescriptionActionEventContent.SkuInfo::getSkuCode)
                .allMatch(skuCodes::contains);

        if (allFound) {
            recommendModify = 1;
        } else if (anyFound) {
            recommendModify = 2;
        }
        extraInfo.setContainRecommend(containRecommend);
        extraInfo.setRecommendModify(recommendModify);
    }


    @Override
    public BusinessEventRecordResponse queryLastPrescriptionAction(String lastParentInstanceSn) {
        if (StrUtil.isNotEmpty(lastParentInstanceSn)) {
            BusinessEventRecordListRequest request = new BusinessEventRecordListRequest();
            request.setBusinessId(lastParentInstanceSn);
            request.setEventCategory(EventCategoryEnum.PRESCRIPTION_ACTION.getCategory());
            request.setEventType(EventCategoryEnum.PRESCRIPTION_ACTION.getCategory());
            List<BusinessEventRecordResponse> businessEventRecordList = businessEventRecordFacadePlus.getBusinessEventRecordList(request);
            if (CollUtil.isNotEmpty(businessEventRecordList)) {
                return businessEventRecordList.stream().findFirst().get();
            }
            //pg没有埋点数据去ck查
            List<BusinessEventRecordResponse> ckBusinessEventRecordList = businessEventRecordFacadePlus.getBusinessEventRecordListFromCk(request);
            if (CollUtil.isNotEmpty(ckBusinessEventRecordList)) {
                return ckBusinessEventRecordList.stream().findFirst().get();
            }
        }
        return null;
    }

    @Override
    public void prescriptionActionRecordRepairData(List<String> parentSns) {
        if (CollUtil.isEmpty(parentSns)) {
            return;
        }
        for (String parentSn : parentSns) {
            BusinessEventRecordResponse response = queryLastPrescriptionAction(parentSn);
            if (ObjectUtil.isNull(response)) {
                log.error("处方埋点信息,parentSn:{}", parentSn);
                continue;
            }
            String eventContent = response.getEventContent();
            if (StrUtil.isEmpty(eventContent)) {
                log.error("处方埋点json信息为空,parentSn:{}", parentSn);
                continue;
            }
            PrescriptionActionEventContent actionEventContent = JSONUtil.toBean(eventContent, PrescriptionActionEventContent.class);
            PrescriptionActionEventContent.ExtraInfo extraInfo = actionEventContent.getExtraInfo();
            if (ObjectUtil.isNull(extraInfo)) {
                log.error("处方埋点扩展信息为空,parentSn:{}", parentSn);
                continue;
            }
            if (ObjectUtil.isNull(extraInfo.getSystemRecommend())) {
                extraInfo.setSystemRecommend(PrescriptionEventRecordConstant.NO_SYSTEM_RECOMMEND);
            }
            if (ObjectUtil.isNull(extraInfo.getSelectRecommend())) {
                extraInfo.setSelectRecommend(PrescriptionEventRecordConstant.NO_SELECT_RECOMMEND);
            }
            if (ObjectUtil.isNull(extraInfo.getContainRecommend())) {
                extraInfo.setContainRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
            }
            if (ObjectUtil.isNull(extraInfo.getRecommendModify())) {
                extraInfo.setRecommendModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
            }
            if(CollUtil.isEmpty(extraInfo.getCombinationPres())){
                extraInfo.setCombinationPres(new ArrayList<>());
            }
            if (ObjectUtil.isNull(extraInfo.getPreCreateAt())) {
                List<PrescriptionInstanceRelation> prescriptionInstanceRelations = Optional.ofNullable(instanceRelationService.listByParentSn(parentSn)).orElse(Collections.emptyList());
                if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
                    log.error("父处方不存在,parentSn:{}", parentSn);
                }
                // 处理 prescriptionInstanceRelation，若为空则创建一个默认对象
                PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelations.stream().findFirst()
                        .orElseGet(() -> {
                            PrescriptionInstanceRelation emptyRelation = new PrescriptionInstanceRelation();
                            emptyRelation.setCreatedAt(LocalDateTime.now());
                            return emptyRelation;
                        });
                extraInfo.setPreCreateAt(DateUtil.date(prescriptionInstanceRelation.getCreatedAt()));
            }
            if (CollUtil.isEmpty(extraInfo.getChildPreInstanceSns())) {
                List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.queryByParentInstanceSn(parentSn);
                extraInfo.setChildPreInstanceSns(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList()));
            }
            JSONConfig jsonConfig = new JSONConfig();
            jsonConfig.setDateFormat("yyyy-MM-dd HH:mm:ss"); // 设置时间格式
            String jsonStr = JSONUtil.toJsonStr(actionEventContent, jsonConfig);
            response.setEventContent(jsonStr);
            BusinessEventRecordUpdateRequest eventRecordUpdateRequest = BeanUtil.copyProperties(response, BusinessEventRecordUpdateRequest.class);
            BusinessEventRecordResponse eventRecordResponse = businessEventRecordFacadePlus.updateBusinessEventRecord(eventRecordUpdateRequest);
            if (ObjectUtil.isNull(eventRecordResponse)) {
                log.error("处方埋点数据修改失败,parentSn:{}", parentSn);
            }
        }
    }

    private void handlePreEventRecord(PrescriptionActionEventContent actionEventContent) {
        log.info("处理推荐方埋点，actionEventContent:{}", JSONObject.toJSONString(actionEventContent));
        PrescriptionActionEventContent.ExtraInfo extraInfo = actionEventContent.getExtraInfo();
        List<PrescriptionActionEventContent.SkuInfo> skuSourceList = extraInfo.getSkuSourceList();
        if (CollUtil.isEmpty(skuSourceList)) {
            return;
        }

        // 是否包含虚拟推荐方（包含需要新增关联推荐方来源）
        setAssociationCombinationSkuInfos(skuSourceList);

        setExtraInfoSkuInfos(extraInfo, skuSourceList);
        //手动加入的sku
        List<PrescriptionActionEventContent.SkuInfo> manuallyAddSkuList = skuSourceList.stream().filter(s -> ObjectUtil.equals(s.getSourceType(), EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode())).collect(Collectors.toList());
        //组合方sku（可能包含推荐处方）
        List<PrescriptionActionEventContent.SkuInfo> allCombinationPreSkuList = skuSourceList.stream().filter(s -> ObjectUtil.equals(s.getSourceType(), EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode()) || ObjectUtil.equals(s.getSourceType(), EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode())).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(allCombinationPreSkuList)) {
            log.info("处理推荐方来源, allCombinationPreSkuList:{}", allCombinationPreSkuList);
            Map<String, List<PrescriptionActionEventContent.SkuInfo>> combinationPreSkuMap = allCombinationPreSkuList.stream().collect(Collectors.groupingBy(PrescriptionActionEventContent.SkuInfo::getSourceCode));
            if (MapUtil.isEmpty(combinationPreSkuMap)) {
                return;
            }
            extraInfo.setSelectRecommend(PrescriptionEventRecordConstant.YES_SELECT_RECOMMEND);
            for (Map.Entry<String, List<PrescriptionActionEventContent.SkuInfo>> entry : combinationPreSkuMap.entrySet()) {
                String combinationPreCode = entry.getKey();
                List<PrescriptionActionEventContent.SkuInfo> importCombinationPreSkus = entry.getValue();
                List<PrescriptionActionEventContent.SkuInfo> sourceCombinationPreSkus = new ArrayList<>();
                if (combinationPreCode.startsWith(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getMark())) {
                    //组合方
                    CombinationPrescriptionDetailVO prescriptionDetailVO = combinationPrescriptionService.queryCombinationPrescriptionDetail(combinationPreCode);
                    List<CombinationMedicationVO> combinationMedicationList = Optional.ofNullable(prescriptionDetailVO)
                            .map(CombinationPrescriptionDetailVO::getCombinationMedicationList).orElse(Collections.emptyList());
                    if (CollUtil.isEmpty(combinationMedicationList)) {
                        // 处理空列表的情况，转化成手动添加
                        List<PrescriptionActionEventContent.SkuInfo> modifiedSkus = importCombinationPreSkus.stream()
                                .map(skuInfo -> {
                                    skuInfo.setProductType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                                    skuInfo.setSourceCode(skuInfo.getSkuCode());
                                    return skuInfo;
                                }).collect(Collectors.toList());
                        manuallyAddSkuList.addAll(modifiedSkus);
                        continue;
                    } else {
                        sourceCombinationPreSkus = getCombinationPreSku(combinationPreCode, combinationMedicationList);
                    }
                } else if (combinationPreCode.startsWith(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getMark())) {
                    //推荐处方
                    PrescriptionRecommendedDetailVO detail = prescriptionRecommendService.queryRecommendPrescriptionDetailBySn(combinationPreCode);
                    if (ObjectUtil.isNull(detail)) {
                        log.error("医生开方埋点推荐处方不存在,推荐处方code:{}", combinationPreCode);
                        continue;
                    }
                    List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = detail.getRecommendedDetailVOList();
                    sourceCombinationPreSkus = getCombinationPreSku(combinationPreCode, recommendedDetailVOList, new ArrayList<>());
                }
                //组合方sku
                checkCombinationPre(extraInfo, manuallyAddSkuList, importCombinationPreSkus, combinationPreCode, sourceCombinationPreSkus, Boolean.FALSE);
            }
        } else {
            //没有组合方
            extraInfo.setContainRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
        }
        List<PrescriptionActionEventContent.CombinationPre> combinationPres = extraInfo.getCombinationPres();
        if (CollUtil.isNotEmpty(combinationPres)) {
            List<PrescriptionActionEventContent.CombinationPre> modifyCombinationPres = combinationPres.stream().filter(c -> ObjectUtil.equals(c.getModify(), PrescriptionEventRecordConstant.YES_MODIFY)).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(modifyCombinationPres)) {
                extraInfo.setRecommendModify(PrescriptionEventRecordConstant.YES_MODIFY);
            } else {
                extraInfo.setRecommendModify(PrescriptionEventRecordConstant.NO_MODIFY);
            }
            updatePrescriptionRecommendationRelation(actionEventContent.getUserActionBusinessCode(), combinationPres);
        } else if (CollUtil.isEmpty(extraInfo.getCombinationPres()) && CollUtil.isNotEmpty(allCombinationPreSkuList)) {
            extraInfo.setRecommendModify(PrescriptionEventRecordConstant.YES_MODIFY);
        }

        // 虚拟推荐方sku（算在关联的推荐方下面，上面已算，再算一下自己的虚拟推荐方）
        List<PrescriptionActionEventContent.SkuInfo> allVirtualCombinationPreSkuList = skuSourceList.stream().filter(s -> ObjectUtil.equals(EventRecordSkuSourceTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode(), s.getSourceType())).collect(Collectors.toList());
        // 虚拟推荐方逻辑（单独计算）
        if (CollUtil.isNotEmpty(allVirtualCombinationPreSkuList)) {
            log.info("处理虚拟推荐方来源, allVirtualCombinationPreSkuList:{}", allVirtualCombinationPreSkuList);
            Map<String, List<PrescriptionActionEventContent.SkuInfo>> virtualCombinationPreSkuMap = allVirtualCombinationPreSkuList.stream().collect(Collectors.groupingBy(PrescriptionActionEventContent.SkuInfo::getSourceCode));
            if (MapUtil.isEmpty(virtualCombinationPreSkuMap)) {
                return;
            }
            extraInfo.setSelectVirtualRecommend(PrescriptionEventRecordConstant.YES_SELECT_RECOMMEND);
            for (Map.Entry<String, List<PrescriptionActionEventContent.SkuInfo>> entry : virtualCombinationPreSkuMap.entrySet()) {
                String virtualCombinationPreCode = entry.getKey();
                List<PrescriptionActionEventContent.SkuInfo> importVirtualCombinationPreSkus = entry.getValue();
                List<PrescriptionActionEventContent.SkuInfo> sourceVirtualCombinationPreSkus = new ArrayList<>();
                if (virtualCombinationPreCode.startsWith(ProductTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getMark())) {
                    // 虚拟推荐方
                    CombinationPrescriptionVirtualEntity combinationPrescriptionVirtualEntity = combinationPrescriptionVirtualService.queryVirtualCombinationBySn(virtualCombinationPreCode);
                    if (ObjectUtil.isNull(combinationPrescriptionVirtualEntity)) {
                        log.error("医生开方埋点虚拟推荐方不存在，虚拟推荐方code:{}", virtualCombinationPreCode);
                        continue;
                    }
                    // 获取虚拟推荐方的药品情况
                    String detailInfo = combinationPrescriptionVirtualEntity.getDetailInfo();
                    if (StrUtil.isEmpty(detailInfo)) {
                        // 处理空列表的情况，转化成手动添加
                        List<PrescriptionActionEventContent.SkuInfo> modifiedSkus = importVirtualCombinationPreSkus.stream()
                                .map(skuInfo -> {
                                    skuInfo.setProductType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                                    skuInfo.setSourceCode(skuInfo.getSkuCode());
                                    return skuInfo;
                                }).collect(Collectors.toList());
                        manuallyAddSkuList.addAll(modifiedSkus);
                        continue;
                    } else {
                        List<CombinationPrescriptionItemDTO> prescriptionItemDTOList = JSONObject.parseArray(detailInfo, CombinationPrescriptionItemDTO.class);
                        // 组装药品详情
                        sourceVirtualCombinationPreSkus = getVirtualCombinationPreSku(virtualCombinationPreCode, prescriptionItemDTOList);
                    }
                }
                // 虚拟推荐方sku
                checkCombinationPre(extraInfo, manuallyAddSkuList, importVirtualCombinationPreSkus, virtualCombinationPreCode, sourceVirtualCombinationPreSkus, Boolean.TRUE);
            }
        } else {
            extraInfo.setContainVirtualRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
        }
        List<PrescriptionActionEventContent.CombinationPre> virtualCombinationPres = extraInfo.getVirtualCombinationPres();
        if (CollUtil.isNotEmpty(virtualCombinationPres)) {
            List<PrescriptionActionEventContent.CombinationPre> modifyVirtualCombinationPres = virtualCombinationPres.stream().filter(c -> ObjectUtil.equals(c.getModify(), PrescriptionEventRecordConstant.YES_MODIFY)).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(modifyVirtualCombinationPres)) {
                extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.YES_MODIFY);
            } else {
                extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.NO_MODIFY);
            }
        } else if (CollUtil.isEmpty(extraInfo.getVirtualCombinationPres()) && CollUtil.isNotEmpty(allVirtualCombinationPreSkuList)) {
            extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.YES_MODIFY);
        }
        setExtraInfoDefaultVal(extraInfo);
        eventTraceSDK.preSaveBusinessEventRecord(new PrescriptionActionEvent(), new PrescriptionActionEventRecordFactory(adAssistantFeignClient, instanceRelationService, actionEventContent));
    }

    /**
     * 如果虚拟推荐方存在，需要添加上关联推荐方的药品及来源
     */
    private void setAssociationCombinationSkuInfos(List<PrescriptionActionEventContent.SkuInfo> skuSourceList) {
        try {
            boolean virtualCombinationFlag = skuSourceList.stream().anyMatch(s ->
                    ObjectUtil.equals(EventRecordSkuSourceTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode(), s.getSourceType()));

            if (virtualCombinationFlag) {
                // 处理虚拟推荐方关联的推荐方，塞入关联推荐方来源
                dealAssociationCombinationPrescription(skuSourceList);
                // 处理虚拟推荐方包含推荐处方药品，塞入关联推荐处方来源
                dealAssociationRecommendPrescription(skuSourceList);
            } else {
                log.info("本次埋点不包含虚拟推荐方，不需要进行填充关联推荐方来源 or 推荐处方来源");
            }
        } catch (Exception e) {
            log.error("虚拟推荐方关联推荐方来源 or 推荐处方来源 赋值失败，skuSourceList:{}, e:", skuSourceList, e);
        }
    }

    /**
     * 处理虚拟推荐方关联的推荐方，塞入推荐方来源
     */
    private void dealAssociationCombinationPrescription(List<PrescriptionActionEventContent.SkuInfo> skuSourceList) {
        // 存储虚拟推荐方SN -> 关联推荐方SN的映射
        Map<String, String> virtualToCombinationSnMap = Maps.newHashMap();

        List<String> virtualCombinationSnList = skuSourceList.stream()
                .map(PrescriptionActionEventContent.SkuInfo::getSourceCode)
                .filter(StrUtil::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());

        Map<String, CombinationPrescriptionVirtualEntity> virtualEntityMap = combinationPrescriptionVirtualService.queryVirtualCombinationMapBySnList(virtualCombinationSnList);

        if (MapUtil.isEmpty(virtualEntityMap)) {
            log.error("查询虚拟推荐方Map error, virtualCombinationSnList:{}", virtualCombinationSnList);
            return;
        }

        // 构建虚拟SN->关联SN映射 & 收集关联SN
        Set<String> combinationSnSet = new HashSet<>();
        for (String virtualSn : virtualCombinationSnList) {
            CombinationPrescriptionVirtualEntity entity = virtualEntityMap.get(virtualSn);
            if (entity != null && StrUtil.isNotEmpty(entity.getCombinationSn())) {
                virtualToCombinationSnMap.put(virtualSn, entity.getCombinationSn());
                combinationSnSet.add(entity.getCombinationSn());
            }
        }

        if (combinationSnSet.isEmpty()) {
            log.info("未找到有效的关联推荐方SN");
            return;
        }

        // 查询关联推荐方药品信息
        Map<String, List<CombinationMedicationVO>> combinationMedicationMap = combinationPrescriptionService.getCombinationMedicationMap(new ArrayList<>(combinationSnSet));

        if (MapUtil.isEmpty(combinationMedicationMap)) {
            log.error("查询关联推荐方药品 error, combinationSnSet:{}", combinationSnSet);
            return;
        }

        // 遍历映射关系，为每个关联药品设置虚拟SN
        virtualToCombinationSnMap.forEach((virtualSn, combinationSn) -> {
            List<CombinationMedicationVO> medList = combinationMedicationMap.get(combinationSn);
            if (CollUtil.isNotEmpty(medList)) {
                List<PrescriptionActionEventContent.SkuInfo> combinationPreSku = getCombinationPreSku(combinationSn, medList);
                combinationPreSku.forEach(sku -> {
                    // 如果说药品的productType是5，转换成1（跟老埋点逻辑保持一致，避免查询不到对应推荐方）
                    if (ObjectUtil.equals(ProductTypeEnum.CHINESE_PATENT.getCode(), sku.getProductType())) {
                        sku.setProductType(ProductTypeEnum.MEDICINE.getCode());
                    }
                    sku.setSourceType(EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode());
                    // 设置对应的虚拟推荐方SN（新增字段）
                    sku.setSourceVirtualCode(virtualSn);
                });
                skuSourceList.addAll(combinationPreSku);
            }
        });
    }

    /**
     * 处理虚拟推荐方包含推荐处方药品，塞入关联推荐处方来源
     */
    private void dealAssociationRecommendPrescription(List<PrescriptionActionEventContent.SkuInfo> skuSourceList) {
        // 如果有businessCode，且来源是虚拟推荐方，赋值上推荐处方来源
        List<PrescriptionActionEventContent.SkuInfo> newSkuList = new ArrayList<>();

        for (PrescriptionActionEventContent.SkuInfo skuInfo : skuSourceList) {
            if (ObjectUtil.equals(EventRecordSkuSourceTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode(), skuInfo.getSourceType())
                    && StrUtil.isNotEmpty(skuInfo.getBusinessCode())) {
                // 赋值推荐处方来源
                PrescriptionActionEventContent.SkuInfo newSku = new PrescriptionActionEventContent.SkuInfo();
                newSku.setProductType(skuInfo.getProductType());
                newSku.setSkuCode(skuInfo.getSkuCode());
                newSku.setSkuId(skuInfo.getSkuId());
                newSku.setSkuNum(skuInfo.getSkuNum());
                newSku.setSourceCode(skuInfo.getBusinessCode());
                newSku.setSourceType(EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode());
                newSku.setSourceVirtualCode(skuInfo.getSourceCode());
                newSkuList.add(newSku);
            }
        }

        if (CollectionUtil.isNotEmpty(newSkuList)) {
            skuSourceList.addAll(newSkuList);
            log.info("已添加{}个推荐处方来源", newSkuList.size());
        }
    }

    private List<PrescriptionActionEventContent.SkuInfo> getCombinationPreSku(String businessCode, List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList, List<ProtocolPrescriptionVO> protocolPrescriptionVOList) {
        if (CollUtil.isEmpty(recommendedDetailVOList) && CollUtil.isEmpty(protocolPrescriptionVOList)) {
            return Lists.newArrayList();
        }
        List<PrescriptionActionEventContent.SkuInfo> skuInfos = new ArrayList<>();
        if (CollUtil.isNotEmpty(recommendedDetailVOList)) {
            for (PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO : recommendedDetailVOList) {
                PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                skuInfo.setSkuId(recommendedDetailVO.getSkuId());
                skuInfo.setSkuCode(recommendedDetailVO.getSkuCode());
                skuInfo.setSkuName(recommendedDetailVO.getSkuName());
                skuInfo.setSkuNum(NumberUtil.toBigDecimal(recommendedDetailVO.getQuantity()));
                skuInfo.setProductType(recommendedDetailVO.getProductType());
                skuInfo.setSourceType(businessCode.startsWith(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getMark()) ? EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode() : EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode());
                skuInfo.setSourceCode(businessCode);
                skuInfos.add(skuInfo);
            }
        }
        if (CollUtil.isNotEmpty(protocolPrescriptionVOList)) {
            for (ProtocolPrescriptionVO protocolPrescriptionVO : protocolPrescriptionVOList) {
                PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                ChineseUsageDosageVO usageDosage = protocolPrescriptionVO.getUsageDosage();
                Integer postsNum = usageDosage.getPostsNum();
                skuInfo.setSkuId(protocolPrescriptionVO.getId());
                skuInfo.setSkuCode(protocolPrescriptionVO.getPrescriptionSn());
                skuInfo.setSkuName(protocolPrescriptionVO.getPrescriptionName());
                skuInfo.setSkuNum(NumberUtil.toBigDecimal(postsNum));
                skuInfo.setProductType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
                skuInfo.setSourceType(businessCode.startsWith(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getMark()) ? EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode() : EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode());
                skuInfo.setSourceCode(businessCode);
                skuInfos.add(skuInfo);
            }
        }
        return skuInfos;
    }

    private List<PrescriptionActionEventContent.SkuInfo> getCombinationPreSku(String businessCode, List<CombinationMedicationVO> combinationMedicationList) {
        if (CollUtil.isEmpty(combinationMedicationList)) {
            return Lists.newArrayList();
        }
        List<PrescriptionActionEventContent.SkuInfo> skuInfos = Lists.newArrayListWithCapacity(combinationMedicationList.size());
        for (CombinationMedicationVO cm : combinationMedicationList) {
            PrescriptionActionEventContent.SkuInfo skuInfo = buildSkuInfo(null, cm.getMedicationCode(),
                    cm.getMedicationName(), cm.getMedicationType(), NumberUtil.toBigDecimal(cm.getMedicationNum()));
            skuInfo.setSourceCode(businessCode);
            skuInfos.add(skuInfo);
        }
        return skuInfos;
    }

    private List<PrescriptionActionEventContent.SkuInfo> getVirtualCombinationPreSku(String businessCode, List<CombinationPrescriptionItemDTO> prescriptionItemDTOList) {
        if (CollUtil.isEmpty(prescriptionItemDTOList)) {
            return Lists.newArrayList();
        }
        List<PrescriptionActionEventContent.SkuInfo> skuInfos = Lists.newArrayListWithCapacity(prescriptionItemDTOList.size());
        for (CombinationPrescriptionItemDTO cm : prescriptionItemDTOList) {
            PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
            skuInfo.setSkuCode(cm.getMedicineCode());
            skuInfo.setSkuName(cm.getMedicineName());
            skuInfo.setProductType(cm.getMedicineType());
            skuInfo.setSkuNum(NumberUtil.toBigDecimal(cm.getMedicineNum()));
            skuInfo.setSourceCode(businessCode);
            // 推荐处方进行赋值，用于后续计算区分
            if (ObjectUtil.equals(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), cm.getBusinessType())) {
                skuInfo.setBusinessCode(cm.getBusinessCode());
            }
            skuInfos.add(skuInfo);
        }
        return skuInfos;
    }

    private void checkCombinationPre(PrescriptionActionEventContent.ExtraInfo extraInfo,
                                     List<PrescriptionActionEventContent.SkuInfo> manuallyAddSkuList,
                                     List<PrescriptionActionEventContent.SkuInfo> importCombinationPreSkus,
                                     String combinationPreCode,
                                     List<PrescriptionActionEventContent.SkuInfo> sourceCombinationPreSkus,
                                     Boolean isVirtual) {
        // 原始逻辑：计算基础倍数和剩余药品
        if (sourceCombinationPreSkus.isEmpty()) {
            return;
        }
        Map<String, BigDecimal> preSkuMap = importCombinationPreSkus.stream()
                .collect(Collectors.toMap(
                        sku -> generateOnlyKey(sku, isVirtual),
                        PrescriptionActionEventContent.SkuInfo::getSkuNum,
                        BigDecimal::add // 合并函数，遇到重复 key 时累加
                ));
        int maxPossibleMultiple = Integer.MAX_VALUE;
        for (PrescriptionActionEventContent.SkuInfo sku : sourceCombinationPreSkus) {
            String skuCode = sku.getSkuCode();
            int combinationQty = sku.getSkuNum().intValue();
            if (combinationQty <= 0) {
                log.error("组合推荐中SKU数量必须大于0，skuCode:{}", skuCode);
            }
            BigDecimal preQty = preSkuMap.get(generateOnlyKey(sku, isVirtual));
            if (preQty == null) {
                maxPossibleMultiple = 0;
                break;
            }
            int currentMultiple = NumberUtil.div(preQty, combinationQty).intValue();
            maxPossibleMultiple = Math.min(maxPossibleMultiple, currentMultiple);
        }

        if (maxPossibleMultiple == Integer.MAX_VALUE) maxPossibleMultiple = 0;

        Map<String, BigDecimal> remainingMap = new HashMap<>();
        for (PrescriptionActionEventContent.SkuInfo sku : sourceCombinationPreSkus) {
            BigDecimal remaining = NumberUtil.sub(preSkuMap.get(generateOnlyKey(sku, isVirtual)), NumberUtil.mul(sku.getSkuNum(), maxPossibleMultiple));
            if (NumberUtil.isGreater(remaining, BigDecimal.ZERO)) {
                remainingMap.put(generateOnlyKey(sku, isVirtual), remaining);
            }
        }

        // 1. 计算二次组合的最大可能倍数
        int maxAdditionalMultiple = 0;

        // 新增逻辑：处理剩余药品与手动添加药品的二次组合
        if (MapUtil.isNotEmpty(remainingMap)) {
            // 2. 合并手动添加药品的数量（相同SKU合并）
            Map<String, BigDecimal> manualAddMap = manuallyAddSkuList.stream()
                    .collect(Collectors.groupingBy(PrescriptionActionEventContent.SkuInfo::getSkuCode,
                            Collectors.reducing(BigDecimal.ZERO, PrescriptionActionEventContent.SkuInfo::getSkuNum, BigDecimal::add)));

            // 修正：计算maxAdditionalMultiple时仅使用手动添加的数量
            maxAdditionalMultiple = Integer.MAX_VALUE;
            for (PrescriptionActionEventContent.SkuInfo sku : sourceCombinationPreSkus) {
                String skuCode = sku.getSkuCode();
                int combinationQty = sku.getSkuNum().intValue();
                BigDecimal remainingQty = remainingMap.getOrDefault(generateOnlyKey(sku, isVirtual), BigDecimal.ZERO);
                BigDecimal manualQty = manualAddMap.getOrDefault(skuCode, BigDecimal.ZERO);
                if (NumberUtil.equals(remainingQty, BigDecimal.ZERO) && NumberUtil.equals(manualQty, BigDecimal.ZERO)) {
                    maxAdditionalMultiple = 0;
                    break;
                }
                int intValue = NumberUtil.div(NumberUtil.add(remainingQty, manualQty), combinationQty).intValue();
                if (intValue == 0) {
                    maxAdditionalMultiple = 0;
                    break;
                }
                int currentMultiple = NumberUtil.div(remainingQty, combinationQty).intValue();
                if (!NumberUtil.equals(currentMultiple, intValue)) {
                    currentMultiple = currentMultiple + 1;
                }
                maxAdditionalMultiple = Math.min(maxAdditionalMultiple, currentMultiple);
            }
            if (maxAdditionalMultiple == Integer.MAX_VALUE) maxAdditionalMultiple = 0;

            // 3. 处理有效倍数情况
            if (maxAdditionalMultiple > 0) {
                maxPossibleMultiple = maxPossibleMultiple + maxAdditionalMultiple;
                // 记录需要删除的手动添加药品
                Map<String, BigDecimal> toDeduct = new HashMap<>();

                // 计算需要从手动添加列表中扣除的数量
                for (PrescriptionActionEventContent.SkuInfo sku : sourceCombinationPreSkus) {
                    String skuCode = sku.getSkuCode();
                    int combinationQty = sku.getSkuNum().intValue();
                    // 总需要量 = 组合量 * 倍数
                    BigDecimal totalNeed = NumberUtil.toBigDecimal(NumberUtil.mul(combinationQty, maxAdditionalMultiple));
                    // 需要从手动添加中补充的量 = 总需要量 - 剩余量
                    BigDecimal manualNeed = totalNeed.subtract(remainingMap.getOrDefault(generateOnlyKey(sku, isVirtual), BigDecimal.ZERO));
                    if (manualNeed.compareTo(BigDecimal.ZERO) > 0) {
                        // 检查手动添加列表是否有足够数量
                        BigDecimal manualAvailable = manualAddMap.getOrDefault(skuCode, BigDecimal.ZERO);
                        if (manualAvailable.compareTo(manualNeed) >= 0) {
                            toDeduct.put(skuCode, manualNeed);
                        } else {
                            maxAdditionalMultiple = 0;  // 数量不足，放弃本次组合
                            break;
                        }
                    }
                }
                // 4. 执行扣除操作
                if (maxAdditionalMultiple > 0 && !toDeduct.isEmpty()) {
                    // 遍历手动添加列表进行扣减
                    Iterator<PrescriptionActionEventContent.SkuInfo> iterator = manuallyAddSkuList.iterator();
                    while (iterator.hasNext()) {
                        PrescriptionActionEventContent.SkuInfo sku = iterator.next();
                        String skuCode = sku.getSkuCode();
                        if (toDeduct.containsKey(skuCode)) {
                            BigDecimal deductQty = toDeduct.get(skuCode);
                            BigDecimal newQty = sku.getSkuNum().subtract(deductQty);
                            if (newQty.compareTo(BigDecimal.ZERO) <= 0) {
                                iterator.remove();  // 数量扣减完则移除
                            } else {
                                sku.setSkuNum(newQty);  // 更新数量
                            }
                            // 更新需要扣除的总量
                            toDeduct.put(skuCode, toDeduct.get(skuCode).subtract(deductQty));
                            if (toDeduct.get(skuCode).compareTo(BigDecimal.ZERO) <= 0) {
                                toDeduct.remove(skuCode);
                            }
                        }
                    }
                    // 计算需要扣除的remaining和manualAdd数量
                    for (PrescriptionActionEventContent.SkuInfo sku : sourceCombinationPreSkus) {
                        int combinationQty = sku.getSkuNum().intValue();
                        BigDecimal totalNeed = BigDecimal.valueOf(combinationQty * maxAdditionalMultiple);
                        // 扣除remaining部分
                        BigDecimal remaining = remainingMap.getOrDefault(generateOnlyKey(sku, isVirtual), BigDecimal.ZERO);
                        BigDecimal usedFromRemaining = remaining.min(totalNeed);
                        BigDecimal surplus = remaining.subtract(usedFromRemaining);
                        if (NumberUtil.isGreater(surplus, BigDecimal.ZERO)) {
                            remainingMap.put(generateOnlyKey(sku, isVirtual), surplus);
                        } else {
                            remainingMap.remove(generateOnlyKey(sku, isVirtual));
                        }
                    }
                    log.info("二次组合成功，扣除后手动列表：{}", JsonUtils.toJSONString(manuallyAddSkuList));
                }
            }
        }
        List<PrescriptionActionEventContent.CombinationPre> combinationPres = getCombinationPreOrVirtualCombinationPre(extraInfo, isVirtual);
        if (CollUtil.isEmpty(combinationPres)) {
            combinationPres = new ArrayList<>();
        }
        if (maxPossibleMultiple > 0 || MapUtil.isNotEmpty(remainingMap)) {
            setRecommendFlag(extraInfo, isVirtual);
            PrescriptionActionEventContent.CombinationPre combinationPre = new PrescriptionActionEventContent.CombinationPre();
            combinationPre.setCode(combinationPreCode);
            combinationPre.setCompleteNum(maxPossibleMultiple);
            combinationPre.setRepairNum(maxAdditionalMultiple);
            combinationPre.setModify(PrescriptionEventRecordConstant.NO_MODIFY);
            int finalMaxPossibleMultiple = maxPossibleMultiple;
            if (maxPossibleMultiple > 0) {
                List<PrescriptionActionEventContent.SkuInfo> recommendSkuInfos = sourceCombinationPreSkus.stream()
                        .map(s -> buildSkuInfo(s.getSkuId(), s.getSkuCode(), s.getSkuName(), s.getProductType(), NumberUtil.mul(s.getSkuNum(), finalMaxPossibleMultiple)))
                        .collect(Collectors.toList());
                combinationPre.setRecommendSkuInfos(recommendSkuInfos);
            }
            combinationPres.add(combinationPre);
            setCombinationPreOrVirtualCombinationPre(extraInfo, combinationPres, isVirtual);
            if (CollUtil.isNotEmpty(remainingMap)) {
                int iterationCount = 0;
                int maxIterations = 300;
                combinationPre.setModify(PrescriptionEventRecordConstant.YES_MODIFY);
                List<List<PrescriptionActionEventContent.SkuInfo>> incompleteSkuInfos = new ArrayList<>();
                do {
                    iterationCount++;
                    // 检查是否超过最大迭代次数
                    if (iterationCount > maxIterations) {
                        // 可以抛出异常或日志记录，表示超过最大次数
                        log.warn("埋点组合方统计超过最大迭代次数500次，可能存在死循环:{}", JSONUtil.toJsonStr(importCombinationPreSkus));
                        break;
                    }
                    List<PrescriptionActionEventContent.SkuInfo> incompleteSkuInfo = new ArrayList<>();
                    for (PrescriptionActionEventContent.SkuInfo combinationPreSku : sourceCombinationPreSkus) {
                        String skuCode = combinationPreSku.getSkuCode();
                        //原始模板数量
                        BigDecimal skuNum = combinationPreSku.getSkuNum();
                        //组合方sku剩余数量
                        BigDecimal remainingQuantity = remainingMap.getOrDefault(generateOnlyKey(combinationPreSku, isVirtual), BigDecimal.ZERO);

                        if (NumberUtil.equals(remainingQuantity, BigDecimal.ZERO)) {
                            remainingMap.remove(generateOnlyKey(combinationPreSku, isVirtual));
                            continue;
                        }
                        PrescriptionActionEventContent.SkuInfo skuInfo = BeanUtil.toBean(combinationPreSku, PrescriptionActionEventContent.SkuInfo.class);
                        skuInfo.setSkuId(combinationPreSku.getSkuId());
                        if (NumberUtil.isGreaterOrEqual(skuNum, remainingQuantity)) {
                            skuInfo.setSkuNum(remainingQuantity);
                            remainingMap.remove(generateOnlyKey(combinationPreSku, isVirtual));
                        } else {
                            skuInfo.setSkuNum(NumberUtil.sub(skuNum));
                            remainingMap.put(generateOnlyKey(combinationPreSku, isVirtual), NumberUtil.sub(remainingQuantity, skuNum));
                        }
                        incompleteSkuInfo.add(skuInfo);
                    }
                    if (CollUtil.isNotEmpty(incompleteSkuInfo)) {
                        incompleteSkuInfos.add(incompleteSkuInfo);
                    }
                } while (MapUtil.isNotEmpty(remainingMap));
                combinationPre.setIncompleteSkuInfos(incompleteSkuInfos);
                combinationPre.setModifyNum(incompleteSkuInfos.size());
            }
        }
    }

    /**
     * 生成唯一标识
     */
    public String generateOnlyKey(PrescriptionActionEventContent.SkuInfo skuInfo, Boolean isVirtual) {
        if (isVirtual) {
            // 虚拟推荐方
            if (StrUtil.isEmpty(skuInfo.getBusinessCode())) {
                return skuInfo.getSkuCode();
            }
            return skuInfo.getSkuCode() + "_" + skuInfo.getBusinessCode();
        } else {
            return skuInfo.getSkuCode();
        }
    }

    public PrescriptionActionEventContent.SkuInfo buildSkuInfo(Long skuId, String skuCode, String skuName, Integer productType, BigDecimal skuNum) {
        PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
        skuInfo.setSkuId(skuId);
        skuInfo.setSkuCode(skuCode);
        skuInfo.setSkuName(skuName);
        skuInfo.setProductType(productType);
        skuInfo.setSkuNum(skuNum);
        return skuInfo;
    }

    private void setExtraInfoSkuInfos(PrescriptionActionEventContent.ExtraInfo extraInfo, List<PrescriptionActionEventContent.SkuInfo> skuSourceList) {
        List<PrescriptionActionEventContent.SkuInfo> skuInfos = skuSourceList.stream()
                // 过滤虚拟推荐方赋值的推荐方来源的药品，不进行拼凑逻辑
                .filter(s -> StrUtil.isEmpty(s.getSourceVirtualCode()))
                .collect(Collectors.toMap(
                        PrescriptionActionEventContent.SkuInfo::getSkuCode, // 使用SkuCode作为键
                        s -> s, // 第一次出现的SkuInfo对象作为值
                        (v1, v2) -> {
                            // 当有相同的SkuCode时，合并数量
                            BigDecimal combinedSkuNum = NumberUtil.add(v1.getSkuNum(), v2.getSkuNum());
                            // 返回一个新的SkuInfo对象，其他属性可以任选v1或v2的值
                            return buildSkuInfo(v1.getSkuId(), v1.getSkuCode(), v1.getSkuName(), v1.getProductType(), combinedSkuNum);
                        }
                ))
                .values().stream()
                .map(v -> buildSkuInfo(v.getSkuId(), v.getSkuCode(), v.getSkuName(), v.getProductType(), v.getSkuNum()))
                .collect(Collectors.toList());
        extraInfo.setSkuInfos(skuInfos);
        extraInfo.setSkuSourceList(BeanUtil.copyToList(skuSourceList, PrescriptionActionEventContent.SkuInfo.class));
    }

    private void updatePrescriptionRecommendationRelation(String parentSn, List<PrescriptionActionEventContent.CombinationPre> combinationPres) {
        try {
            if (CollUtil.isEmpty(combinationPres)) {
                return;
            }
            RecommendationModifiedReq req = RecommendationModifiedReq.builder().parentSn(parentSn).build();
            Map<String, RecommendationModifiedReq.RecommendationModifiedInfo> recommendationModifiedInfoMap = new HashMap<>();
            for (PrescriptionActionEventContent.CombinationPre combinationPre : combinationPres) {
                RecommendationModifiedReq.RecommendationModifiedInfo recommendationModifiedInfo = new RecommendationModifiedReq.RecommendationModifiedInfo();
                recommendationModifiedInfo.setModifiedQuantity(combinationPre.getModifyNum());
                recommendationModifiedInfo.setNotModifiedQuantity(combinationPre.getCompleteNum());
                recommendationModifiedInfoMap.put(combinationPre.getCode(), recommendationModifiedInfo);
            }
            req.setRecommendationModifiedInfoMap(recommendationModifiedInfoMap);
            prescriptionRecommendationRelationService.updateModified(req);
        } catch (Exception e) {
            log.error("埋点更新推荐方关联信息异常", e);
        }
    }

    private void setExtraInfoDefaultVal(PrescriptionActionEventContent.ExtraInfo extraInfo) {
        if (ObjectUtil.isNull(extraInfo.getRecommendModify())) {
            extraInfo.setRecommendModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
        }
        if (ObjectUtil.isNull(extraInfo.getSelectRecommend())) {
            extraInfo.setSelectRecommend(PrescriptionEventRecordConstant.NO_SELECT_RECOMMEND);
        }
        if (ObjectUtil.isNull(extraInfo.getSystemRecommend())) {
            extraInfo.setSystemRecommend(PrescriptionEventRecordConstant.NO_SYSTEM_RECOMMEND);
        }
        if (ObjectUtil.isNull(extraInfo.getContainRecommend())) {
            extraInfo.setContainRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
        }
        if (ObjectUtil.isNull(extraInfo.getRecommendVirtualModify())) {
            extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
        }
        if (ObjectUtil.isNull(extraInfo.getSelectVirtualRecommend())) {
            extraInfo.setSelectVirtualRecommend(PrescriptionEventRecordConstant.NO_SELECT_RECOMMEND);
        }
        if (ObjectUtil.isNull(extraInfo.getSystemVirtualRecommend())) {
            extraInfo.setSystemVirtualRecommend(PrescriptionEventRecordConstant.NO_SYSTEM_RECOMMEND);
        }
        if (ObjectUtil.isNull(extraInfo.getContainVirtualRecommend())) {
            extraInfo.setContainVirtualRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
        }
    }

    /**
     * 区分虚拟推荐方 / 推荐方 设置对应的包含推荐方字段
     */
    private void setRecommendFlag(PrescriptionActionEventContent.ExtraInfo extraInfo, Boolean isVirtual) {
        if (isVirtual) {
            extraInfo.setContainVirtualRecommend(PrescriptionEventRecordConstant.YES_CONTAIN_RECOMMEND);
        } else {
            extraInfo.setContainRecommend(PrescriptionEventRecordConstant.YES_CONTAIN_RECOMMEND);
        }
    }

    /**
     * 区分虚拟推荐方 / 推荐方 获取对应的CombinationPre
     */
    private List<PrescriptionActionEventContent.CombinationPre> getCombinationPreOrVirtualCombinationPre(PrescriptionActionEventContent.ExtraInfo extraInfo, Boolean isVirtual) {
        if (isVirtual) {
            return extraInfo.getVirtualCombinationPres();
        } else {
            return extraInfo.getCombinationPres();
        }
    }

    private void setCombinationPreOrVirtualCombinationPre(PrescriptionActionEventContent.ExtraInfo extraInfo, List<PrescriptionActionEventContent.CombinationPre> combinationPres, Boolean isVirtual) {
        if (isVirtual) {
            extraInfo.setVirtualCombinationPres(combinationPres);
        } else {
            extraInfo.setCombinationPres(combinationPres);
        }
    }

    @Override
    public void prescriptionActionRecordRepairVirtualCombinationData(PrescriptionActionEventContent actionEventContent) {
        String parentSn = actionEventContent.getUserActionBusinessCode();
        BusinessEventRecordResponse response = queryLastPrescriptionAction(parentSn);
        if (ObjectUtil.isNull(response)) {
            log.error("处方埋点信息,parentSn:{}", parentSn);
            return;
        }
        Long ucDoctorId = actionEventContent.getUcDoctorId();
        String preParentInstanceSn = actionEventContent.getUserActionBusinessCode();
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(preParentInstanceSn);
        if (ObjectUtil.isNull(prescriptionInstanceRelation)) {
            log.error("联合父处方不存在,preParentInstanceSn:{}", preParentInstanceSn);
            return;
        }
        actionEventContent.setUcDoctorId(ucDoctorId);
        actionEventContent.setDoctorId(prescriptionInstanceRelation.getDoctorId());
        actionEventContent.setUcPatientId(prescriptionInstanceRelation.getUcPatientId());
        actionEventContent.setPatientId(prescriptionInstanceRelation.getPatientId());
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.queryByParentInstanceSn(preParentInstanceSn);
        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            log.error("处方实例关联关系不存在,preParentInstanceSn:{}", preParentInstanceSn);
            return;
        }

        Set<Long> instanceIds = prescriptionInstanceRelations.stream().filter(p -> p.getInstanceSn().startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE)).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
        if (CollUtil.isNotEmpty(instanceIds)) {
            //校验是否全部审核通过
            List<RecomAuditLog> recomAuditLogs = recomAuditLogDao.findByRecomIds(instanceIds);
            // 检查是否存在任何 instanceId 不在 recomAuditLogs 中，或存在 status = 0 的记录，审核未通过
            boolean result = instanceIds.stream().allMatch(recomId -> recomAuditLogs.stream()
                    .anyMatch(log -> log.getRecomId().equals(recomId) && log.getStatus() != 0));
            if (BooleanUtil.isFalse(result)) {
                log.error("存在审核未通过的处方实例,instanceIds:{}", instanceIds);
                return;
            }
        }

        List<PrescriptionActionEventContent.SkuInfo> allSkuSourceList = Optional.of(actionEventContent).map(PrescriptionActionEventContent::getExtraInfo)
                .map(PrescriptionActionEventContent.ExtraInfo::getSkuSourceList).orElse(Lists.newArrayList());

        PrescriptionActionEventContent.ExtraInfo allExtraInfo = actionEventContent.getExtraInfo();
        if (ObjectUtil.isNull(allExtraInfo)) {
            allExtraInfo = new PrescriptionActionEventContent.ExtraInfo();
        }
        allExtraInfo.setRecommendSkuInfos(Lists.newArrayList());
        allExtraInfo.setCombinationPres(Lists.newArrayList());
        allExtraInfo.setVirtualCombinationPres(Lists.newArrayList());
        allExtraInfo.setRecommendModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
        allExtraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
        allExtraInfo.setContainRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
        allExtraInfo.setContainVirtualRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
        allExtraInfo.setPreCreateAt(DateUtil.date(prescriptionInstanceRelation.getCreatedAt()));
        allExtraInfo.setChildPreInstanceSns(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList()));
        actionEventContent.setExtraInfo(allExtraInfo);
        if (CollUtil.isNotEmpty(allSkuSourceList)) {
            //组合方埋点
            log.info("处理推荐方埋点，actionEventContent:{}", JSONObject.toJSONString(actionEventContent));
            PrescriptionActionEventContent.ExtraInfo extraInfo = actionEventContent.getExtraInfo();
            List<PrescriptionActionEventContent.SkuInfo> skuSourceList = extraInfo.getSkuSourceList();
            if (CollUtil.isEmpty(skuSourceList)) {
                return;
            }

            // 是否包含虚拟推荐方（包含需要新增关联推荐方来源）
            setAssociationCombinationSkuInfos(skuSourceList);

            setExtraInfoSkuInfos(extraInfo, skuSourceList);
            //手动加入的sku
            List<PrescriptionActionEventContent.SkuInfo> manuallyAddSkuList = skuSourceList.stream().filter(s -> ObjectUtil.equals(s.getSourceType(), EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode())).collect(Collectors.toList());
            //组合方sku（可能包含推荐处方）
            List<PrescriptionActionEventContent.SkuInfo> allCombinationPreSkuList = skuSourceList.stream().filter(s -> ObjectUtil.equals(s.getSourceType(), EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode()) || ObjectUtil.equals(s.getSourceType(), EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode())).collect(Collectors.toList());

            if (CollUtil.isNotEmpty(allCombinationPreSkuList)) {
                log.info("处理推荐方来源, allCombinationPreSkuList:{}", allCombinationPreSkuList);
                Map<String, List<PrescriptionActionEventContent.SkuInfo>> combinationPreSkuMap = allCombinationPreSkuList.stream().collect(Collectors.groupingBy(PrescriptionActionEventContent.SkuInfo::getSourceCode));
                if (MapUtil.isEmpty(combinationPreSkuMap)) {
                    return;
                }
                extraInfo.setSelectRecommend(PrescriptionEventRecordConstant.YES_SELECT_RECOMMEND);
                for (Map.Entry<String, List<PrescriptionActionEventContent.SkuInfo>> entry : combinationPreSkuMap.entrySet()) {
                    String combinationPreCode = entry.getKey();
                    List<PrescriptionActionEventContent.SkuInfo> importCombinationPreSkus = entry.getValue();
                    List<PrescriptionActionEventContent.SkuInfo> sourceCombinationPreSkus = new ArrayList<>();
                    if (combinationPreCode.startsWith(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getMark())) {
                        //组合方
                        CombinationPrescriptionDetailVO prescriptionDetailVO = combinationPrescriptionService.queryCombinationPrescriptionDetail(combinationPreCode);
                        List<CombinationMedicationVO> combinationMedicationList = Optional.ofNullable(prescriptionDetailVO)
                                .map(CombinationPrescriptionDetailVO::getCombinationMedicationList).orElse(Collections.emptyList());
                        if (CollUtil.isEmpty(combinationMedicationList)) {
                            // 处理空列表的情况，转化成手动添加
                            List<PrescriptionActionEventContent.SkuInfo> modifiedSkus = importCombinationPreSkus.stream()
                                    .map(skuInfo -> {
                                        skuInfo.setProductType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                                        skuInfo.setSourceCode(skuInfo.getSkuCode());
                                        return skuInfo;
                                    }).collect(Collectors.toList());
                            manuallyAddSkuList.addAll(modifiedSkus);
                            continue;
                        } else {
                            sourceCombinationPreSkus = getCombinationPreSku(combinationPreCode, combinationMedicationList);
                        }
                    } else if (combinationPreCode.startsWith(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getMark())) {
                        //推荐处方
                        PrescriptionRecommendedDetailVO detail = prescriptionRecommendService.queryRecommendPrescriptionDetailBySn(combinationPreCode);
                        if (ObjectUtil.isNull(detail)) {
                            log.error("医生开方埋点推荐处方不存在,推荐处方code:{}", combinationPreCode);
                            continue;
                        }
                        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = detail.getRecommendedDetailVOList();
                        sourceCombinationPreSkus = getCombinationPreSku(combinationPreCode, recommendedDetailVOList, new ArrayList<>());
                    }
                    //组合方sku
                    checkCombinationPre(extraInfo, manuallyAddSkuList, importCombinationPreSkus, combinationPreCode, sourceCombinationPreSkus, Boolean.FALSE);
                }
            } else {
                //没有组合方
                extraInfo.setContainRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
            }
            List<PrescriptionActionEventContent.CombinationPre> combinationPres = extraInfo.getCombinationPres();
            if (CollUtil.isNotEmpty(combinationPres)) {
                List<PrescriptionActionEventContent.CombinationPre> modifyCombinationPres = combinationPres.stream().filter(c -> ObjectUtil.equals(c.getModify(), PrescriptionEventRecordConstant.YES_MODIFY)).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(modifyCombinationPres)) {
                    extraInfo.setRecommendModify(PrescriptionEventRecordConstant.YES_MODIFY);
                } else {
                    extraInfo.setRecommendModify(PrescriptionEventRecordConstant.NO_MODIFY);
                }
                updatePrescriptionRecommendationRelation(actionEventContent.getUserActionBusinessCode(), combinationPres);
            } else if (CollUtil.isEmpty(extraInfo.getCombinationPres()) && CollUtil.isNotEmpty(allCombinationPreSkuList)) {
                extraInfo.setRecommendModify(PrescriptionEventRecordConstant.YES_MODIFY);
            }

            // 虚拟推荐方sku（算在关联的推荐方下面，上面已算，再算一下自己的虚拟推荐方）
            List<PrescriptionActionEventContent.SkuInfo> allVirtualCombinationPreSkuList = skuSourceList.stream().filter(s -> ObjectUtil.equals(EventRecordSkuSourceTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode(), s.getSourceType())).collect(Collectors.toList());
            // 虚拟推荐方逻辑（单独计算）
            if (CollUtil.isNotEmpty(allVirtualCombinationPreSkuList)) {
                log.info("处理虚拟推荐方来源, allVirtualCombinationPreSkuList:{}", allVirtualCombinationPreSkuList);
                Map<String, List<PrescriptionActionEventContent.SkuInfo>> virtualCombinationPreSkuMap = allVirtualCombinationPreSkuList.stream().collect(Collectors.groupingBy(PrescriptionActionEventContent.SkuInfo::getSourceCode));
                if (MapUtil.isEmpty(virtualCombinationPreSkuMap)) {
                    return;
                }
                extraInfo.setSelectVirtualRecommend(PrescriptionEventRecordConstant.YES_SELECT_RECOMMEND);
                for (Map.Entry<String, List<PrescriptionActionEventContent.SkuInfo>> entry : virtualCombinationPreSkuMap.entrySet()) {
                    String virtualCombinationPreCode = entry.getKey();
                    List<PrescriptionActionEventContent.SkuInfo> importVirtualCombinationPreSkus = entry.getValue();
                    List<PrescriptionActionEventContent.SkuInfo> sourceVirtualCombinationPreSkus = new ArrayList<>();
                    if (virtualCombinationPreCode.startsWith(ProductTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getMark())) {
                        // 虚拟推荐方
                        CombinationPrescriptionVirtualEntity combinationPrescriptionVirtualEntity = combinationPrescriptionVirtualService.queryVirtualCombinationBySn(virtualCombinationPreCode);
                        if (ObjectUtil.isNull(combinationPrescriptionVirtualEntity)) {
                            log.error("医生开方埋点虚拟推荐方不存在，虚拟推荐方code:{}", virtualCombinationPreCode);
                            continue;
                        }
                        // 获取虚拟推荐方的药品情况
                        String detailInfo = combinationPrescriptionVirtualEntity.getDetailInfo();
                        if (StrUtil.isEmpty(detailInfo)) {
                            // 处理空列表的情况，转化成手动添加
                            List<PrescriptionActionEventContent.SkuInfo> modifiedSkus = importVirtualCombinationPreSkus.stream()
                                    .map(skuInfo -> {
                                        skuInfo.setProductType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                                        skuInfo.setSourceCode(skuInfo.getSkuCode());
                                        return skuInfo;
                                    }).collect(Collectors.toList());
                            manuallyAddSkuList.addAll(modifiedSkus);
                            continue;
                        } else {
                            List<CombinationPrescriptionItemDTO> prescriptionItemDTOList = JSONObject.parseArray(detailInfo, CombinationPrescriptionItemDTO.class);
                            // 组装药品详情
                            sourceVirtualCombinationPreSkus = getVirtualCombinationPreSku(virtualCombinationPreCode, prescriptionItemDTOList);
                        }
                    }
                    // 虚拟推荐方sku
                    checkCombinationPre(extraInfo, manuallyAddSkuList, importVirtualCombinationPreSkus, virtualCombinationPreCode, sourceVirtualCombinationPreSkus, Boolean.TRUE);
                }
            } else {
                extraInfo.setContainVirtualRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
            }
            List<PrescriptionActionEventContent.CombinationPre> virtualCombinationPres = extraInfo.getVirtualCombinationPres();
            if (CollUtil.isNotEmpty(virtualCombinationPres)) {
                List<PrescriptionActionEventContent.CombinationPre> modifyVirtualCombinationPres = virtualCombinationPres.stream().filter(c -> ObjectUtil.equals(c.getModify(), PrescriptionEventRecordConstant.YES_MODIFY)).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(modifyVirtualCombinationPres)) {
                    extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.YES_MODIFY);
                } else {
                    extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.NO_MODIFY);
                }
            } else if (CollUtil.isEmpty(extraInfo.getVirtualCombinationPres()) && CollUtil.isNotEmpty(allVirtualCombinationPreSkuList)) {
                extraInfo.setRecommendVirtualModify(PrescriptionEventRecordConstant.YES_MODIFY);
            }
            setExtraInfoDefaultVal(extraInfo);
            JSONConfig jsonConfig = new JSONConfig();
            jsonConfig.setDateFormat("yyyy-MM-dd HH:mm:ss"); // 设置时间格式
            List<EventUser> eventUsers = buildCommonEventUser(prescriptionInstanceRelation.getDoctorId(), prescriptionInstanceRelation.getUcDoctorId(), prescriptionInstanceRelation.getUcPatientId(), adAssistantFeignClient);
            actionEventContent.setUcPatientId(prescriptionInstanceRelation.getUcPatientId());
            actionEventContent.setUcDoctorId(prescriptionInstanceRelation.getUcDoctorId());
            actionEventContent.setEventUser(JSONArray.toJSONString(eventUsers));
            String jsonStr = JSONUtil.toJsonStr(actionEventContent, jsonConfig);
            response.setEventContent(jsonStr);
            BusinessEventRecordUpdateRequest eventRecordUpdateRequest = BeanUtil.copyProperties(response, BusinessEventRecordUpdateRequest.class);
            BusinessEventRecordResponse eventRecordResponse = businessEventRecordFacadePlus.updateBusinessEventRecord(eventRecordUpdateRequest);
            if (ObjectUtil.isNull(eventRecordResponse)) {
                log.error("处方埋点数据修改失败,parentSn:{}", parentSn);
            }
            return;
        }
        List<PrescriptionActionEventContent.SkuInfo> skuInfos = new ArrayList<>();
        for (PrescriptionInstanceRelation instanceRelation : prescriptionInstanceRelations) {
            if (ObjectUtil.equal(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                List<DrHealthPrescriptionDetail> prescriptionDetails = healthPrescriptionDetailDao.findByPrescriptionId(instanceRelation.getInstanceId());
                Map<Long, SkuBaseDetailInfoResponse> skuBaseDetailInfoMap = getSkuBaseDetailInfoMapByPreDetails(prescriptionDetails, Long.valueOf(instanceRelation.getAgencyId()), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                for (DrHealthPrescriptionDetail prescriptionDetail : prescriptionDetails) {
                    PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                    skuInfo.setSkuId(prescriptionDetail.getSkuId());
                    skuInfo.setSkuCode(skuBaseDetailInfoMap.getOrDefault(prescriptionDetail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode());
                    skuInfo.setSkuName(prescriptionDetail.getSkuName());
                    skuInfo.setSkuNum(BigDecimal.valueOf(prescriptionDetail.getQuantity()));
                    skuInfo.setProductType(ProductTypeEnum.HEALTH.getCode());
                    skuInfos.add(skuInfo);
                }
            } else {
                MedicationRecom medicationRecomInfo = medicationRecomService.getMedicationRecomInfo(instanceRelation.getInstanceId());
                if (ObjectUtil.equal(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    String prescriptionSn = instanceRelation.getPrescriptionSn();
                    PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionSn);
                    PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                    skuInfo.setSkuId(Optional.ofNullable(prescriptionEntity).map(PrescriptionEntity::getId).orElse(0L));
                    skuInfo.setSkuCode(prescriptionSn);
                    skuInfo.setSkuName(Optional.ofNullable(prescriptionEntity).map(PrescriptionEntity::getPrescriptionName).orElse(StrUtil.EMPTY));
                    skuInfo.setSkuNum(BigDecimal.valueOf(medicationRecomInfo.getPostsNum()));
                    skuInfo.setProductType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
                    skuInfos.add(skuInfo);
                    continue;
                }
                List<MedicationRecomDetail> recomDetails = medicationRecomDetailService.getSpuNamesByPresIdAndType(Collections.singletonList(instanceRelation.getInstanceId()), PrescriptionConstant.PRES_ONLINE);
                if (CollUtil.isEmpty(recomDetails)) {
                    log.error("处方实例药品信息为空,instanceId:{}", instanceRelation.getInstanceId());
                    continue;
                }
                Map<Long, SkuBaseDetailInfoResponse> skuBaseDetailInfoMap = getSkuBaseDetailInfoMapByRecomDetails(recomDetails, Long.valueOf(medicationRecomInfo.getAgencyId()), medicationRecomInfo.getRecomType());
                for (MedicationRecomDetail medicationRecomDetail : recomDetails) {
                    PrescriptionActionEventContent.SkuInfo skuInfo = new PrescriptionActionEventContent.SkuInfo();
                    skuInfo.setSkuId(medicationRecomDetail.getSkuId());
                    skuInfo.setSkuCode(skuBaseDetailInfoMap.getOrDefault(medicationRecomDetail.getSkuId(), new SkuBaseDetailInfoResponse()).getSkuCode());
                    skuInfo.setSkuNum(BigDecimal.valueOf(medicationRecomDetail.getQuantity()));
                    skuInfo.setSkuName(medicationRecomDetail.getName());
                    skuInfo.setProductType(medicationRecomInfo.getRecomType());
                    skuInfos.add(skuInfo);
                }
            }
        }
        allExtraInfo.setSkuInfos(skuInfos);
        handleRecommendPre(actionEventContent);
        JSONConfig jsonConfig = new JSONConfig();
        jsonConfig.setDateFormat("yyyy-MM-dd HH:mm:ss"); // 设置时间格式
        List<EventUser> eventUsers = buildCommonEventUser(prescriptionInstanceRelation.getDoctorId(), prescriptionInstanceRelation.getUcDoctorId(), prescriptionInstanceRelation.getUcPatientId(), adAssistantFeignClient);
        actionEventContent.setUcPatientId(prescriptionInstanceRelation.getUcPatientId());
        actionEventContent.setUcDoctorId(prescriptionInstanceRelation.getUcDoctorId());
        actionEventContent.setEventUser(JSONArray.toJSONString(eventUsers));
        String jsonStr = JSONUtil.toJsonStr(actionEventContent, jsonConfig);
        response.setEventContent(jsonStr);
        BusinessEventRecordUpdateRequest eventRecordUpdateRequest = BeanUtil.copyProperties(response, BusinessEventRecordUpdateRequest.class);
        BusinessEventRecordResponse eventRecordResponse = businessEventRecordFacadePlus.updateBusinessEventRecord(eventRecordUpdateRequest);
        if (ObjectUtil.isNull(eventRecordResponse)) {
            log.error("处方埋点数据修改失败,parentSn:{}", parentSn);
        }
    }

    protected List<EventUser> buildCommonEventUser(Long doctorId, Long ucDoctorId, Long ucPatientId, IAdAssistantFeignClient adAssistantFeignClient) {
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
}
