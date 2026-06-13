package com.drstrong.health.assistant.service.eventTrace;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.entity.AdSubTaskRecordLog;
import com.drstrong.health.assistant.entity.WorkOrderQualityProof;
import com.drstrong.health.assistant.enums.SubWorkOrderEventTypeEnum;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.FinanceFeignPlus;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.response.WorkOrderQualityProofVO;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordLogResponse;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQualityInspectionResponse;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.WorkOrderQualityProofService;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.mq.CalculateTriggerMsg;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.vo.QualityInspectionRequireVO;
import com.drstrong.health.common.vo.WorkOrderQualityFinishRuleVO;
import com.drstrong.health.common.vo.im.WorkOrderGroupVO;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.SubWorkOrderTraceEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.finance.model.response.calculate.BusinessCalculateConfigResponse;
import com.drstrong.health.finance.model.response.calculate.BusinessCalculateDetailResponse;
import com.drstrong.health.finance.model.response.calculate.ConditionResult;
import com.drstrong.health.imapi.domain.dto.BatchQueryGroupDTO;
import com.drstrong.health.imapi.domain.dto.WorkOrderGroupInfoDTO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.drstrong.health.assistant.service.impl.WorkOrderServiceImpl.*;

/**
 * @Author Zan
 * @Create 2024/11/28 17:31
 * @ClassName: SubWorkOrderTraceEventFactory
 * @Description : 工单子待办埋点事件工厂
 */
@Slf4j
@Configurable
public class SubWorkOrderTraceEventFactory implements BusinessEventRecordFactory {

    /**
     * 子工单事件类型（手动完成/自动完成/失效）
     */
    private SubWorkOrderEventTypeEnum subWorkOrderEventTypeEnum;

    /**
     * 子待办List
     */
    private List<AdSubTaskRecord> adSubTaskRecordList;

    /**
     * 子待办日志List（可能为空）
     * 只有手动完成没有日志
     */
    private List<AdSubTaskRecordLog> adSubTaskRecordLogList;

    /**
     * 行为（0已知晓，1修改复诊日期，2无法联系，3已复诊）
     * 只有手动完成才有
     */
    private Integer behavior;

    private FinanceFeignPlus financeFeignPlus;

    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    private WorkOrderQualityProofService workOrderQualityProofService;

    private CureFeignPlus cureFeignPlus;

    private ImFeignPro imFeignPro;

    private ImRemotePlus imRemotePlus;

    private Long loginUcUserId;

    private Integer userRole;

    // 定义中文关键字到英文关键字的映射
    private static final Map<String, String> QUALITY_INSPECTION = new HashMap<>();

    private static final LocalDateTime defaultDateTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);

    static {
        QUALITY_INSPECTION.put("医生", "Doctor");
        QUALITY_INSPECTION.put("BD", "Bd");
        QUALITY_INSPECTION.put("患者", "Patient");
    }

    public SubWorkOrderTraceEventFactory(SubWorkOrderEventTypeEnum subWorkOrderEventTypeEnum, List<AdSubTaskRecord> adSubTaskRecordList, List<AdSubTaskRecordLog> adSubTaskRecordLogList, Integer behavior, FinanceFeignPlus financeFeignPlus, WorkOrderCenterFeignPlus workOrderCenterFeignPlus, WorkOrderQualityProofService workOrderQualityProofService, CureFeignPlus cureFeignPlus,  ImFeignPro imFeignPro, ImRemotePlus imRemotePlus, Long loginUcUserId, Integer userRole) {
        this.subWorkOrderEventTypeEnum = subWorkOrderEventTypeEnum;
        this.adSubTaskRecordList = adSubTaskRecordList;
        this.adSubTaskRecordLogList = adSubTaskRecordLogList;
        this.behavior = behavior;
        this.financeFeignPlus = financeFeignPlus;
        this.workOrderCenterFeignPlus = workOrderCenterFeignPlus;
        this.workOrderQualityProofService = workOrderQualityProofService;
        this.cureFeignPlus = cureFeignPlus;
        this.imFeignPro = imFeignPro;
        this.imRemotePlus = imRemotePlus;
        this.loginUcUserId = loginUcUserId;
        this.userRole = userRole;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        log.info("开始处理复诊提醒工单——子工单处理痕迹埋点, subWorkOrderEventTypeEnum:{}, adSubTaskRecordList:{}, adSubTaskRecordLogList:{}, behavior:{}",
                subWorkOrderEventTypeEnum, JSONObject.toJSONString(adSubTaskRecordList), JSONObject.toJSONString(adSubTaskRecordLogList), behavior);
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = Lists.newArrayList();
        if (CollectionUtil.isEmpty(adSubTaskRecordList)) {
            log.error("复诊提醒工单——子工单处理痕迹埋点——子待办为空，未进行埋点~~~~");
            return businessEventRecordAddRequestList;
        }
        // 转换一下子待办，按照<工单ID, List<子待办>>
        Map<Long, List<AdSubTaskRecord>> adSubTaskRecordMap = adSubTaskRecordList.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
        List<Long> reserveIds = adSubTaskRecordList.stream().filter(a -> ObjectUtil.notEqual(0, a.getParentTaskId()))
                .map(a -> {
                    // 获取预约单信息只是为了获取医患关系，所以直接取任意一个就可以了
                    List<String> list = Arrays.asList(a.getBusinessId().split(","));
                    return Long.valueOf(list.get(0));
                }).collect(Collectors.toList());
        // 查询预约单
        Map<Long, CureReserveInfoResponse> map = cureFeignPlus.baseDetailToMap(reserveIds);
        // 转换一下日志，按照<子待办ID, List<子待办日志>>
        Map<Long, List<AdSubTaskRecordLog>> adSubTaskRecordLogMap = Collections.emptyMap();
        if (CollectionUtil.isNotEmpty(adSubTaskRecordLogList)) {
            adSubTaskRecordLogMap = adSubTaskRecordLogList.stream().collect(Collectors.groupingBy(AdSubTaskRecordLog::getTaskRecordId));
        }
        for (AdSubTaskRecord adSubTaskRecord : adSubTaskRecordList) { // 正常情况下是一个(手动完成)
            BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
            SubWorkOrderTraceEventContent subWorkOrderTraceEventContent = new SubWorkOrderTraceEventContent();
            Long adSubTaskRecordId = adSubTaskRecord.getId();
            Long workOrderId = adSubTaskRecord.getWorkOrderId();
            // 查找对应的父工单信息
            WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
            if (workOrderInfoRespDto.getDealTime().isEqual(defaultDateTime)) {
                // 说明是默认时间，不进行埋点
                log.info("当前工单的处理时间是默认时间，不进行埋点 workOrderInfoRespDto:{}", workOrderInfoRespDto);
                return businessEventRecordAddRequestList;
            }
            subWorkOrderTraceEventContent.setWorkOrderInfoRespDto(workOrderInfoRespDto);
            subWorkOrderTraceEventContent.setAdSubTaskRecordList(BeanUtil.copyToList(adSubTaskRecordMap.get(workOrderId), AdSubTaskRecordResponse.class));
            subWorkOrderTraceEventContent.setAdSubTaskRecordLogList(adSubTaskRecordLogMap.isEmpty() ? Lists.newArrayList() : BeanUtil.copyToList(adSubTaskRecordLogMap.get(adSubTaskRecordId), AdSubTaskRecordLogResponse.class));
            // 查找质检结果
            WorkOrderInspectionEnum workOrderInspectionEnum = null;
            Long ucUserId = 0L;
            CureReserveInfoResponse cureReserveInfoResponse;
            WorkOrderGroupVO workOrderGroupVO = new WorkOrderGroupVO();
            if (Objects.equals(0L, adSubTaskRecord.getParentTaskId())) {
                // 点击医生的按钮
                if (Objects.nonNull(behavior)) {
                    workOrderInspectionEnum = WorkOrderInspectionEnum.getWorkOrderInspectionEnum(Long.valueOf(userRole), Long.valueOf(AccountTypeEnum.DOCTOR.getValue()), behavior);
                }
                ucUserId = Long.valueOf(adSubTaskRecord.getBusinessId());
                // 医生子待办，只需要医生私聊
                String doctorDaGroupId = imRemotePlus.getDoctorDaGroupId(ucUserId);
                workOrderGroupVO.setAssistantDoctorGroupId(doctorDaGroupId);
            } else {
                // 点击患者的按钮
                if (Objects.nonNull(behavior)) {
                    workOrderInspectionEnum = WorkOrderInspectionEnum.getWorkOrderInspectionEnum(Long.valueOf(userRole), Long.valueOf(AccountTypeEnum.PATIENT.getValue()), behavior);
                }
                List<String> reserveIdStr = Arrays.asList(adSubTaskRecord.getBusinessId().split(","));
                cureReserveInfoResponse = map.get(Long.valueOf(reserveIdStr.get(0)));
                if (Objects.nonNull(cureReserveInfoResponse)) {
                    ucUserId = cureReserveInfoResponse.getUcPatientId();
                    // 患者子待办，三方群+私聊群
                    List<BatchQueryGroupDTO> list = new ArrayList<>();
                    list.add(new BatchQueryGroupDTO(cureReserveInfoResponse.getUcDoctorId(), cureReserveInfoResponse.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()));
                    list.add(new BatchQueryGroupDTO(cureReserveInfoResponse.getUcDoctorId(), cureReserveInfoResponse.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()));
                    List<WorkOrderGroupInfoDTO> workOrderGroupInfoDTOS = imFeignPro.batchQueryWorkOrderGroupInfos(list);
                    if (CollectionUtil.isNotEmpty(workOrderGroupInfoDTOS)) {
                        workOrderGroupInfoDTOS.forEach(workOrderGroupInfoDTO -> {
                            if (Objects.nonNull(workOrderGroupInfoDTO.getGroupId())) {
                                workOrderGroupVO.setDoctorPatientGroupId(workOrderGroupInfoDTO.getGroupId());
                            }
                            if (Objects.nonNull(workOrderGroupInfoDTO.getAssistantPatientGroupId())) {
                                workOrderGroupVO.setAssistantPatientGroupId(workOrderGroupInfoDTO.getAssistantPatientGroupId());
                            }
                            if (Objects.nonNull(workOrderGroupInfoDTO.getDoctorDaGroupId())) {
                                workOrderGroupVO.setAssistantDoctorGroupId(workOrderGroupInfoDTO.getDoctorDaGroupId());
                            }
                        });
                    }
                }
            }
            // 通过对应的工单ID和子待办ID和行为
            WorkOrderSubTaskQualityInspectionResponse qualityInspectionResponse = new WorkOrderSubTaskQualityInspectionResponse();
            List<ConditionResult> trigger = Collections.emptyList();
            if (Objects.nonNull(behavior) && Objects.nonNull(workOrderInspectionEnum)) {
                // 保存一下行为
                request.setRemarks(String.valueOf(workOrderInspectionEnum.getValue()));
                WorkOrderQualityProof workOrderQualityProof = workOrderQualityProofService.getQualityProof(workOrderId, adSubTaskRecordId, workOrderInspectionEnum.getValue());
                WorkOrderQualityProofVO workOrderQualityProofVO = BeanUtil.copyProperties(workOrderQualityProof, WorkOrderQualityProofVO.class);
                qualityInspectionResponse.setWorkOrderQualityProofVO(workOrderQualityProofVO);
                // 还需要获取质检痕迹/触达的信息
                // 质检规则，通过 code 和 condition 查找对应的质检策略(诊疗记录策略不用管)
                if (ObjectUtil.notEqual(0L, ucUserId)) {
                    CalculateTriggerMsg calculateTriggerMsg = buildCalculateTriggerMsg(workOrderId, adSubTaskRecordId, loginUcUserId, ucUserId, workOrderInspectionEnum, userRole, workOrderGroupVO, workOrderInfoRespDto);
                    trigger = financeFeignPlus.trigger(calculateTriggerMsg);
                }
            }
            List<QualityInspectionRequireVO> qualityInspectionRequireList = new ArrayList<>();
            List<QualityInspectionRequireVO> qualityInspectionSupplementRequirementList = new ArrayList<>();
            // 创建一个Map，用于存储BD/医生/患者任意触达的总数
            Map<String, Integer> anyTraceOrReachMap = new HashMap<>();
            if (CollectionUtil.isNotEmpty(trigger)) {
                ConditionResult conditionResult = trigger.get(0);
                List<BusinessCalculateDetailResponse> businessCalculateDetailResponseList = conditionResult.getDetailList();
                businessCalculateDetailResponseList.forEach(response -> {
                    ConditionResult result = JSON.parseObject(response.getCalculateDetail(), ConditionResult.class);
                    if (Objects.isNull(result)) {
                        log.error("复诊提醒工单——子工单处理痕迹埋点——解析计算详情error, response:{}", JSON.toJSONString(response));
                        return;
                    }
                    // 判断是否需要补充诊疗记录
                    if (Objects.equals(response.getCalculateCondition(), ReConsultationInspectionStrategyEnum.NEED_MEDICINE_RECORD.getStrategySqlName())) {
                        qualityInspectionResponse.setHasNeedMedicalRecords(Boolean.TRUE);
                    }
                    // 分情况（有父的当作总的集合，那就通过父的去查规则）
                    // 查询配置表
                    BusinessCalculateConfigResponse parentCalculateConfigResponse = financeFeignPlus.queryParentCalculateConfig(response.getCalculateCondition(), response.getCalculateType());
                    // 判断他的parentId是否等于0，等于0说明是顶级父类，那就用自己的去查，如果不是，那就是子级父类，那就需要用子级父类去查
                    List<WorkOrderQualityFinishRuleVO> workOrderQualityFinishRuleVOList;
                    String calculateConditionCode = parentCalculateConfigResponse.getCalculateConditionCode();
                    if (ObjectUtil.equals(parentCalculateConfigResponse.getParentCalculateId(), 0L)) {
                        // 没有父的，那就自己去查
                        workOrderQualityFinishRuleVOList = financeFeignPlus.getWorkOrderQualityFinishRuleList(result.getCalculateTypeCode(), response.getCalculateCondition());
                    } else {
                        workOrderQualityFinishRuleVOList = financeFeignPlus.getWorkOrderQualityFinishRuleList(calculateConditionCode, parentCalculateConfigResponse.getCalculateCondition());
                    }
                    if (CollectionUtil.isNotEmpty(workOrderQualityFinishRuleVOList)) {
                        workOrderQualityFinishRuleVOList.forEach(workOrderQualityFinishRuleVO -> {
                            // 这个还需要匹配一下，BD匹配BD的，健管匹配健管的（workOrderQualityFinishRuleVO.getFinishRuleDetail() 和 businessCalculateDetail.getCalculateCondition()）
                            if (isRecordMatching(workOrderQualityFinishRuleVO.getFinishRuleDetail(), response.getCalculateCondition())) {
                                // 质检规则，通过 code 和 condition 查找对应的质检策略(诊疗记录策略不用管)
                                QualityInspectionRequireVO requireVO = new QualityInspectionRequireVO();
                                requireVO.setCalculateConfigId(workOrderQualityFinishRuleVO.getId());
                                requireVO.setCalculateRuleType(ReConsultationInspectionStrategyEnum.getQualityRuleByStrategy(workOrderQualityFinishRuleVO.getFinishRuleName()).getCode());
                                requireVO.setCalculateRuleDetail(workOrderQualityFinishRuleVO.getFinishRuleDetail()); // 这里埋点不能进行拼接
                                requireVO.setCalculateRuleCount(workOrderQualityFinishRuleVO.getFinishRuleLimit());
                                requireVO.setCalculateFinishCount(result.getNumericalResult().intValue());
                                requireVO.setHasInspectionFinish(result.getLogicalResult());
                                anyTraceOrReachMap.put(getAnyTraceOrReachKey(requireVO),
                                        requireVO.getCalculateFinishCount() + anyTraceOrReachMap.getOrDefault(getAnyTraceOrReachKey(requireVO), 0));
                                // 如果是补充诊疗记录，就放到额外要求里面取
                                if (Objects.equals(response.getCalculateCondition(), ReConsultationInspectionStrategyEnum.NEED_MEDICINE_RECORD.getStrategySqlName())) {
                                    qualityInspectionSupplementRequirementList.add(requireVO);
                                } else {
                                    qualityInspectionRequireList.add(requireVO);
                                }
                            }
                        });
                    }
                });
            }
            qualityInspectionResponse.setRequireList(filterDistinctRequireList(qualityInspectionRequireList, anyTraceOrReachMap));
            qualityInspectionResponse.setSupplementRequirementList(filterDistinctRequireList(qualityInspectionSupplementRequirementList, anyTraceOrReachMap));
            subWorkOrderTraceEventContent.setSubTaskQualityInspection(qualityInspectionResponse);

            request.setEventCategory(EventCategoryEnum.SUB_WORK_ORDER.getCategory());
            request.setBusinessId(String.valueOf(adSubTaskRecordId));
            request.setCorrelationId(String.valueOf(workOrderId));
            // 都是复诊提醒工单
            request.setBusinessType(String.valueOf(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode()));
            request.setEventType(subWorkOrderEventTypeEnum.getCode());
            request.setEventReason(subWorkOrderEventTypeEnum.getValue());
            // 禁用循环引用检测（防止直接被简化为$s）
            request.setEventContent(JSON.toJSONString(subWorkOrderTraceEventContent, SerializerFeature.DisableCircularReferenceDetect));
            request.setEventUser(loginUcUserId);
            request.setEventUserType(userRole);
            request.setEventTime(LocalDateTime.now());

            businessEventRecordAddRequestList.add(request);
        }
        log.info("处理复诊提醒工单——子工单处理痕迹埋点完毕, businessEventRecordAddRequestList:{}", JSON.toJSONString(businessEventRecordAddRequestList));
        return businessEventRecordAddRequestList;
    }
}
