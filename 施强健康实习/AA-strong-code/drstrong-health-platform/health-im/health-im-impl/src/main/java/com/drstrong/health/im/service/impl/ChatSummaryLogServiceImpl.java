package com.drstrong.health.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.enums.HealthArchivesActionTypeEnum;
import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.AddChatSummaryLogMqMsg;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.mongo.ChatSummary;
import com.drstrong.health.im.domain.mongo.ChatSummaryLog;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.mq.utils.MqMessageHandler;
import com.drstrong.health.im.service.IChatSummaryLogService;
import com.drstrong.health.im.service.IChatSummaryService;
import com.drstrong.health.im.service.mongo.IChatSummaryLogMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.imapi.domain.vo.ChatSummaryInfoVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryLogVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class ChatSummaryLogServiceImpl implements IChatSummaryLogService {
    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IChatSummaryLogMongoService chatSummaryLogMongoService;

    @Resource
    private ImGroupMongoService imGroupMongoService;

    @Resource
    private IChatSummaryService chatSummaryService;

    @Resource
    DoctorFacade doctorFacade;

    @Resource
    PatientFacade patientFacade;

    @Resource
    DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    UcUserFacade ucUserFacade;

    @Resource
    private DhDoctorHelperFacade doctorHelperFacade;

    private static final String DA_NAME_PREFIX = "健管-";
    private static final String BD_NAME_PREFIX = "销售-";
    private static final String DH_NAME_PREFIX = "医生辅助账号-";

    @Value("${health.im.rocketmq.topic.add-chat-summary-notice}")
    private String addChatSummaryLogTopic;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;

    @Override
    public void sendChatSummaryLog(ChatSummary chatSummary) {
        AddChatSummaryLogMqMsg mqMsg = AddChatSummaryLogMqMsg.builder()
                .chatSummaryId(chatSummary.get_id())
                .createBy(chatSummary.getChangeBy())
                .contents(chatSummary.getContents())
                .createByIdentityType(chatSummary.getChangeByIdentityType())
                .createdAt(new Date().getTime())
                .build();
        mqMessageHandler.sendMsg(addChatSummaryLogTopic, null, mqMsg);
    }

    @Override
    public void sendChatSummaryLog(ChatSummaryUpdateVO chatSummary) {
        AddChatSummaryLogMqMsg mqMsg = AddChatSummaryLogMqMsg.builder()
                .chatSummaryId(chatSummary.getChatSummaryId())
                .createBy(chatSummary.getChangeBy())
                .contents(chatSummary.getContents())
                .createByIdentityType(chatSummary.getChangeByIdentityType())
                .createdAt(new Date().getTime())
                .build();
        mqMessageHandler.sendMsg(addChatSummaryLogTopic, null, mqMsg);
    }

    @Override
    public void sendHealthSummarySaveLog(ChatSummary chatSummary) {
        log.info("健康档案沟通小结保存日志：{}",chatSummary);

        // 根据私聊群id获取医生和患者的用户中心id
        UcIdInfo ucIdInfo = getUcDoctorPatientIdByPrivateGroupId(chatSummary.getGroupId());

        //沟通小结快照
        ChatSummaryInfoVO chatSummaryInfoVO = chatSummaryService.getChatSummary(chatSummary.get_id());
        this.dealChatSummaryInfoVO(chatSummaryInfoVO);
        log.info("沟通小结快照：{}", chatSummaryInfoVO);

        //添加沟通小结日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .logType(HealthArchivesOperateTypeEnum.COMMUNICATION_SUMMARY.getLogType())
                .operation(HealthLogConstant.ACTION_ADD + HealthLogConstant.CONTENT_COMMUNICATION_SUMMAR)
                .operationType(HealthArchivesActionTypeEnum.ADD.getActionType())
                .ucDoctorId(ucIdInfo.getUcDoctorId())
                .content(chatSummary.getContents())
                .snapshot(JSON.toJSONString(chatSummaryInfoVO))
                .build();

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(chatSummary.get_id())
                .objectId(ucIdInfo.getUcPatientId().toString())
                .createdById(chatSummary.getCreateBy().toString())
                .createdAt(new Date())
                .uploaderType(chatSummary.getCreateByIdentityType())
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送沟通小结添加日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    /**
     * 复用原来逻辑
     */
    private void dealChatSummaryInfoVO(ChatSummaryInfoVO chatSummaryInfoVO) {
        if (Objects.isNull(chatSummaryInfoVO)) {
            return;
        }
        Long ucDoctorId = chatSummaryInfoVO.getUcDoctorId();
        Long ucPatientId = chatSummaryInfoVO.getUcPatientId();

        if (Objects.nonNull(ucDoctorId)) {
            DoctorVO doctorVO = doctorFacade.selectByUcUserId(ucDoctorId).getData();
            chatSummaryInfoVO.setDoctorName(Objects.nonNull(doctorVO) ? doctorVO.getName() : "");
        }
        if (Objects.nonNull(ucPatientId)) {
            PatientVO patientVO = patientFacade.selectByUcUserId(ucPatientId).getData();
            chatSummaryInfoVO.setPatientName(Objects.nonNull(patientVO) ? "" + (patientVO.getName() != null ? patientVO.getName() : (patientVO.getNickName() != null ? patientVO.getNickName() : "患者" + patientVO.getUcUserId())) : "");
        }

        if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), Constant.IDENTITY_TYPE.BD)) {
            Long bdId = chatSummaryInfoVO.getCreateBy();
            if (Objects.nonNull(bdId)) {
                BsUserInfoVO bsUserInfoVO = ucUserFacade.selectByUcUserId(bdId).getData();
                chatSummaryInfoVO.setCreateByName(bsUserInfoVO != null ? BD_NAME_PREFIX + bsUserInfoVO.getUserName() : BD_NAME_PREFIX);
            }
        }

        if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), Constant.IDENTITY_TYPE.DA)) {
            Long doctorAssistantId = chatSummaryInfoVO.getCreateBy();
            if (Objects.nonNull(doctorAssistantId)) {
                DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByUcUserId(doctorAssistantId).getData();
                chatSummaryInfoVO.setCreateByName(daDoctorAssistantVO != null ? DA_NAME_PREFIX + daDoctorAssistantVO.getRealName() : DA_NAME_PREFIX);
            }
        }

        if (Objects.equals(chatSummaryInfoVO.getCreateByIdentityType(), Constant.IDENTITY_TYPE.DH)) {
            Long helper_ucUserId = chatSummaryInfoVO.getCreateBy();
            if (Objects.nonNull(helper_ucUserId)) {
                Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = doctorHelperFacade.queryByUcUserId(helper_ucUserId);
                chatSummaryInfoVO.setCreateByName(doctorHelperInfoVOResult != null && doctorHelperInfoVOResult.getData() != null ? DH_NAME_PREFIX + doctorHelperInfoVOResult.getData().getRealName() : DH_NAME_PREFIX);
            }
        }

        Long ucUserId;
        Integer userType;
        try {
            ucUserId = UserUtil.getUserId();
            userType = UserUtil.getIdentityType();
        } catch (Exception e) {
            log.error("获取当前登录用户信息异常", e);
            ucUserId = chatSummaryInfoVO.getCreateBy();
            userType = chatSummaryInfoVO.getCreateByIdentityType();
        }
        if (Objects.equals(ucUserId, chatSummaryInfoVO.getCreateBy()) && Objects.equals(userType, chatSummaryInfoVO.getCreateByIdentityType())) {
            chatSummaryInfoVO.setCanChange(1);
        } else {
            chatSummaryInfoVO.setCanChange(0);
        }
    }

    /**
     * 根据私聊群id获取医生和患者的用户中心id
     *
     * @param privateGroupId
     * @return {@link UcIdInfo}
     */
    private UcIdInfo getUcDoctorPatientIdByPrivateGroupId(String privateGroupId){
        ImGroup privateGroup = imGroupMongoService.getGroupByGroupId(privateGroupId);
        if (privateGroup == null) {
            log.error("健康档案沟通小结保存日志时，未查询到私聊群信息 privateGroupId={}", privateGroupId);
            return new UcIdInfo(0L,0L);
        }
        if (Constant.GROUP_TYPE.DOCTOR_TO_PATIENT == privateGroup.getGroupType()) {
            Long ucDoctorId = privateGroup.getOwner();
            String ucPatientIdStr = privateGroup.getGroupBusinessId();
            Long ucPatientId = StringUtils.isEmpty(ucPatientIdStr) ? 0L : Long.parseLong(ucPatientIdStr);
            return new UcIdInfo(ucPatientId, ucDoctorId);
        }
        Long ucPatientId = privateGroup.getOwner();
        String ucDoctorIdStr = privateGroup.getGroupBusinessId();
        Long ucDoctorId = StringUtils.isEmpty(ucDoctorIdStr) ? 0L : Long.parseLong(ucDoctorIdStr);
        return new UcIdInfo(ucPatientId, ucDoctorId);
    }
    @Override
    public void sendHealthSummaryUpdateLog(ChatSummaryUpdateVO updateDTO, String groupId) {
        log.info("健康档案沟通小结保存编辑日志：{}",updateDTO);

        // 根据私聊群id获取医生和患者的用户中心id
        UcIdInfo ucIdInfo = getUcDoctorPatientIdByPrivateGroupId(groupId);

        //添加沟通小结日志
        LogContentDTO logContentDTO = LogContentDTO.builder()
                .logType(HealthArchivesOperateTypeEnum.COMMUNICATION_SUMMARY.getLogType())
                .operation(HealthLogConstant.ACTION_AUDIT + HealthLogConstant.CONTENT_COMMUNICATION_SUMMAR)
                .operationType(HealthArchivesActionTypeEnum.COMPILE.getActionType())
                .ucDoctorId(ucIdInfo.getUcDoctorId())
                .content(updateDTO.getContents()).build();

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .objectId(ucIdInfo.getUcPatientId().toString())
                .businessId(updateDTO.getChatSummaryId())
                .createdById(updateDTO.getChangeBy().toString())
                .createdAt(new Date())
                .uploaderType(updateDTO.getChangeByIdentityType())
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送沟通小结编辑日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }


    @Override
    public void saveChatSummaryLog(AddChatSummaryLogMqMsg mqMsg) {
        log.info("start consume AddChatSummaryLogMqMsg :{}", mqMsg);
        if (mqMsg == null){
            log.error("saveChatSummaryLog AddChatSummaryLogMqMsg is null" );
            return;
        }
        ChatSummaryLog chatSummaryLog = new ChatSummaryLog();
        BeanUtil.copyProperties(mqMsg, chatSummaryLog);
        chatSummaryLogMongoService.save(chatSummaryLog);
        log.info("end consume AddChatSummaryLogMqMsg :{}", mqMsg);
    }

    @Override
    public PageResult<ChatSummaryLogVO> getChatSummaryLog(String chatSummaryId,int pageSize, int currPage){
        PageResult<ChatSummaryLog> chatSummaryLogPage = chatSummaryLogMongoService.pageByChatSummaryId(chatSummaryId,pageSize,currPage);
        List<ChatSummaryLogVO> chatSummaryLogVOS  =  new ArrayList<>();
        if (CollectionUtils.isEmpty(chatSummaryLogPage.getList())){
            return new PageResult<>(chatSummaryLogVOS,0, chatSummaryLogPage.getPageSize(), chatSummaryLogPage.getCurrPage());
        }
        chatSummaryLogPage.getList().forEach(chatSummaryLog -> {
            ChatSummaryLogVO chatSummaryLogVO = new ChatSummaryLogVO();
            BeanUtil.copyProperties(chatSummaryLog,chatSummaryLogVO);
            chatSummaryLogVO.setCreateAt(new Date(chatSummaryLog.getCreatedAt()));
            chatSummaryLogVOS.add(chatSummaryLogVO);
        });
        return new PageResult<>(chatSummaryLogVOS,chatSummaryLogPage.getTotalCount(), chatSummaryLogPage.getPageSize(), chatSummaryLogPage.getCurrPage());
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    static class UcIdInfo{
        private Long ucPatientId;
        private Long ucDoctorId;
    }
}
