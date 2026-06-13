package com.drstrong.health.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import cn.strong.process.common.constant.type.PscPlatformTypeEnum;
import cn.strong.process.common.request.PscPlatformServicedRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.ImMsgConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.AddChatSummaryLogMqMsg;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.api.ImGroupApi;
import com.drstrong.health.im.config.ImMsgSettingConfig;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.dto.MassGroupNewDTO;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.im.domain.mongo.GroupMember;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.remote.DoctorAssistantRemotePlus;
import com.drstrong.health.im.remote.DoctorCenterRemotePlus;
import com.drstrong.health.im.remote.MessageRemotePlus;
import com.drstrong.health.im.remote.UserRemoteApiPlus;
import com.drstrong.health.im.service.IChatSummaryLogService;
import com.drstrong.health.im.service.IChatSummaryService;
import com.drstrong.health.im.service.IGroupService;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.IChatSummaryMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.dto.ChatSummaryPushDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.drstrong.health.imapi.domain.model.GuideResultChatSummary;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.message.tccc.response.CrdCallerVo;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class ChatSummaryServiceImpl implements IChatSummaryService {

    @Resource
    private IGroupService groupService;

    @Resource
    private ImGroupMongoService groupMongoService;

    @Resource
    private IChatRecordMongoService chatRecordMongoService;

    @Resource
    private IChatSummaryMongoService chatSummaryMongoService;

    @Resource
    private IChatSummaryLogService chatSummaryLogService;

    @Resource
    private ImGroupMongoService imGroupMongoService;

    @Resource
    private IMessageService iMessageService;

    @Resource
    private ImGroupApi imGroupApi;

    @Resource
    private MessageRemotePlus messageRemotePlus;

    @Resource
    private DoctorCenterRemotePlus doctorCenterRemotePlus;

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Resource
    private UserRemoteApiPlus userRemoteApiPlus;

    @Resource
    private ImMsgSettingConfig imMsgSettingConfig;

    @Value("${url.default.daHeadUrl}")
    private String defaultDaHeadUrl;

    @Value("${ai.chat.summary.card.title:AI生成小结}")
    private String aiChatSummaryCardTitle;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createChatSummary(CreateChatSummaryVO createDTO) {
        ChatSummary chatSummary = new ChatSummary();
        BeanUtil.copyProperties(createDTO, chatSummary);
        List<ChatRecord> records = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(createDTO.getMsgIdList()) && Objects.nonNull(createDTO.getGroupId())) {
            records.addAll(chatRecordMongoService.listByMsgIds(
                    createDTO.getMsgIdList(),
                    Arrays.asList(MsgTypeEnum.COMMON.getBusinessType(), MsgTypeEnum.TXT.getBusinessType(), MsgTypeEnum.IMG.getBusinessType(), MsgTypeEnum.AUDIO.getBusinessType(), MsgTypeEnum.VIDEO.getBusinessType()),
                    createDTO.getGroupId()));
        }
        chatSummary.setMsgIdList(records.stream().map(ChatRecord::getMsgId).collect(Collectors.toList()));
        chatSummary.setRecordIdList(records.stream().map(ChatRecord::get_id).collect(Collectors.toList()));
        chatSummary.setPushGroupId(new ArrayList<>());
        chatSummary.setPushStatus(0);
        chatSummary.setDeleteFlag(false);
        chatSummary.setType(Objects.nonNull(createDTO.getType()) ? createDTO.getType() : ChatSummary.DEFAULT_TYPE);
        if (CollectionUtils.isEmpty(createDTO.getWorkOrderIds())) {
            relationWorkOrder(chatSummary, createDTO.getGroupId());
        } else if (CollectionUtil.isNotEmpty(createDTO.getWorkOrderIds()) && Objects.nonNull(createDTO.getType()) && createDTO.getType() == 1) {
            chatSummary.setWorkOrderIds(createDTO.getWorkOrderIds());
        }
        chatSummaryMongoService.save(chatSummary);
        if (Objects.nonNull(createDTO.getType())) {
            // 推送消息
            ChatSummaryPushDTO chatSummaryPushDTO = new ChatSummaryPushDTO();
            chatSummaryPushDTO.setChatSummaryId(chatSummary.get_id());
            chatSummaryPushDTO.setContents(chatSummary.getContents());

            Integer type = createDTO.getType();
            String groupId = createDTO.getGroupId();

            if (ObjectUtil.equals(ChatSummaryTypeEnum.GUIDE_RESULT_TYPE.getCode(), type)) {
                doPushChatSummary(null, MsgTypeEnum.PUSH_GUIDE_CHAT_SUMMARY.getBusinessType(),
                        null, ImAdminEnum.AI_ASSISTANT_ADMIN.getValue(), chatSummaryPushDTO, groupId);

            } else if (ObjectUtil.equals(ChatSummaryTypeEnum.AI_GUIDE_CONSULT.getCode(), type)) {
                pushDirectedChatSummary(MsgTypeEnum.PUSH_CHAT_SUMMARY.getBusinessType(),
                        chatSummaryPushDTO, groupId);

            } else if (new ArrayList<>(Arrays.asList(
                    ChatSummaryTypeEnum.PRESCRIPTION_WAIT_BUY.getCode(),
                    ChatSummaryTypeEnum.CHAT_FOLLOWUP_TASK.getCode(),
                    ChatSummaryTypeEnum.CHAT_FOLLOWUP_REMIND.getCode(),
                    ChatSummaryTypeEnum.CHAT_PATIENT_PRIVATE.getCode(),
                    ChatSummaryTypeEnum.CHAT_FOLLOWUP_DATE_DISAGREE.getCode(),
                    ChatSummaryTypeEnum.CHAT_SUPPLEMENT_MEDICAL.getCode()
            )).contains(type)) {
                chatSummaryPushDTO.setCardTitle(aiChatSummaryCardTitle);
                chatSummaryPushDTO.setBusinessType(type);
                doPushChatSummary(null, MsgTypeEnum.PUSH_CHAT_SUMMARY.getBusinessType(),
                        null, ImAdminEnum.AI_ASSISTANT.getValue(), chatSummaryPushDTO, groupId);
            }
        }

        //沟通小结保存日志
        saveChatSummaryLog(chatSummary.get_id(), createDTO);
        try {
            chatSummaryLogService.sendHealthSummarySaveLog(chatSummary);
            synchronizeData(createDTO, chatSummary);
        } catch (Exception e) {
            log.error("添加沟通小结保存日志时异常:{}", chatSummary, e);
        }
        return chatSummary.get_id();
    }

    @Override
    public void updateChatSummaryImage(UpdateChatSummaryImageVO updateChatSummaryImageVO) {
        ChatSummary chatSummary = chatSummaryMongoService.getById(updateChatSummaryImageVO.getChatSummaryId());
        if (Objects.isNull(chatSummary) || Objects.isNull(chatSummary.getType()) || chatSummary.getType() != 1) {
            return;
        }
        chatSummaryMongoService.updateChatSummaryImage(chatSummary, updateChatSummaryImageVO.getImageList());
        //沟通小结保存日志
        AddChatSummaryLogMqMsg addChatSummaryLogMqMsg = new AddChatSummaryLogMqMsg();
        addChatSummaryLogMqMsg.setChatSummaryId(chatSummary.get_id());
        addChatSummaryLogMqMsg.setContents("修改了导诊结果图片");
        addChatSummaryLogMqMsg.setCreateByIdentityType(UserUtil.getRole());
        addChatSummaryLogMqMsg.setCreateBy(UserUtil.getUserId());
        addChatSummaryLogMqMsg.setCreatedAt(DateUtil.current());
        addChatSummaryLogMqMsg.setFirstUpdate(Boolean.FALSE);
        chatSummaryLogService.saveChatSummaryLog(addChatSummaryLogMqMsg);
    }

    @Override
    public void updateWorkOrderIds(ChatSummaryUpdateVO chatSummaryUpdateVO) {
        ChatSummary chatSummary = chatSummaryMongoService.getById(chatSummaryUpdateVO.getChatSummaryId());
        if (Objects.isNull(chatSummary)) {
            return;
        }
        chatSummaryMongoService.updateWorkOrderIds(chatSummaryUpdateVO.getChatSummaryId(), chatSummaryUpdateVO.getWorkOrderIds());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void pushAiGuideConsultChatSummary(CreateChatSummaryVO createDTO) {
        ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(createDTO.getUcDoctorId(), String.valueOf(createDTO.getUcPatientId()), Constant.GROUP_TYPE.DOCTOR_TO_PATIENT);
        if (Objects.isNull(group)) {
            log.warn("三方群聊不存在 UcDoctorId:{} UcPatientId:{}", createDTO.getUcDoctorId(), createDTO.getUcPatientId());
            throw new BusinessException("三方群聊不存在");
        }
        createDTO.setGroupId(group.getGroupId());
        this.createChatSummary(createDTO);
    }

    private void synchronizeData(CreateChatSummaryVO createDTO, ChatSummary chatSummary){
        // 2 根据 私聊 id 的 医生ucID 及 ownerID （患者ID）
        ImGroup imGroupInfo = imGroupMongoService.getGroupInfo(createDTO.getGroupId());
        Map<Long, GroupMember> memberMap = imGroupInfo.getGroupMembers().stream().collect(Collectors.toMap(GroupMember::getUserId, o -> o, (k1, k2) -> k1));
        PscPlatformServicedRequest platformServicedRequest = new PscPlatformServicedRequest();
        platformServicedRequest.setBusinessId(chatSummary.get_id());
        platformServicedRequest.setServiceObjectId(0L);
        platformServicedRequest.setServiceObjectUserId(imGroupInfo.getOwner());
        platformServicedRequest.setServiceObject(2);
        platformServicedRequest.setServiceType(PscPlatformTypeEnum.ACCOMPANY_DIAGNOSIS.getCode());
        String serviceBy = "";
        if (AccountTypeEnum.ASSISTANT.getValue().equals(chatSummary.getChangeByIdentityType()) || AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(chatSummary.getChangeByIdentityType())) {
            serviceBy = AccountTypeEnum.isAssistant(UserUtil.getRole()) ? "BD-" : "健管-" + Optional.ofNullable(memberMap.get(UserUtil.getUserId())).map(GroupMember::getUsername).orElse(StrUtil.EMPTY);
        } else {
            serviceBy = AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getDescription();
        }
        platformServicedRequest.setServiceBy(serviceBy);
        platformServicedRequest.setServiceById(0L);
        platformServicedRequest.setServiceByUserId(chatSummary.getChangeBy());
        platformServicedRequest.setServiceTime(LocalDateTimeUtil.now());
        platformServicedRequest.setServiceSummary(createDTO.getContents());
        platformServicedRequest.setDoctorUserId(Long.valueOf(imGroupInfo.getGroupBusinessId()));
        platformServicedRequest.setUserId(chatSummary.getChangeBy());
        doctorCenterRemotePlus.add(platformServicedRequest);
    }

    @Override
    public void pushChatSummary(String chatSummaryId, String doctorPatientGroupId, Long workOrderId, String doctorAssistantName, Integer userType, Long ucId) {
        // 1 根据 chatSummaryId 小结查询对应的 私聊id
        ChatSummary chatSummary = chatSummaryMongoService.getById(chatSummaryId);
        if (Objects.nonNull(workOrderId)) {
            List<Long> workOrderIds = Optional.ofNullable(chatSummary.getWorkOrderIds()).orElse(Lists.newArrayList()).stream().collect(Collectors.toList());
            workOrderIds.add(workOrderId);
            chatSummaryMongoService.updateWorkOrderIds(chatSummaryId, workOrderIds);
        }
        if (chatSummary == null) {
            log.warn("沟通小结不存在 chatSummaryId:{}", chatSummaryId);
            throw new BusinessException("沟通小结不存在");
        }
        if (Objects.nonNull(chatSummary.getType()) && chatSummary.getType() == 1 && StrUtil.isEmpty(doctorPatientGroupId)) {
            throw new BusinessException("AI小结需传入三方群聊ID");
        }
        if (Objects.nonNull(chatSummary.getType()) && chatSummary.getType() == 1 && StrUtil.isNotEmpty(doctorPatientGroupId)) {
            ChatSummaryPushDTO chatSummaryPushDTO = new ChatSummaryPushDTO();
            chatSummaryPushDTO.setChatSummaryId(chatSummary.get_id());
            chatSummaryPushDTO.setContents(chatSummary.getContents());
            // 4 推送消息
            doPushChatSummary(userType, MsgTypeEnum.PUSH_AI_CHAT_SUMMARY.getBusinessType(), ucId.toString(), null, chatSummaryPushDTO, doctorPatientGroupId);
            // 5 修改转发状态
            chatSummaryMongoService.updatePushStatus(chatSummaryId, 1, Collections.singletonList(doctorPatientGroupId));
            return;
        }
        // 2 根据 私聊 id 的 医生ucID 及 ownerID （患者ID）
        ImGroup imGroupInfo = imGroupMongoService.getGroupInfo(chatSummary.getGroupId());
        // 3 构建卡片消息信息
        ChatSummaryPushDTO chatSummaryPushDTO = new ChatSummaryPushDTO();
        chatSummaryPushDTO.setChatSummaryId(chatSummary.get_id());
        chatSummaryPushDTO.setContents(chatSummary.getContents());
        // 4 获取医患群
        ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(Long.valueOf(imGroupInfo.getGroupBusinessId()), String.valueOf(imGroupInfo.getOwner()), 0);
        if (group == null) {
            throw new BusinessException("获取医患群失败");
        }
        // 校验用户是否存在群内
        List<String> idList = group.getGroupMembers().stream().filter(i -> !i.getDeleteFlag()).map(groupMember -> UserUtil.getEmUserId(groupMember.getUserId(), UserTypeEnum.getByValue(groupMember.getIdentityType()))).collect(Collectors.toList());
        if (group.getGroupId() != null) {
            idList.add(UserUtil.getEmUserId(group.getOwnerInfo().getUserId(), UserTypeEnum.getByValue(imGroupInfo.getOwnerInfo().getIdentityType())));
        }
        if (!idList.contains(UserUtil.getEmUserId(UserUtil.getUserId(), UserTypeEnum.getByValue(UserUtil.getIdentityType())))) {
            if (UserUtil.getIdentityType().equals(UserTypeEnum.DOCTOR_ASSISTANT.getValue())) {
                addDoctorAssistant(group.getGroupId(), doctorAssistantName);
            } else {
                throw new BusinessException("无法发送，您已不在三方会话中");
            }
        }
        // 4 推送消息
        doPushChatSummary(userType, MsgTypeEnum.PUSH_CHAT_SUMMARY.getBusinessType(), ucId.toString(), null, chatSummaryPushDTO, group.getGroupId());
        // 5 修改转发状态
        chatSummaryMongoService.updatePushStatus(chatSummaryId, 1, Collections.singletonList(group.getGroupId()));
    }

    private void addDoctorAssistant(String groupId,String doctorAssistantName){
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
        groupMemberDTO.setGroupId(groupId);
        groupMemberDTO.setIdentityType(UserUtil.getIdentityType());
        groupMemberDTO.setUserId(UserUtil.getUserId());
        groupMemberDTO.setUsername(doctorAssistantName);
        groupMemberDTO.setHeadUrl(defaultDaHeadUrl);
        imGroupApi.addGroupMember(groupMemberDTO);
    }

    public void doPushChatSummary(Integer userType, Integer msgType, String ucId, String emFromUserId, ChatSummaryPushDTO pushDTO, String groupId) {
        //发送im卡片消息
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(msgType);
        messageDTO.setFromType(Objects.nonNull(userType) ? UserTypeEnum.getByValue(userType) : null);
        messageDTO.setFrom(ucId);
        messageDTO.setTo(groupId);
        Map<String, Object> dataMap = BeanUtil.beanToMap(pushDTO, new HashMap<>(), CopyOptions.create().setIgnoreNullValue(true));
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        dataMap.putAll(settingBodyMap);
        messageDTO.setData(dataMap);
        messageDTO.setExtension(buildSettingExtMap());
        CommonResponse<MsgVO> commonResponse = iMessageService.sendCustomMessageAndExt(messageDTO, emFromUserId);
        if (!commonResponse.isSuccess()) {
            log.error("推送沟通小结失败 CustomMessageDTO:{} , commonResponse:{}", messageDTO, commonResponse);
            throw new BusinessException("推送沟通小结失败");
        }
        log.info("推送沟通小结 CustomMessageDTO：{} , CommonResponse:{}", messageDTO, commonResponse);
    }

    public void pushDirectedChatSummary(Integer msgType, ChatSummaryPushDTO pushDTO, String groupId) {
        //发送im卡片消息
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setFrom(ImAdminEnum.AI_ASSISTANT.getValue());
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setMsgType(msgType);
        Map<String, Object> dataMap = BeanUtil.beanToMap(pushDTO, new HashMap<>(), CopyOptions.create().setIgnoreNullValue(true));
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        dataMap.putAll(settingBodyMap);
        directedMessageDTO.setData(dataMap);
        directedMessageDTO.setUsers(getGroupDoctorMember(groupId));
        CommonResponse<MsgVO> commonResponse = iMessageService.sendDirectedMessage(directedMessageDTO);
        if (!commonResponse.isSuccess()) {
            log.error("推送沟通小结失败 CustomMessageDTO:{} , commonResponse:{}", directedMessageDTO, commonResponse);
            throw new BusinessException("推送沟通小结失败");
        }
        log.info("推送沟通小结 CustomMessageDTO：{} , CommonResponse:{}", directedMessageDTO, commonResponse);
    }

    public List<String> getGroupDoctorMember(String groupId) {
        CommonResponse<GroupMemberVO> response = groupService.getGroupMembers(groupId);
        GroupMemberVO groupMembers = response.getData();
        if (Objects.isNull(groupMembers)) {
            throw new BusinessException("获取群成员异常");
        }
        GroupMemberInfoVO doctorInfo = groupMembers.getOwnerInfo();
        return Collections.singletonList(doctorInfo.getUserId());
    }

    /**
     * 为了客户端展示
     */
    public Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                org.apache.commons.lang3.tuple.Pair.of(ImMsgConstant.BODY_VISIBLE_SETTING, imMsgSettingConfig.getPushChatSummaryMsgVisibleSetting()),
                org.apache.commons.lang3.tuple.Pair.of(ImMsgConstant.BODY_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getPushChatSummaryMsgRedDotReminderSetting())
        );
    }

    /**
     * 构建额外配置（为了入库）
     */
    public Map<String, Object> buildSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put(ImMsgConstant.EXT_VISIBLE_SETTING, imMsgSettingConfig.getPushChatSummaryMsgVisibleSetting());
        extMap.put(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getPushChatSummaryMsgRedDotReminderSetting());
        extMap.put("em_ignore_notification", Boolean.TRUE);
        return extMap;
    }

    @Override
    public ChatSummaryInfoVO getChatSummary(String chatSummaryId) {
        ChatSummaryInfoVO chatSummaryInfoVO = new ChatSummaryInfoVO();
        // 1 根据 chatSummaryId 小结查询对应的 私聊id
        ChatSummary chatSummary = chatSummaryMongoService.getById(chatSummaryId);
        if (chatSummary == null){
            log.warn("沟通小结不存在 chatSummaryId:{}",chatSummaryId);
            throw new BusinessException("沟通小结不存在");
        }
        BeanUtil.copyProperties(chatSummary, chatSummaryInfoVO);
        chatSummaryInfoVO.setChatSummaryId(chatSummary.get_id());
        // 2 根据 私聊 id 的 医生ucID 及 ownerID （患者ID） 目前小结只有私聊和三方群聊两种类型
        ImGroup imGroupInfo = imGroupMongoService.getGroupInfo(chatSummary.getGroupId());
        if (Constant.GROUP_TYPE.DOCTOR_TO_PATIENT == imGroupInfo.getGroupType()) {
            chatSummaryInfoVO.setUcDoctorId(imGroupInfo.getOwner());
            chatSummaryInfoVO.setUcPatientId(Long.valueOf(imGroupInfo.getGroupBusinessId()));
        } else {
            chatSummaryInfoVO.setUcDoctorId(Long.valueOf(imGroupInfo.getGroupBusinessId()));
            chatSummaryInfoVO.setUcPatientId(imGroupInfo.getOwner());
        }
        // 3 获取聊天记录
        if (!CollectionUtils.isEmpty(chatSummary.getMsgIdList())){
            List<ChatRecord> chatRecords = chatRecordMongoService.listByMsgIds(chatSummary.getMsgIdList());
            // 4 获取最早的聊天及最晚的聊天记录
            Optional<ChatRecord> max = chatRecords.stream().max(Comparator.comparingLong(ChatRecord::getTimestamp));
            Optional<ChatRecord> min = chatRecords.stream().min(Comparator.comparingLong(ChatRecord::getTimestamp));
            min.ifPresent(chatRecordDTO -> chatSummaryInfoVO.setChatRecordStartTime(new Date(chatRecordDTO.getTimestamp())));
            max.ifPresent(chatRecordDTO -> chatSummaryInfoVO.setChatRecordEndTime(new Date(chatRecordDTO.getTimestamp())));
        }
        // 4 获取通话记录
        if(chatSummary.getCdrId() != null) {
            CrdCallerVo summaryCdr = messageRemotePlus.getSummaryCdr(chatSummary.getCdrId());
            chatSummaryInfoVO.setCallerName(summaryCdr.getCallerName());
            chatSummaryInfoVO.setTcccStartTime(summaryCdr.getTcccStartTime());
            chatSummaryInfoVO.setCdrId(chatSummary.getCdrId());
        }

        // 5.添加人、添加时间得是最新修改的人信息
        if (!ObjectUtil.hasNull(chatSummary.getChangeByIdentityType(), chatSummary.getChangeAt(), chatSummary.getChangeBy())) {
            chatSummaryInfoVO.setCreateByIdentityType(chatSummary.getChangeByIdentityType());
            chatSummaryInfoVO.setCreatedAt(new Date(chatSummary.getChangeAt()));
            chatSummaryInfoVO.setCreateBy(chatSummary.getChangeBy());
        }

        return chatSummaryInfoVO;
    }

    @Override
    public List<ChatRecordDTO> getChatRecord(String chatSummaryId) {
        // 1 根据 chatSummaryId 小结查询对应的 私聊id
        ChatSummary chatSummary = chatSummaryMongoService.getById(chatSummaryId);
        if (chatSummary == null) {
            log.warn("沟通小结不存在 chatSummaryId:{}",chatSummaryId);
            throw new BusinessException("沟通小结不存在");
        }
        // 2 根据 私聊 id 的 医生ucID 及 ownerID （患者ID）
        ImGroup imGroupInfo = imGroupMongoService.getGroupInfo(chatSummary.getGroupId());
        if (imGroupInfo == null){
            log.error("群组不存在groupId:{}",chatSummary.getGroupId());
            return new ArrayList<>();
        }
        if (CollectionUtils.isEmpty(chatSummary.getMsgIdList())) {
            return new ArrayList<>();
        }
        List<ChatRecord> chatRecords = chatRecordMongoService.listByMsgIds(chatSummary.getMsgIdList());
        return getChatRecordDTOS(imGroupInfo, chatRecords);
    }


    @Override
    public List<ChatRecordDTO>  getChatRecordDTOByMsgId(List<Long> msgList, String groupId){
        // 根据 私聊 id 的 医生ucID 及 ownerID （患者ID）
        ImGroup imGroupInfo = imGroupMongoService.getGroupInfo(groupId);
        if (imGroupInfo == null){
            log.error("群组不存在groupId:{}",groupId);
            return new ArrayList<>();
        }
        List<ChatRecord> chatRecords = chatRecordMongoService.listByMsgIds(msgList);
        return getChatRecordDTOS(imGroupInfo, chatRecords);

    }

    private List<ChatRecordDTO> getChatRecordDTOS(ImGroup imGroupInfo, List<ChatRecord> chatRecords) {
        List<ChatRecordDTO> chatRecordDTOS = chatRecordTurnDTO(chatRecords);
        List<GroupMember> groupMembers = new ArrayList<>(imGroupInfo.getGroupMembers());
        groupMembers.add(imGroupInfo.getOwnerInfo());
        Map<String, String> nameMap = groupMembers.stream().collect(Collectors.toMap(groupMember -> UserUtil.getEmUserId(groupMember.getUserId(), UserTypeEnum.getByValue(groupMember.getIdentityType()) ), i-> Optional.ofNullable(i.getUsername()).orElse(""), (v1, v2) -> v1) );

        Map<String, String> headUrlMap = groupMembers.stream().collect(Collectors.toMap(groupMember -> UserUtil.getEmUserId(groupMember.getUserId(), UserTypeEnum.getByValue(groupMember.getIdentityType()) ), i-> Optional.ofNullable(i.getHeadUrl()).orElse(""), (v1, v2) -> v1) );

        chatRecordDTOS = chatRecordDTOS.stream().peek(i -> {
            i.setHeadUrl(headUrlMap.get(i.getFrom()));
            i.setUsername(nameMap.get(i.getFrom()));
        }).collect(Collectors.toList());
        return chatRecordDTOS;
    }

    @Override
    public ChatSummary getById(String chatSummaryId){
        ChatSummary chatSummary = chatSummaryMongoService.getById(chatSummaryId);
        return chatSummary;
    }

    private String getUpdateLogMsg(ChatSummary chatSummary, ChatSummaryUpdateVO updateDTO) {
        GuideResultChatSummary beforeChatSummary = JSON.parseObject(chatSummary.getContents(), GuideResultChatSummary.class);
        GuideResultChatSummary afterChatSummary = JSON.parseObject(updateDTO.getContents(), GuideResultChatSummary.class);
        StringBuilder str = new StringBuilder("修改了");
        if (ObjectUtil.notEqual(beforeChatSummary.getAddressInfo(), afterChatSummary.getAddressInfo())) {
            str.append("现居住地、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getCurrentMedicalHistory(), afterChatSummary.getCurrentMedicalHistory())) {
            str.append("现病史、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getAntecedentHistory(), afterChatSummary.getAntecedentHistory())) {
            str.append("既往史、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getAllergyHistory(), afterChatSummary.getAllergyHistory())) {
            str.append("过敏史、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getMedicalHistory(), afterChatSummary.getMedicalHistory())) {
            str.append("就诊情况、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getIntentionMedicalHospital(), afterChatSummary.getIntentionMedicalHospital())) {
            str.append("意向就诊医院、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getIntentionMedicalDepartment(), afterChatSummary.getIntentionMedicalDepartment())) {
            str.append("意向就诊科室、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getIntentionMedicalDoctor(), afterChatSummary.getIntentionMedicalDoctor())) {
            str.append("意向就诊医生、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getRequiredDrugs(), afterChatSummary.getRequiredDrugs())) {
            str.append("所需药品、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getSleepQuality(), afterChatSummary.getSleepQuality())) {
            str.append("睡眠质量、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getStoolCondition(), afterChatSummary.getStoolCondition())) {
            str.append("大便情况、");
        }
        if (ObjectUtil.notEqual(beforeChatSummary.getRecommendDepartment(), afterChatSummary.getRecommendDepartment())) {
            str.append("推荐就诊科室、");
        }
        if (ObjectUtil.notEqual(String.join(StrUtil.COMMA, beforeChatSummary.getImageList()), String.join(StrUtil.COMMA, afterChatSummary.getImageList()))) {
            str.append("图片信息、");
        }
        return str.toString();
    }

    @Override
    public void updateChatSummary(ChatSummaryUpdateVO updateDTO, String groupId) {
        String newContents = updateDTO.getContents();
        // 根据哪些修改，做日志
        // 规则：只做了内容的修改，那么最后展示修改后的内容，如果修改了聊天记录/通话记录，就展示“聊天记录”/“通话记录”，如果三个都统一提交了，就生成3条，因此要判断三次
        ChatSummary chatSummary = this.getById(updateDTO.getChatSummaryId());
        // 更新要在查询后面（修改小结里面的内容）
        chatSummaryMongoService.updateContents(updateDTO, groupId);
        if (!ObjectUtil.equals(chatSummary.getContents(), updateDTO.getContents())) {
            // todo 需要修改聊天记录的展示内容
            chatRecordMongoService.updateSummaryContentInHistory(updateDTO.getChatSummaryId(), updateDTO.getContents(), updateDTO.getGroupId());
            // 内容不一致，做了修改，添加日志
            if (Objects.nonNull(chatSummary.getType()) && chatSummary.getType() == 1) {
                updateDTO.setContents(getUpdateLogMsg(chatSummary, updateDTO));
            }
            chatSummaryLogService.sendChatSummaryLog(updateDTO);
        }
        List<ChatRecord> records = chatRecordMongoService.listByMsgIds(
                updateDTO.getMsgIdList(),
                Arrays.asList(MsgTypeEnum.COMMON.getBusinessType(), MsgTypeEnum.TXT.getBusinessType(), MsgTypeEnum.IMG.getBusinessType(), MsgTypeEnum.AUDIO.getBusinessType(), MsgTypeEnum.VIDEO.getBusinessType()),
                groupId);
        if (!ObjectUtil.equals(chatSummary.getRecordIdList(), records.stream().map(ChatRecord::get_id).collect(Collectors.toList()))
                && !ObjectUtil.equals(chatSummary.getMsgIdList(), records.stream().map(ChatRecord::getMsgId).collect(Collectors.toList()))) {
            // 聊天记录不一致，添加日志
            updateDTO.setContents("聊天记录");
            chatSummaryLogService.sendChatSummaryLog(updateDTO);
        }
        if (!ObjectUtil.equals(chatSummary.getCdrId(), updateDTO.getCdrId())) {
            updateDTO.setContents("通话记录");
            chatSummaryLogService.sendChatSummaryLog(updateDTO);
        }
        //沟通小结编辑日志
        try {
            updateDTO.setContents(newContents);
            chatSummaryLogService.sendHealthSummaryUpdateLog(updateDTO, groupId);
        } catch (Exception e) {
            log.error("编辑沟通小结保存日志时异常:{}", updateDTO, e);
        }
    }

    @Override
    public PageResult<ChatSummaryInfoVO> pageChatSummary(int pageSize, int currPage){
        PageResult<ChatSummary> chatSummaries = chatSummaryMongoService.page(pageSize,currPage);
        List<ChatSummaryInfoVO> chatSummaryInfoVOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(chatSummaries.getList())){
            return new PageResult<>(chatSummaryInfoVOS,0, chatSummaries.getPageSize(), chatSummaries.getCurrPage());
        }
        // 获取对应群聊信息
        List<String> groupIdList = chatSummaries.getList().stream().map(ChatSummary::getGroupId).collect(Collectors.toList());
        List<ImGroup> groups = groupMongoService.getGroupByGroupIdList(groupIdList);
        Map<String,ImGroup> privateGroups = groups.stream().filter(i->i.getGroupType() == 2).collect(Collectors.toMap(k->k.getGroupId(),v->v));
        chatSummaries.getList().forEach(chatSummary -> {
            ChatSummaryInfoVO chatSummaryInfoVO = new ChatSummaryInfoVO();
            BeanUtil.copyProperties(chatSummary,chatSummaryInfoVO,"msgIdList");
            chatSummaryInfoVO.setCreatedAt(new Date(chatSummary.getCreatedAt()));
            chatSummaryInfoVO.setChatSummaryId(chatSummary.get_id());
            ImGroup imGroup  = privateGroups.get(chatSummary.getGroupId());
            if (imGroup!=null){
                chatSummaryInfoVO.setUcDoctorId(Long.valueOf(imGroup.getGroupBusinessId()));
                chatSummaryInfoVO.setUcPatientId(imGroup.getOwner());
            }
            chatSummaryInfoVOS.add(chatSummaryInfoVO);
        });
        return new PageResult<>(chatSummaryInfoVOS, chatSummaries.getTotalCount(), chatSummaries.getPageSize(), chatSummaries.getCurrPage());
    }

    @Override
    public PageResult<ChatSummaryInfoVO> pageChatSummaryWithParam(int pageSize, int currPage, Long ucDoctorId, Long ucPatientId) {
        // 获取医患的私聊群信息
        List<String> groupIds = new ArrayList<>();
        Map<String, Long> groupBusinessIdMap = new HashMap<>();
        if(Objects.nonNull(ucDoctorId)){
            //医患私聊群
            ImGroup group = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(ucPatientId, String.valueOf(ucDoctorId), Constant.GROUP_TYPE.PATIENT_TO_DA);
            if(Objects.nonNull(group)){
                groupIds.add(group.getGroupId());
                groupBusinessIdMap.put(group.getGroupId(), Long.valueOf(group.getGroupBusinessId()));
            }
        } else {
            //患者所有私聊群
            List<MassGroupNewDTO> groups = groupService.batchGetPrivateGroupByOwnerId(Arrays.asList(ucPatientId));
            if (!CollectionUtils.isEmpty(groups)) {
                groupIds = groups.stream().map(MassGroupNewDTO::getGroupId).collect(Collectors.toList());
                groupBusinessIdMap = groups.stream().collect(Collectors.toMap(MassGroupNewDTO::getGroupId, g -> g.getUcDoctorId()));
            }
            //患者所有导诊群
            List<MassGroupNewDTO> patientGuideGroups = imGroupMongoService.batchGetPatientGuideByOwnerId(Arrays.asList(ucPatientId));
            if (!CollectionUtils.isEmpty(patientGuideGroups)) {
                groupIds.addAll(patientGuideGroups.stream().map(MassGroupNewDTO::getGroupId).collect(Collectors.toList()));
                groupBusinessIdMap.putAll(groups.stream().collect(Collectors.toMap(MassGroupNewDTO::getGroupId, g -> g.getUcDoctorId())));
            }
        }
        Ensure.that(groupIds).isNotEmpty().orThrowBusinessException("该患者不存在私聊群id");
        PageResult<ChatSummary> chatSummaries = chatSummaryMongoService.page(pageSize, currPage, groupIds);
        List<ChatSummaryInfoVO> chatSummaryInfoVOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(chatSummaries.getList())){
            return new PageResult<>(chatSummaryInfoVOS,0, chatSummaries.getPageSize(), chatSummaries.getCurrPage());
        }
        Map<String, Long> finalGroupBusinessIdMap = groupBusinessIdMap;
        chatSummaries.getList().forEach(chatSummary -> {
            ChatSummaryInfoVO chatSummaryInfoVO = new ChatSummaryInfoVO();
            BeanUtil.copyProperties(chatSummary,chatSummaryInfoVO,"msgIdList");
            chatSummaryInfoVO.setCreatedAt(new Date(chatSummary.getCreatedAt()));
            chatSummaryInfoVO.setChatSummaryId(chatSummary.get_id());
            chatSummaryInfoVO.setUcDoctorId(finalGroupBusinessIdMap.get(chatSummary.getGroupId()));
            chatSummaryInfoVO.setUcPatientId(ucPatientId);
            // 添加人、添加时间得是最新修改的人信息
            if (!ObjectUtil.hasNull(chatSummary.getChangeByIdentityType(), chatSummary.getChangeAt(), chatSummary.getChangeBy())) {
                chatSummaryInfoVO.setCreateByIdentityType(chatSummary.getChangeByIdentityType());
                chatSummaryInfoVO.setCreatedAt(new Date(chatSummary.getChangeAt()));
                chatSummaryInfoVO.setCreateBy(chatSummary.getChangeBy());
            }
            if (Objects.nonNull(chatSummaryInfoVO.getType()) && chatSummaryInfoVO.getType() == 1) {
                //ai导诊结果
                chatSummaryInfoVO.setGuideResultChatSummary(JSONObject.parseObject(chatSummaryInfoVO.getContents(), GuideResultChatSummary.class));
            }
            chatSummaryInfoVOS.add(chatSummaryInfoVO);
        });
        return new PageResult<>(chatSummaryInfoVOS, chatSummaries.getTotalCount(), chatSummaries.getPageSize(), chatSummaries.getCurrPage());
    }

    @Override
    public List<ChatSummaryInfoVO> getChatSummaryByWorkOrderId(Long workOrderId) {
        List<ChatSummary> chatSummarys = chatSummaryMongoService.getChatSummaryByWorkOrderId(workOrderId);
        return BeanUtil.copyToList(chatSummarys, ChatSummaryInfoVO.class);
    }

    /**
     * 转DTO
     * @param chatRecords
     * @return {@link List< ChatRecordDTO>}
     */
    public static List<ChatRecordDTO> chatRecordTurnDTO(List<ChatRecord> chatRecords){
        List<ChatRecordDTO> recordVOS = new ArrayList<>();
        if (CollectionUtils.isEmpty(chatRecords)) {
            return recordVOS;
        }
        for (ChatRecord record : chatRecords) {
            ChatRecordDTO vo = BeanMapper.map(record, ChatRecordDTO.class);
            Map<String, Object> map = record.getPayload().getBodies().get(0);
            vo.setMsgId(record.getMsgId())
                    .setChatType(record.getChat_type())
                    .setExt(record.getPayload().getExt())
                    .setBodies(map);

            // 处理自定义的消息   将"customExts"中的字段往外面提一层（因为种种原因导致）
            if (map.keySet().contains("customExts")) {
                Map<String, Object> exts = (Map<String, Object>) map.get("customExts");
                map.putAll(exts);
                map.remove("customExts");
            }
            recordVOS.add(vo);
        }
        recordVOS.sort(Comparator.comparing(ChatRecordDTO::getMsgId));
        return recordVOS;
    }

    private void relationWorkOrder(ChatSummary chatSummary, String groupId) {
        try {
            ImGroup imGroupInfo = imGroupMongoService.getGroupInfo(groupId);
            if (ObjectUtil.isNull(imGroupInfo)) {
                log.error("聊天小结关联工单群组不存在,groupId:{}", groupId);
                return;
            }
            Long ucUserId = UserUtil.getUserId();
            Integer role = UserUtil.getRole();
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            if (ObjectUtil.notEqual(AccountTypeEnum.ASSISTANT.getValue(), role)) {
                log.info("非bd私聊小结不处理埋点，ucUserId:{},role:{}", ucUserId, role);
                return;
            }
            req.setTypes(Stream.of(WorkOrderType.BD_REPLY.getCode(), WorkOrderType.AGENT.getCode()).collect(Collectors.toSet()));
            BsUserInfoVO bsUserInfoVO = userRemoteApiPlus.selectBdByUcUserId(ucUserId);
            String erpId = Optional.ofNullable(bsUserInfoVO).map(BsUserInfoVO::getErpId).orElse(StrUtil.EMPTY);
            if (StrUtil.isEmpty(erpId)) {
                log.error("保存聊天小结医助erpId不存在，role:{}, ucUserId:{}", role, ucUserId);
                return;
            }
            Map<String, Long> letaoUserIdMap = userRemoteApiPlus.mapUserIdsByStaffList(Collections.singletonList(erpId));

            Long ucDoctorId = 0L;
            Long ucPatientId = 0L;
            if (ObjectUtil.equals(imGroupInfo.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
                ucPatientId = imGroupInfo.getOwner();
                ucDoctorId = Long.valueOf(imGroupInfo.getGroupBusinessId());
            }
            req.setUcPatientId(ucPatientId);
            req.setUcDoctorId(ucDoctorId);
            req.setStates(Stream.of(WorkOrderStateTypeEnum.PENDING.getCode(), WorkOrderStateTypeEnum.DOING.getCode()).collect(Collectors.toSet()));
            req.setBelongUserId(letaoUserIdMap.get(erpId));
            List<WorkOrderInfoResp> workOrderInfoResp = doctorAssistantRemotePlus.queryWorkOrderList(req);
            if (CollUtil.isEmpty(workOrderInfoResp)) {
                chatSummary.setRelationWorkOrder(CommonConstant.CHAT_SUMMARY_NOT_RELATION_WORK_ORDER);
            } else {
                chatSummary.setRelationWorkOrder(CommonConstant.CHAT_SUMMARY_RELATION_WORK_ORDER);
                chatSummary.setWorkOrderIds(workOrderInfoResp.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList()));
            }
        } catch (Exception e) {
            log.error("聊天小结关联工单异常", e);
        }
    }

    private void saveChatSummaryLog(String chatSummaryId, CreateChatSummaryVO createDTO) {
        AddChatSummaryLogMqMsg addChatSummaryLogMqMsg = new AddChatSummaryLogMqMsg();
        addChatSummaryLogMqMsg.setChatSummaryId(chatSummaryId);
        if (Objects.nonNull(createDTO) && Objects.nonNull(createDTO.getType()) && createDTO.getType() == 1) {
            addChatSummaryLogMqMsg.setContents("智能医助添加了导诊结果");
        } else {
            addChatSummaryLogMqMsg.setContents(createDTO.getContents());
        }
        addChatSummaryLogMqMsg.setCreateByIdentityType(createDTO.getCreateByIdentityType());
        addChatSummaryLogMqMsg.setCreateBy(createDTO.getCreateBy());
        addChatSummaryLogMqMsg.setCreatedAt(DateUtil.current());
        addChatSummaryLogMqMsg.setFirstUpdate(Boolean.TRUE);
        chatSummaryLogService.saveChatSummaryLog(addChatSummaryLogMqMsg);
    }
}
