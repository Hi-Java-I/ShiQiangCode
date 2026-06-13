package com.drstrong.health.assistant.service.eventTrace;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.response.SmsInfoResponse;
import com.drstrong.health.assistant.service.ISmsInfoService;
import com.drstrong.health.assistant.util.CustomerIdGeneratorUtil;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.enums.WorkOrderInspectionEnum;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.eventtrace.enums.*;
import com.drstrong.health.eventtrace.model.event.content.ImEventContent;
import com.drstrong.health.eventtrace.model.event.content.PhoneEventContent;
import com.drstrong.health.eventtrace.model.event.content.SmsRecordContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.imapi.domain.vo.GroupAndChatVo;
import com.drstrong.health.imapi.domain.vo.SimpleChatRecordVO;
import com.drstrong.health.message.tccc.enums.TcccDirectionEnum;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2024/11/21 9:41
 * @ClassName: WorkOrderProcessTraceEventFactory
 * @Description : 复诊提醒工单处理痕迹埋点事件工厂
 */
@Slf4j
@Configurable
public class WorkOrderProcessTraceEventFactory implements BusinessEventRecordFactory {

    private List<AdSubTaskRecord> adSubTaskRecordList;

    // 对应的行为 OperatorConstant
    private Integer behavior;

    private CureFeignPlus cureFeignPlus;

    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    private ImFeignPro imFeignPro;

    private PhoneCallFeignPlus phoneCallFeignPlus;

    private ISmsInfoService smsInfoService;

    /**
     * 这两个参数如果说是MQ发过来的，就不能直接从UserUtil去拿
     */
    private Long ucUserId;

    private Integer userRole;

    private LocalDateTime endLocalDateTime;

    // 定义医生子待办和患者子待办对应的群组类型
    List<Integer> doctorGroupTypes = Arrays.asList(ImGroupTypeEnum.DOCTOR_GROUP.getTypeCode());

    List<Integer> patientGroupTypes = Arrays.asList(ImGroupTypeEnum.PATIENT_GROUP.getTypeCode(), ImGroupTypeEnum.PATIENT_DOCTOR_GROUP.getTypeCode());

    List<String> doctorPhoneTypes = Arrays.asList(PhoneTypeEnum.CALL_TO_DOCTOR_RECORD.getPhoneTypeCode(), PhoneTypeEnum.CALL_FROM_DOCTOR_RECORD.getPhoneTypeCode(),
            PhoneTypeEnum.CALL_TO_BD_RECORD.getPhoneTypeCode(), PhoneTypeEnum.CALL_FROM_BD_RECORD.getPhoneTypeCode());

    List<String> patientPhoneTypes = Arrays.asList(PhoneTypeEnum.CALL_TO_PATIENT_RECORD.getPhoneTypeCode(), PhoneTypeEnum.CALL_FROM_PATIENT_RECORD.getPhoneTypeCode(),
            PhoneTypeEnum.CALL_TO_BD_RECORD.getPhoneTypeCode(), PhoneTypeEnum.CALL_FROM_BD_RECORD.getPhoneTypeCode());

    List<String> doctorSmsTypes = Collections.singletonList(SmsTypeEnum.SEND_TO_DOCTOR_RECORD.getSmsTypeCode());

    List<String> patientSmsTypes = Collections.singletonList(SmsTypeEnum.SEND_TO_PATIENT_RECORD.getSmsTypeCode());

    private static final LocalDateTime defaultDateTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);

    public WorkOrderProcessTraceEventFactory(List<AdSubTaskRecord> adSubTaskRecordList, Integer behavior, CureFeignPlus cureFeignPlus, WorkOrderCenterFeignPlus workOrderCenterFeignPlus, ImFeignPro imFeignPro, PhoneCallFeignPlus phoneCallFeignPlus, ISmsInfoService smsInfoService, Long ucUserId, Integer userRole, LocalDateTime endLocalDateTime) {
        this.adSubTaskRecordList = adSubTaskRecordList;
        this.behavior = behavior;
        this.cureFeignPlus = cureFeignPlus;
        this.workOrderCenterFeignPlus = workOrderCenterFeignPlus;
        this.imFeignPro = imFeignPro;
        this.phoneCallFeignPlus = phoneCallFeignPlus;
        this.smsInfoService = smsInfoService;
        this.ucUserId = ucUserId;
        this.userRole = userRole;
        this.endLocalDateTime = endLocalDateTime;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        log.info("开始处理复诊提醒工单处理痕迹埋点, adSubTaskRecordList:{}, behavior:{}, ucUserId:{}, userRole:{}", JSONObject.toJSONString(adSubTaskRecordList), behavior, ucUserId, userRole);
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = Lists.newArrayList();
        // 患者子待办：子待办ID查找到对应的诊疗记录ID，获取到诊疗详情，拿到医生ucUserId和患者ucUserId，然后sendUser就是自己的ucUserId
        // 医生子待办：不需要医患关系
        List<Long> reserveIds = adSubTaskRecordList.stream().filter(a -> ObjectUtil.notEqual(0, a.getParentTaskId()))
                .map(a -> {
            // 获取预约单信息只是为了获取医患关系，所以直接取任意一个就可以了
            List<String> list = Arrays.asList(a.getBusinessId().split(","));
            return Long.valueOf(list.get(0));
        }).collect(Collectors.toList());
        for (AdSubTaskRecord adSubTaskRecord : adSubTaskRecordList) {
            WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(adSubTaskRecord.getWorkOrderId());
            if (workOrderInfoRespDto.getDealTime().isEqual(defaultDateTime)) {
                // 说明是默认时间，不进行埋点
                log.info("当前工单的处理时间是默认时间，不进行埋点 workOrderInfoRespDto:{}", workOrderInfoRespDto);
                return businessEventRecordAddRequestList;
            }
            WorkOrderInspectionEnum workOrderInspectionEnum = null;
            CureReserveInfoResponse cureReserveInfoResponse = null;
            Long ucDoctorId = 0L;
            Long ucPatientId = 0L;
            if (Objects.equals(0L, adSubTaskRecord.getParentTaskId())) {
                // 点击医生的按钮
                if (Objects.nonNull(behavior)) {
                    workOrderInspectionEnum = WorkOrderInspectionEnum.getWorkOrderInspectionEnum(Long.valueOf(userRole), Long.valueOf(AccountTypeEnum.DOCTOR.getValue()), behavior);
                }
                // 医生子待办只需要管医生私聊即可
                ucDoctorId = Long.valueOf(adSubTaskRecord.getBusinessId());
                ucPatientId = 1L; // 防止为null导致的报错，在IM查询的时候还是正常的，电话跟短信不管(防止查出doUc和paUc一样的三方群聊数据)
            } else {
                // 点击患者的按钮
                if (Objects.nonNull(behavior)) {
                    workOrderInspectionEnum = WorkOrderInspectionEnum.getWorkOrderInspectionEnum(Long.valueOf(userRole), Long.valueOf(AccountTypeEnum.PATIENT.getValue()), behavior);
                }
                Map<Long, CureReserveInfoResponse> map = cureFeignPlus.baseDetailToMap(reserveIds);
                if (map.isEmpty()) {
                    log.info("患者子待办，查询预约单为空，未进行埋点，reserveIds:{}", reserveIds);
                    return businessEventRecordAddRequestList;
                }
                List<String> reserveIdStr = Arrays.asList(adSubTaskRecord.getBusinessId().split(","));
                cureReserveInfoResponse = map.get(Long.valueOf(reserveIdStr.get(0)));
            }
            if (Objects.nonNull(cureReserveInfoResponse)) {
                // 说明是患者子待办
                ucDoctorId = cureReserveInfoResponse.getUcDoctorId();
                ucPatientId = cureReserveInfoResponse.getUcPatientId();
            }
            // IM消息痕迹
            if (Objects.nonNull(ucDoctorId) && Objects.nonNull(ucPatientId)) {
                List<GroupAndChatVo> groupAndChatVos = imFeignPro.getImMessage(ucDoctorId, ucPatientId, ucUserId, userRole, DateUtil.convertTimeStamp(workOrderInfoRespDto.getDealTime()), endLocalDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
                List<BusinessEventRecordAddRequest> imMessageToAddRequest = convertImMessageToAddRequest(groupAndChatVos, adSubTaskRecord, workOrderInspectionEnum);
                log.info("查询IM消息痕迹结束 imMessageToAddRequest:{}", imMessageToAddRequest);
                // 虚拟电话痕迹
                List<CdrVO> phoneRecord = phoneCallFeignPlus.getPhoneCallRecord(ucDoctorId, ucPatientId, ucDoctorId, Boolean.TRUE, ucUserId, userRole, workOrderInfoRespDto.getDealTime(), endLocalDateTime);
                List<BusinessEventRecordAddRequest> phoneRecordToAddRequest = convertPhoneRecordToAddRequest(phoneRecord, adSubTaskRecord, workOrderInspectionEnum);
                log.info("查询虚拟电话痕迹结束 phoneRecordToAddRequest:{}", phoneRecordToAddRequest);
                // 短信痕迹
                List<SmsInfoResponse> smsInfoResponses = smsInfoService.getSmsInfoApi(ucUserId, userRole, ucDoctorId, ucPatientId, workOrderInfoRespDto.getDealTime(), endLocalDateTime);
                List<BusinessEventRecordAddRequest> smsRecordToAddRequest = convertSmsRecordToAddRequest(smsInfoResponses, adSubTaskRecord, workOrderInspectionEnum);
                log.info("查询短信痕迹结束 smsRecordToAddRequest:{}", smsRecordToAddRequest);
                businessEventRecordAddRequestList.addAll(imMessageToAddRequest);
                businessEventRecordAddRequestList.addAll(phoneRecordToAddRequest);
                businessEventRecordAddRequestList.addAll(smsRecordToAddRequest);
            }
        }
        log.info("处理复诊提醒工单处理痕迹埋点完毕, businessEventRecordAddRequestList:{}", JSON.toJSONString(businessEventRecordAddRequestList));
        return businessEventRecordAddRequestList;
    }

    public List<BusinessEventRecordAddRequest> convertImMessageToAddRequest(List<GroupAndChatVo> groupAndChatVos, AdSubTaskRecord adSubTaskRecord, WorkOrderInspectionEnum workOrderInspectionEnum) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();
        // 判断是医生子待办还是患者子待办，埋点埋对应的
        List<Integer> targetGroupTypes = Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)
                ? doctorGroupTypes
                : patientGroupTypes;
        groupAndChatVos.stream()
                .filter(item -> CollUtil.isNotEmpty(item.getChatRecordVOS()))
                // 过滤群聊
                .filter(group -> targetGroupTypes.contains(group.getGroupBaseInfoVO().getGroupType()))
                .forEach(group -> {
                    group.getChatRecordVOS().forEach(msg -> {
                        BusinessEventRecordAddRequest businessEventRecordAddRequest = new BusinessEventRecordAddRequest();
                        businessEventRecordAddRequest.setEventSerialNumber(CustomerIdGeneratorUtil.getId().toString());
                        businessEventRecordAddRequest.setEventCategory(EventCategoryEnum.MESSAGE.getCategory());
                        businessEventRecordAddRequest.setCorrelationId(String.valueOf(adSubTaskRecord.getWorkOrderId()));
                        businessEventRecordAddRequest.setEventType(ImGroupTypeEnum.getNameByCode(group.getGroupBaseInfoVO().getGroupType()));
                        ImEventContent imEventContent = new ImEventContent();
                        imEventContent.setGroupId(group.getGroupBaseInfoVO().getGroupId());
                        imEventContent.setGroupName(group.getGroupBaseInfoVO().getGroupName());
                        imEventContent.setMsgId(msg.getMsgId());
                        imEventContent.setMsgType(msg.getMsgType());
                        imEventContent.setMsgStatus(msg.getMsgStatus());
                        imEventContent.setFrom(msg.getFrom());
                        imEventContent.setTo(msg.getTo());
                        imEventContent.setTimestamp(msg.getTimestamp());
                        imEventContent.setRecallTimestamp(msg.getRecallTimestamp());
                        imEventContent.setBodies(msg.getBodies());
                        imEventContent.setMsgRecipients(msg.getMsgRecipients());
                        Optional.ofNullable(msg.getReaders()).ifPresent(item -> imEventContent.setReaders(item.stream().map(this::convertMsgUserInfo).collect(Collectors.toList())));
                        Optional.ofNullable(msg.getExtraReaders()).ifPresent(item -> imEventContent.setExtraReaders(item.stream().map(this::convertMsgUserInfo).collect(Collectors.toList())));
                        businessEventRecordAddRequest.setEventContent(JSON.toJSONString(imEventContent));
                        businessEventRecordAddRequest.setEventTime(DateUtil.convertTimeStamp(msg.getTimestamp()));

                        businessEventRecordAddRequest.setBusinessId(String.valueOf(adSubTaskRecord.getId()));
                        businessEventRecordAddRequest.setBusinessType(String.valueOf(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode()));
                        businessEventRecordAddRequest.setEventReason(ObjectUtil.isNotNull(workOrderInspectionEnum) ? workOrderInspectionEnum.getDetail() : "");
                        businessEventRecordAddRequest.setEventUser(ucUserId);
                        businessEventRecordAddRequest.setEventUserType(userRole);
                        businessEventRecordAddRequest.setRemarks(msg.getMsgId().toString());

                        businessEventRecordAddRequests.add(businessEventRecordAddRequest);
                    });
                });
        return businessEventRecordAddRequests;
    }

    public ImEventContent.MsgUserInfo convertMsgUserInfo(SimpleChatRecordVO.MsgReaderInfoVo msgReaderInfoVo) {
        ImEventContent.MsgUserInfo msgUserInfo = new ImEventContent.MsgUserInfo();
        msgUserInfo.setIdentityType(msgReaderInfoVo.getIdentityType());
        msgUserInfo.setUcUserId(msgReaderInfoVo.getUcUserId());
        msgUserInfo.setEmUserId(msgReaderInfoVo.getEmUserId());
        msgUserInfo.setUserName(msgReaderInfoVo.getUserName());
        msgUserInfo.setHeadUrl(msgReaderInfoVo.getHeadUrl());
        return msgUserInfo;
    }

    public List<BusinessEventRecordAddRequest> convertPhoneRecordToAddRequest(List<CdrVO> phoneRecord, AdSubTaskRecord adSubTaskRecord, WorkOrderInspectionEnum workOrderInspectionEnum) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();
        // 判断是医生子待办还是患者子待办，埋点埋对应的
        List<String> targetPhoneTypes = Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)
                ? doctorPhoneTypes
                : patientPhoneTypes;
        phoneRecord.stream()
                .filter(cdrVO -> targetPhoneTypes.contains(cdrVO.getDirection() + "" + (TcccDirectionEnum.CALL_IN.getValue().equals(cdrVO.getDirection()) ? cdrVO.getCallerType() : cdrVO.getCalleeType())))
                .forEach(cdrVO -> {
            BusinessEventRecordAddRequest businessEventRecordAddRequest = new BusinessEventRecordAddRequest();
            businessEventRecordAddRequest.setEventSerialNumber(CustomerIdGeneratorUtil.getId().toString());
            businessEventRecordAddRequest.setEventCategory(EventCategoryEnum.PHONE.getCategory());
            businessEventRecordAddRequest.setCorrelationId(String.valueOf(adSubTaskRecord.getWorkOrderId()));
            String phoneTypeCode = cdrVO.getDirection() + "" + (TcccDirectionEnum.CALL_IN.getValue().equals(cdrVO.getDirection()) ? cdrVO.getCallerType() : cdrVO.getCalleeType());
            businessEventRecordAddRequest.setEventType(PhoneTypeEnum.getPhoneTypeEnumByCallType(phoneTypeCode).getPhoneType());
            PhoneEventContent phoneEventContent = convertCdrVOToPhoneEventContent(cdrVO);
            businessEventRecordAddRequest.setEventContent(JSON.toJSONString(phoneEventContent));
            businessEventRecordAddRequest.setEventTime(cn.hutool.core.date.DateUtil.toLocalDateTime(cdrVO.getStartTime()));

            businessEventRecordAddRequest.setBusinessId(String.valueOf(adSubTaskRecord.getId()));
            businessEventRecordAddRequest.setBusinessType(String.valueOf(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode()));
            businessEventRecordAddRequest.setEventReason(ObjectUtil.isNotNull(workOrderInspectionEnum) ? workOrderInspectionEnum.getDetail() : "");
            businessEventRecordAddRequest.setEventUser(ucUserId);
            businessEventRecordAddRequest.setEventUserType(userRole);
            businessEventRecordAddRequest.setRemarks(cdrVO.getCdrId().toString());

            businessEventRecordAddRequests.add(businessEventRecordAddRequest);
        });
        return businessEventRecordAddRequests;
    }

    public PhoneEventContent convertCdrVOToPhoneEventContent(CdrVO cdrVO) {
        PhoneEventContent phoneEventContent = new PhoneEventContent();
        phoneEventContent.setCallerType(cdrVO.getCallerType());
        phoneEventContent.setCallerUcUserId(cdrVO.getCallerUcUserId());
        phoneEventContent.setCallerId(cdrVO.getCallerId());
        phoneEventContent.setCallerErpId(cdrVO.getCallerErpId());
        phoneEventContent.setCallerName(cdrVO.getCallerName());
        phoneEventContent.setCalleeType(cdrVO.getCalleeType());
        phoneEventContent.setCalleeUcUserId(cdrVO.getCalleeUcUserId());
        phoneEventContent.setCalleeId(cdrVO.getCalleeId());
        phoneEventContent.setCalleeErpId(cdrVO.getCalleeErpId());
        phoneEventContent.setCalleeName(cdrVO.getCalleeName());
        phoneEventContent.setUcDoctorId(cdrVO.getUcDoctorId());
        phoneEventContent.setDoctorId(cdrVO.getDoctorId());
        phoneEventContent.setDoctorName(cdrVO.getDoctorName());
        phoneEventContent.setTcccSessionId(cdrVO.getTcccSessionId());
        phoneEventContent.setTcccRecordId(cdrVO.getTcccRecordId());
        phoneEventContent.setEndStatus(cdrVO.getEndStatus());
        phoneEventContent.setEndStatusDesc(cdrVO.getEndStatusDesc());
        phoneEventContent.setDirection(cdrVO.getDirection());
        phoneEventContent.setStartTime(cdrVO.getStartTime());
        phoneEventContent.setAcceptTime(cdrVO.getAcceptTime());
        phoneEventContent.setEndTime(cdrVO.getEndTime());
        phoneEventContent.setDuration(cdrVO.getDuration());
        phoneEventContent.setDurationDesc(cdrVO.getDurationDesc());
        phoneEventContent.setAudioUrl(cdrVO.getAudioUrl());
        phoneEventContent.setCalleeUrl(cdrVO.getCalleeUrl());
        phoneEventContent.setTcccHungUpside(cdrVO.getTcccHungUpside());
        return phoneEventContent;
    }

    public List<BusinessEventRecordAddRequest> convertSmsRecordToAddRequest(List<SmsInfoResponse> smsInfoResponses, AdSubTaskRecord adSubTaskRecord, WorkOrderInspectionEnum workOrderInspectionEnum) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();
        // 判断是医生子待办还是患者子待办，埋点埋对应的
        List<String> targetSmsTypes = Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)
                ? doctorSmsTypes
                : patientSmsTypes;
        smsInfoResponses.stream()
                .filter(smsVo -> targetSmsTypes.contains(Objects.equals(smsVo.getReceivePersonRole(), AccountTypeEnum.DOCTOR.getValue()) ? SmsTypeEnum.SEND_TO_DOCTOR_RECORD.getSmsTypeCode() :
                        Objects.equals(smsVo.getReceivePersonRole(), AccountTypeEnum.PATIENT.getValue()) ? SmsTypeEnum.SEND_TO_PATIENT_RECORD.getSmsTypeCode() : SmsTypeEnum.UNKNOWN.getSmsTypeCode()))
                .forEach(smsVo -> {
            BusinessEventRecordAddRequest businessEventRecordAddRequest = new BusinessEventRecordAddRequest();
            businessEventRecordAddRequest.setEventSerialNumber(CustomerIdGeneratorUtil.getId().toString());
            businessEventRecordAddRequest.setEventCategory(EventCategoryEnum.SMS_MESSAGE.getCategory());
            businessEventRecordAddRequest.setCorrelationId(String.valueOf(adSubTaskRecord.getWorkOrderId()));
            businessEventRecordAddRequest.setEventType(Objects.equals(smsVo.getReceivePersonRole(), AccountTypeEnum.DOCTOR.getValue()) ? SmsTypeEnum.SEND_TO_DOCTOR_RECORD.getSmsType() :
                    Objects.equals(smsVo.getReceivePersonRole(), AccountTypeEnum.PATIENT.getValue()) ? SmsTypeEnum.SEND_TO_PATIENT_RECORD.getSmsType() : SmsTypeEnum.UNKNOWN.getSmsType());
            SmsRecordContent smsRecord = convertRemoteToEntity(smsVo);
            businessEventRecordAddRequest.setEventContent(JSON.toJSONString(smsRecord));
            businessEventRecordAddRequest.setEventTime(cn.hutool.core.date.DateUtil.toLocalDateTime(smsRecord.getSendTime()));

            businessEventRecordAddRequest.setBusinessId(String.valueOf(adSubTaskRecord.getId()));
            businessEventRecordAddRequest.setBusinessType(String.valueOf(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode()));
            businessEventRecordAddRequest.setEventReason(ObjectUtil.isNotNull(workOrderInspectionEnum) ? workOrderInspectionEnum.getDetail() : "");
            businessEventRecordAddRequest.setEventUser(ucUserId);
            businessEventRecordAddRequest.setEventUserType(userRole);
            businessEventRecordAddRequest.setRemarks(smsVo.getId().toString());

            businessEventRecordAddRequests.add(businessEventRecordAddRequest);
        });
        return businessEventRecordAddRequests;
    }

    public SmsRecordContent convertRemoteToEntity(SmsInfoResponse smsInfoResponse) {
        SmsRecordContent smsRecordContent = new SmsRecordContent();
        smsRecordContent.setId(smsInfoResponse.getId());
        smsRecordContent.setSendPerson(smsInfoResponse.getReceivePerson());
        smsRecordContent.setSendPersonId(smsInfoResponse.getReceivePersonId());
        smsRecordContent.setSendPersonRole(smsInfoResponse.getSendPersonRole());
        smsRecordContent.setReceivePerson(smsInfoResponse.getReceivePerson());
        smsRecordContent.setReceivePersonId(smsInfoResponse.getReceivePersonId());
        smsRecordContent.setDoctorUcId(smsInfoResponse.getDoctorUcId());
        smsRecordContent.setPatientUcId(smsInfoResponse.getPatientUcId());
        smsRecordContent.setReceivePersonRole(smsInfoResponse.getReceivePersonRole());
        smsRecordContent.setSendTime(smsInfoResponse.getSendTime());
        smsRecordContent.setSendStatus(smsInfoResponse.getSendStatus());
        smsRecordContent.setCallbackStatus(smsInfoResponse.getCallbackStatus());
        smsRecordContent.setReadStatus(smsInfoResponse.getReadStatus());
        smsRecordContent.setSendTypeSnapshot(smsInfoResponse.getSendTypeSnapshot());
        smsRecordContent.setMainRelatedWorkOrder(smsInfoResponse.getMainRelatedWorkOrder());
        smsRecordContent.setRelatedWorkOrder(smsInfoResponse.getReachStatusDesc());
        smsRecordContent.setSmsInfo(smsInfoResponse.getSmsInfo());
        return smsRecordContent;
    }
}
