package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.drstrong.health.assistant.dto.DoctorAssistantAndDoctorPatientRelationDealDTO;
import com.drstrong.health.assistant.enums.ShiftStatusEnum;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.EventTraceFeignPlus;
import com.drstrong.health.assistant.feign.pro.LeTaoOrgCenterFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.service.IDaDoctorPatientRelationService;
import com.drstrong.health.assistant.service.IPatientWorkOrderService;
import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.enums.PrescriptionEfficientStatusEnum;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.response.doctorassistant.AssistantPatientIfCreateResponse;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @ClassName PatientWorkOrderServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2024/9/3 15:20
 */
@Service
@Slf4j
public class PatientWorkOrderServiceImpl implements IPatientWorkOrderService {

    @Autowired
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;
    @Autowired
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;
    @Autowired
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;
    @Autowired
    private IDaDoctorPatientRelationService daDoctorPatientRelationService;
    @Autowired
    private EventTraceFeignPlus eventTraceFeignPlus;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Value("${doctor.assistant.patient.hasWorkOrder.minutes:2}")
    private Long expireMinutes;

    @Value("${doctor.assistant.patient.sendMsgLockKey.seconds:5}")
    private Long sendMsgLockSeconds;

    @Override
    public AssistantPatientIfCreateResponse checkIfCreatePrivateChatRightNow(Long ucPatientId, Long ucDoctorId) {
        AssistantPatientIfCreateResponse assistantResponse = new AssistantPatientIfCreateResponse();
        assistantResponse.setIfCreateFlag(Boolean.FALSE);
        String sendMsgLockKey = RedisKeyGenerator.genPrivateChatPatientSendMsgLockKey(ucPatientId, ucDoctorId);
        String hasCreateRedisKey = RedisKeyGenerator.genPrivateChatPatientHasCreateMsgKey(ucPatientId, ucDoctorId);
        String hasWorkOrderRedisKey = RedisKeyGenerator.genPrivateChatPatientHasWorkOrderMsgKey(ucPatientId, ucDoctorId);

        //分布式锁
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(sendMsgLockKey, sendMsgLockKey, sendMsgLockSeconds, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("患者私聊工单-重复发送信息ucPatientId：{} ucDoctorId：{}", ucPatientId, ucDoctorId);
            return assistantResponse;
        }


        try {
            //当前有私聊的健管工单。完成工单时创建、创建工单时删除，最开始也是空
            String hasCreateRedisValue = redisTemplate.opsForValue().get(hasCreateRedisKey);
            if (StringUtils.isEmpty(hasCreateRedisValue)) {
                log.info("患者私聊工单-当前有私聊的健管工单ucPatientId：{} ucDoctorId：{} hasCreateRedisKey:{}", ucPatientId, ucDoctorId, hasCreateRedisKey);
                return assistantResponse;
            }

            //是否有工单缓存
            String hasWorkOrderRedisValue = redisTemplate.opsForValue().get(hasWorkOrderRedisKey);
            if (StringUtils.isNotEmpty(hasWorkOrderRedisValue)) {
                log.info("患者私聊工单-该患者有待分配、待处理、处理中的工单ucPatientId：{} ucDoctorId：{} hasWorkOrderRedisKey:{} hasWorkOrderRedisValue:{}",
                        ucPatientId, ucDoctorId, hasWorkOrderRedisKey, hasWorkOrderRedisValue);
                return assistantResponse;
            }

            //1.该患者是否有待分配、待处理、处理中的工单
            QueryWorkOrderListReq queryHandleReq = new QueryWorkOrderListReq();
            queryHandleReq.setLimit(1);
            queryHandleReq.setType(WorkOrderType.DA_FOLLOW.getCode());
            queryHandleReq.setStates(Stream.of(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(), WorkOrderStateTypeEnum.PENDING.getCode(), WorkOrderStateTypeEnum.DOING.getCode()).collect(Collectors.toSet()));
            queryHandleReq.setUcDoctorId(ucDoctorId);
            queryHandleReq.setUcPatientId(ucPatientId);
            List<WorkOrderInfoResp> workOrderHandleList = workOrderCenterFeignPlus.queryWorkOrderList(queryHandleReq);
            if (CollectionUtils.isNotEmpty(workOrderHandleList)) {
                log.info("患者私聊工单-该患者存在待分配、待处理、处理中的工单ucPatientId：{} ucDoctorId：{} workOrderHandleList：{}", ucPatientId, ucDoctorId, workOrderHandleList);
                redisTemplate.opsForValue().setIfAbsent(hasWorkOrderRedisKey, String.valueOf(workOrderHandleList.get(0).getId()), expireMinutes, TimeUnit.MINUTES);
                return assistantResponse;
            }

            //2.是否是今天第二次创建
            QueryWorkOrderListReq queryReq = new QueryWorkOrderListReq();
            queryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
            queryReq.setBusinessType(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
            queryReq.setCreatedOnFrom(LocalDateTimeUtil.beginOfDay(LocalDateTime.now()));
            queryReq.setUcDoctorId(ucDoctorId);
            queryReq.setUcPatientId(ucPatientId);
            LinkedHashMap<String, SortedPageRequest.Direction> sortMap = new LinkedHashMap<>();
            sortMap.put("id", SortedPageRequest.Direction.DESC);
            queryReq.setSortMap(sortMap);
            List<WorkOrderInfoResp> workOrderInfoResps = workOrderCenterFeignPlus.queryWorkOrderList(queryReq);
            if (CollectionUtils.isEmpty(workOrderInfoResps)) {
                log.info("患者私聊工单-当日未创建过私聊工单ucPatientId：{} ucDoctorId：{}", ucPatientId, ucDoctorId);
                return assistantResponse;
            }

            //3.上个私聊工单是否有工单痕迹
            List<Long> workIdList = workOrderInfoResps.stream().map(WorkOrderInfoResp::getId).distinct().collect(Collectors.toList());
            List<String> workOrderIdStrList = workIdList.stream().map(String::valueOf).collect(Collectors.toList());
            List<String> eventCategorys = new ArrayList<>();
            eventCategorys.add(EventCategoryEnum.MESSAGE.getCategory());
            eventCategorys.add(EventCategoryEnum.PHONE.getCategory());
            BusinessEventRecordListRequest request = new BusinessEventRecordListRequest();
            request.setBusinessIds(workOrderIdStrList);
            request.setEventCategorys(eventCategorys);
            List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(request);
            if (CollectionUtils.isEmpty(businessEventRecordList)) {
                log.info("患者私聊工单-不存在工作痕迹ucPatientId：{} ucDoctorId：{} businessEventRecordList：{} workOrderHandleList：{}", ucPatientId, ucDoctorId, businessEventRecordList, workOrderHandleList);
                return assistantResponse;
            }
            List<BusinessEventRecordResponse> imList = businessEventRecordList.stream().filter(i -> Objects.equals(i.getEventCategory(), EventCategoryEnum.MESSAGE.getCategory())).collect(Collectors.toList());
            List<BusinessEventRecordResponse> phoneList = businessEventRecordList.stream().filter(i -> Objects.equals(i.getEventCategory(), EventCategoryEnum.PHONE.getCategory())).collect(Collectors.toList());
            log.info("患者私聊工单-查询工单工作痕迹imList：{} phoneList：{}", imList, phoneList);
            if (CollectionUtils.isEmpty(imList) && CollectionUtils.isEmpty(phoneList)) {
                log.info("患者私聊工单-上个私聊工单是否有工单痕迹和所属人 ucPatientId：{} ucDoctorId：{}", ucPatientId, ucDoctorId);
                return assistantResponse;
            }

            //4.获取痕迹最近的一条
            BusinessEventRecordResponse maxIdRecord = getMaxIdRecord(imList, phoneList);
            log.info("患者私聊工单-获取痕迹最近的一条maxIdRecord:{}", maxIdRecord);
            assistantResponse.setIfCreateFlag(Boolean.TRUE);
            if (Objects.nonNull(maxIdRecord) && Objects.nonNull(maxIdRecord.getBusinessId())) {
                assistantResponse.setWorkOrderId(Long.valueOf(maxIdRecord.getBusinessId()));
            }
            return assistantResponse;
        } catch (Exception e) {
            log.error("患者私聊工单-查询是否可创建信息失败", e);
            return assistantResponse;
        }
    }

    @Override
    public void patientCheckAndAddRelation(PatientAddRelationDTO patientAddRelationDTO) {
        //1.判定是否关联发放健管
        if (Objects.isNull(patientAddRelationDTO)
                || Objects.isNull(patientAddRelationDTO.getUcDoctorId())
                || Objects.isNull(patientAddRelationDTO.getUcPatientId())
                || Objects.isNull(patientAddRelationDTO.getWorkOrderId())) {
            return;
        }
        WorkOrderInfoRespDto workOrderInfo = workOrderCenterFeignPlus.queryWorkOrderById(patientAddRelationDTO.getWorkOrderId());
        if (Objects.isNull(workOrderInfo)) {
            log.info("患者私聊工单-判定是否关联发放健管是否存在私聊工单ucPatientId：{} ucDoctorId：{}", patientAddRelationDTO.getUcPatientId(), patientAddRelationDTO.getUcDoctorId());
            return;
        }
        //2.查询上一个完成私聊工单的健管是否坐班
        HealthExtraInfo info = JSON.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (Objects.isNull(info) || Objects.isNull(info.getErpSn())) {
            log.info("患者私聊工单-查询上一个完成私聊工单，没有完成的健管workOrderInfo：{}", workOrderInfo);
            return;
        }
        //3.如果不坐班随机分配
        String erpSn = info.getErpSn();
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFeignPlus.selectByErpId(erpSn);
        if (Objects.isNull(daDoctorAssistantVO) || !Objects.equals(daDoctorAssistantVO.getShiftStatus(), ShiftStatusEnum.ON_DUTY.getValue())) {
            log.info("患者私聊工单-查询上一个健管不处于坐班daDoctorAssistantVO：{} workOrderInfo：{} erpSn：{}", daDoctorAssistantVO, workOrderInfo, erpSn);
            return;
        }
        //4.如果坐班则关联da_doctor_patient_relation数据
        DoctorAssistantAndDoctorPatientRelationDealDTO dto = new DoctorAssistantAndDoctorPatientRelationDealDTO();
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(erpSn);
        dto.setDoctorAssistantUcUserId(daDoctorAssistantVO.getUcUserId());
        dto.setDoctorAssistantLetaoUserId(letaoUserId);
        dto.setUcDoctorId(patientAddRelationDTO.getUcDoctorId());
        dto.setUcPatientId(patientAddRelationDTO.getUcPatientId());
        daDoctorPatientRelationService.checkAndAddRelation(dto);
    }

    private BusinessEventRecordResponse getMaxIdRecord(List<BusinessEventRecordResponse> imList, List<BusinessEventRecordResponse> phoneList) {
        // 找到 imList 中 id 最大的元素
        Optional<BusinessEventRecordResponse> maxImRecord = imList.stream()
                .max(Comparator.comparing(BusinessEventRecordResponse::getId));

        // 找到 phoneList 中 id 最大的元素
        Optional<BusinessEventRecordResponse> maxPhoneRecord = phoneList.stream()
                .max(Comparator.comparing(BusinessEventRecordResponse::getId));

        // 根据 Optional 的情况进行比较，返回最大值
        if (maxImRecord.isPresent() && maxPhoneRecord.isPresent()) {
            // 如果两个列表都有记录，返回 id 较大的那一个
            return maxImRecord.get().getId() > maxPhoneRecord.get().getId() ? maxImRecord.get() : maxPhoneRecord.get();
        } else if (maxImRecord.isPresent()) {
            // 如果只有 imList 有记录
            return maxImRecord.get();
        } else if (maxPhoneRecord.isPresent()) {
            // 如果只有 phoneList 有记录
            return maxPhoneRecord.get();
        } else {
            // 如果两个列表都为空，返回 null 或者根据需要返回一个默认值
            return null;
        }
    }
}
