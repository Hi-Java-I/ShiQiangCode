package com.drstrong.health.consumer.mq.service.Impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.DockingConstant;
import com.drstrong.health.common.constant.FollowUpConstant;
import com.drstrong.health.common.constant.ImMsgConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.doctorassistant.PatientAddRelationDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.DealPrivateChatWorkOrderFlagMqMsg;
import com.drstrong.health.common.mq.workOrder.base.PatientReplyWorkOrderMqMsg;
import com.drstrong.health.common.response.doctorassistant.AssistantPatientIfCreateResponse;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.consumer.common.CommonConstant;
import com.drstrong.health.consumer.constants.IMConstant;
import com.drstrong.health.consumer.constants.RedisConstant;
import com.drstrong.health.consumer.domain.UrlTrans;
import com.drstrong.health.consumer.domain.mongo.ChatRecord;
import com.drstrong.health.consumer.domain.mongo.ImGeneralConfig;
import com.drstrong.health.consumer.domain.mongo.PayLoad;
import com.drstrong.health.consumer.feign.DoctorAssistantFeignClient;
import com.drstrong.health.consumer.feign.FileFeignClient;
import com.drstrong.health.consumer.mq.service.ConsumerMqService;
import com.drstrong.health.consumer.properties.PrescriptionWaitBuyAgentProperties;
import com.drstrong.health.consumer.service.IChatRecordMongoService;
import com.drstrong.health.consumer.service.handler.MqMessageHandler;
import com.drstrong.health.gray.common.context.StrongGrayRequestContext;
import com.drstrong.health.gray.common.context.StrongGrayRequestContextHolder;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.ReadChatDTO;
import com.drstrong.health.imapi.domain.vo.*;
import com.google.common.collect.Lists;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Service
@PropertySource(value = "classpath:config/${spring.profiles.active}/config.properties", encoding = "UTF-8")
public class ConsumerMqServiceImpl implements ConsumerMqService {

    public static final String QUESTION_MARK = "?";

    @Value("${health.im-consumer.rocketmq.topic.im-file-topic.new}")
    private String imFileTopic;

    @Value("${health.im-consumer.rocketmq.topic.im-wechat-topic}")
    private String imWechatTopic;

    @Value("${health.im-consumer.imMsg-assistant-ai-topic}")
    private String imAssistantAiTopic;

    @Autowired
    private IChatRecordMongoService chatRecordMongoService;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    RedisTemplate<String, String> stringStringRedisTemplate;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    private FileFeignClient feignClient;

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Resource
    private ImGroupCommonApi imGroupCommonApi;

    @Resource
    private ImChatRecordApi imChatRecordApi;

    public static final String COMMON_MSG_PREFIX = "2000";

    @Value("${file.pre.fix}")
    private String qiniuyunDomain;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-topic}")
    private String imPrivateChatTopic;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-workorder-topic}")
    private String imPrivateChatWorkOrderTopic;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-workorder-delay-topic}")
    private String imPrivateChatWorkOrderDelayTopic;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-workorder-delay-tag}")
    private String imPrivateChatWorkOrderDelayTag;

    @Value(value = "${health.im.rocketmq.delay-seconds.private-chat-work-order}")
    private Long privateChatWorkOrderDelaySeconds;

    @Value(value = "${health.im.two-record.interval-seconds.private-chat-work-order}")
    private Long twoRecordIntervalSeconds;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-workorder-doctor-topic}")
    private String imPrivateChatWorkOrderDoctorTopic;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-workorder-doctor-delay-topic}")
    private String imPrivateChatWorkOrderDelayDoctorTopic;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-workorder-doctor-delay-tag}")
    private String imPrivateChatWorkOrderDelayDoctorTag;

    @Value(value = "${health.im.rocketmq.delay-seconds.private-chat-work-order-doctor}")
    private Long privateChatWorkOrderDelayDoctorSeconds;

    @Value("${doctor.assistant.send.event.topic}")
    private String doctorAssistantTopic;

    @Value("${to.be.received.invalid.event.tag}")
    private String toBeReceivedInvalidEventTag;

    @Value("${doctor.assistant.work.order.im.event.tag:tagId_work_order_im_event}")
    private String workOrderImEventTag;


    @Value("${to.be.reminder.invalid.event.tag}")
    private String reminderInvalidEventTag;

    @Value("${common.invalid.event.tag:tagId_common_invalid_even}")
    private String commonInvalidEventTag;

    @Value("${health.im-consumer.rocketmq.topic.patient-reply-workorder-topic}")
    private String patientReplyWorkorderTopic;

    @Value("${health.im-consumer.rocketmq.topic.privatechat-workorder-flag-topic}")
    private String privateChatWorkOrderFlagTopic;

    @Value("${health.im-consumer.rocketmq.topic.create-underConsultationWaitForReply-backlog-topic}")
    private String createUnderConsultationWaitForReplyBacklogTopic;

    @Value("${create.underConsultationWaitForReply.backlog.delay.seconds:30}")
    private Integer createUnderConsultationWaitForReplyBacklogDelaySeconds;

    @Value("${im.msg.read.delay.notify.topic}")
    private String megReadDelayNotifyTopic;

    @Value("${health.im-consumer.rocketmq.topic.im-privatechat-assistant-workorder-topic}")
    private String imPrivateChatAssistantWorkOrderTopic;

    @Value("${health.im-consumer.check.patient.assistant.flag:true}")
    private Boolean ifCheckPatientAssistantFlag;

    @Value("${health.im-consumer.finish.patient.assistant.flag:true}")
    private Boolean ifFinishPatientAssistantFlag;

    @Value("${health.im-consumer.rocketmq.topic.prescription-wait-buy-ai-agent-topic}")
    private String prescriptionWaitBuyAiAgentTopic;

    @Value("${health.im-consumer.env.header:default}")
    private String envHeader;

    @Value("#{'${im.user.reader:}'}")
    private List<String> imUserReader;

    @Resource
    private PrescriptionWaitBuyAgentProperties agentProperties;

    private static final List<String> preWaitBuyAiAgentMsgEmIdPreFix = Lists.newArrayList(
            UserUtil.EM_PATIENT_PREFIX,
            UserUtil.EM_ASSISTANT_PREFIX,
            UserUtil.EM_DOCTOR_ASSISTANT_PREFIX,
            UserUtil.EM_DOCTOR_HELPER_PREFIX);

    private static final List<Integer> notDisplaymsgTypeList = Lists.newArrayList(
            MsgTypeEnum.FILE.getBusinessType(),
            MsgTypeEnum.LOC.getBusinessType(),
            MsgTypeEnum.RECOMMEND_INVALID.getBusinessType(),
            MsgTypeEnum.REMAIN_RECOMMEND_FAILED.getBusinessType(),
            MsgTypeEnum.DOCTOR_GUIDANCE.getBusinessType(),
            MsgTypeEnum.PATIENT_START_CONSULT_1H_NOT_PAY.getBusinessType(),
            MsgTypeEnum.PATIENT_START_CONSULT_TIMEOUT_NOT_PAY.getBusinessType(),
            MsgTypeEnum.PAYMENT_NOTICE_BY_DOCTOR_ASSISTANT.getBusinessType(),
            MsgTypeEnum.REMAIN_RECOMMEND_APPLY.getBusinessType(),
            MsgTypeEnum.FILL_CONSULT_EVALUATE.getBusinessType(),
            MsgTypeEnum.FILL_HEALTH_INFO.getBusinessType(),
            MsgTypeEnum.RESERVED_DOCTOR_TO_CONFIRM.getBusinessType(),
            MsgTypeEnum.RESERVED_PATIENT_REFUSE.getBusinessType(),
            MsgTypeEnum.REVISIT_APPOINTMENT_PATIENT_TODO_BD.getBusinessType(),
            MsgTypeEnum.RESERVED_PATIENT_TO_CONFIRM_BD.getBusinessType(),
            MsgTypeEnum.PRESCRIPTION_NOT_PAY_REMIND.getBusinessType());


    /**
     * 要推送到患者微信公众号的消息类型集合
     */
    private static Set<Integer> msgTypeToPatientSet;


    private static final String MISS_RECALL_REDIS_KEY_PRE = "IM:RECALL:FAIL:MSGID:";

    static {
        List<Integer> msgTypeList = Arrays.asList(MsgTypeEnum.TXT.getBusinessType(),
                MsgTypeEnum.IMG.getBusinessType(),
                MsgTypeEnum.AUDIO.getBusinessType(),
                MsgTypeEnum.VIDEO.getBusinessType(),
                MsgTypeEnum.FILE.getBusinessType(),
                MsgTypeEnum.LOC.getBusinessType(),
                MsgTypeEnum.ONLINE_EMR.getBusinessType(),
                MsgTypeEnum.OFFLINE_EMR.getBusinessType(),
                MsgTypeEnum.WESTERN_RECOMMEND.getBusinessType(),
                MsgTypeEnum.CHINESE_RECOMMEND.getBusinessType(),
                MsgTypeEnum.HEALTH_RECOMMEND.getBusinessType(),
                MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType(),
                MsgTypeEnum.REMAIN_RECOMMEND_FAILED.getBusinessType(),
                MsgTypeEnum.PAYMENT_NOTICE.getBusinessType(),
                MsgTypeEnum.DOCTOR_SURVEY.getBusinessType(),
                MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType(),
                MsgTypeEnum.DOCTOR_GUIDANCE.getBusinessType(),
                MsgTypeEnum.SURVEY_PLAN.getBusinessType(),
                MsgTypeEnum.RECOMMEND_INVALID.getBusinessType(),
                MsgTypeEnum.ILLNESS_CONSULTING.getBusinessType(),
                MsgTypeEnum.RE_CONSULT_REMIND_TO_PATIENT.getBusinessType(),
                MsgTypeEnum.ILLNESS_CONSULTING.getBusinessType(),
                MsgTypeEnum.PATIENT_START_CONSULT_1H_NOT_PAY.getBusinessType(),
                MsgTypeEnum.PATIENT_START_CONSULT_TIMEOUT_NOT_PAY.getBusinessType(),
                MsgTypeEnum.DOCTOR_ACCEPT_CONSULT_TIMEOUT.getBusinessType(),
                MsgTypeEnum.DOCTOR_ACCEPT_FREE_CONSULT_TIMEOUT.getBusinessType(),
                MsgTypeEnum.DOCTOR_ACCEPT_CONSULT.getBusinessType(),
                MsgTypeEnum.DOCTOR_ACCEPT_CONSULT_BUT_NOT_REPLY.getBusinessType(),
                MsgTypeEnum.DOCTOR_ACCEPT_FREE_CONSULT_BUT_NOT_REPLY.getBusinessType(),
                MsgTypeEnum.DOCTOR_REJECT_FREE_CONSULT.getBusinessType(),
                MsgTypeEnum.DOCTOR_REJECT_CONSULT.getBusinessType(),
                MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType(),
                MsgTypeEnum.CONSULT_END.getBusinessType(),
                MsgTypeEnum.CONSULT_REMIND_CONTENT.getBusinessType());
        msgTypeToPatientSet = new HashSet<>();
        msgTypeToPatientSet.addAll(msgTypeList);
    }
    public static void appendFakeDirectUsersToChatRecord(ChatRecord chatRecord) {
        if (chatRecord != null && chatRecord.getPayload() != null) {
            Map<String, Object> extMap = chatRecord.getPayload().getExt();
            if (CollUtil.isEmpty(extMap)){
                return;
            }
            List<String> fakeDirectUsers = (List<String>) extMap.get("fake_direct_users");

            if (fakeDirectUsers != null && !fakeDirectUsers.isEmpty()) {
                List<String> directUsers = chatRecord.getDirect_users();
                if (directUsers == null) {
                    directUsers = new ArrayList<>();
                    chatRecord.setDirect_users(directUsers);
                }
                // 加 fakeDirectUsers 的值
                directUsers.addAll(fakeDirectUsers);
            }
        }

    }


    @Override
    public void afterSend(String message) {
        log.info("receive topic imAfterSendTopic message: {}", message);
        Map<String, Object> map = JSON.parseObject(message);
        ChatRecord record = JSON.parseObject(JSON.toJSONString(map), ChatRecord.class);
        appendFakeDirectUsersToChatRecord(record);
        appendImGeneralConfig(record);

        // 消息撤回处理 更新完直接返回结束即可
        if (map.get("recall_id") != null) {
            // mongo 更新 mgs_id=recall_id的消息状态为撤回
            ChatRecordMqMsg chatRecordMqMsg = new ChatRecordMqMsg();
            chatRecordMqMsg.setMsgId(Long.valueOf(map.get("recall_id").toString()));
            chatRecordMqMsg.setAssistantPatientGroupId(map.get("to").toString());
            chatRecordMqMsg.setEventId(DockingConstant.WHTI_DRAW_EVENT);
            mqMessageHandler.sendMsg(imPrivateChatTopic, null, chatRecordMqMsg);
            UpdateResult result = chatRecordMongoService.updateRecallMsgId(map.get("recall_id").toString());
            // 如果没有匹配到
            if (result.getMatchedCount() == 0) {
                String value = map.get("timestamp") != null ? map.get("timestamp").toString() : System.currentTimeMillis() + "";
                redisTemplate.opsForValue().set(MISS_RECALL_REDIS_KEY_PRE + map.get("recall_id"), value, 3, TimeUnit.DAYS);
            }
            expireUnderConsultationWaitForReplyBacklog(Long.parseLong(map.get("recall_id").toString()));
            sendIMCommonWorkOrderMsg(record, CommonImEventMqMsg.RECALL_IM);
            return;
        }

        Date now = new Date();
        record.setCreatedAt(now);
        if (record.getTimestamp() != null) {
            record.setDate(new Date(record.getTimestamp()));
            record.setTimeInterval(now.getTime() - record.getTimestamp());
        }
        log.info("record={}", record);
        // 判空  因为可能有其他错误返回的情况
        if (record.getMsg_id() != null) {
            log.info("record.getMsg_id(){}", record.getMsg_id());

            //已读回调
            if (StrUtil.isNotEmpty(record.getChat_type()) && StrUtil.equals(IMConstant.CALLBACK_CHAT_TYPE.READ_ACK, record.getChat_type())) {
                handleReadAck(record);
                return;
            }

            // 重试时判断是否是撤回消息 如果是补录并且更新失败
            handleRecallSave(map, record);

            // 获取消息枚举类型
            Map<String, Object> body = record.getPayload().getBodies().get(0);
            String customEvent = body.getOrDefault("customEvent", "").toString();
            String type = body.getOrDefault("type", "").toString();
            MsgTypeEnum msgType = getMsgType(type, customEvent);
            // cmd消息不处理 直接返回
            if ("cmd".equals(type)) {
                return;
            }
            // 未匹配到的不处理 比如cmd类型
            Integer businessType = msgType == null ? Integer.valueOf(customEvent) : msgType.getBusinessType();
            record.setMsgType(businessType);

            // 处理多对象成一个对象
            dealManyObjectToOne(record);

            //初始化保存已读记录
            initChatRecord(record);
            try {
                // 保存聊天记录到mongo  注意幂等性处理  根据msgId唯一  try catch异常，否则会重试
                chatRecordMongoService.saveChatRecord(record);
                //保存已读记录数据
                log.info("保存聊天记录成功：messageId:{}", record.getMsg_id());
            } catch (DuplicateKeyException e) {
                // 主键重复异常直接返回  否则会重试很多次
                log.error("重复消费,直接返回，msgId:{}", record.getMsg_id());
                return;
            }

            // 获取聊天记录中的url信息
            List<UrlTrans> urls = getEmUrls(record, msgType);

            if (!CollectionUtils.isEmpty(urls)) {
                // 发送mq处理图片视频文件的下载和上传  七牛云
                String urlStrings = JSONArray.toJSONString(urls);
                BaseMessage baseMessage = new BaseMessage();
                baseMessage.setContent(urlStrings);
                mqMessageHandler.sendMsg(imFileTopic, null, baseMessage);
            }

            // 异步处理其他业务逻辑
            asynchronousDealOtherBusinessLogic(record, urls);
        }
    }

    /**
     * 添加IM通用配置
     */
    private static void appendImGeneralConfig(ChatRecord chatRecord) {
        if (ObjectUtil.isNull(chatRecord) || ObjectUtil.isNull(chatRecord.getPayload())) {
            return;
        }

        Map<String, Object> extMap = chatRecord.getPayload().getExt();
        if (MapUtil.isEmpty(extMap)) {
            return;
        }

        List<Integer> imVisibleSetting = (List<Integer>) extMap.get(ImMsgConstant.EXT_VISIBLE_SETTING);
        List<Integer> imRedDotReminderSetting = (List<Integer>) extMap.get(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING);
        if (CollectionUtil.isEmpty(imVisibleSetting) && CollectionUtil.isEmpty(imRedDotReminderSetting)) {
            return;
        }

        ImGeneralConfig imGeneralConfig = chatRecord.getImGeneralConfig();
        if (ObjectUtil.isNull(imGeneralConfig)) {
            // 新建配置对象并设置回 chatRecord
            imGeneralConfig = new ImGeneralConfig();
            imGeneralConfig.setImVisibleSetting(imVisibleSetting);
            imGeneralConfig.setImRedDotReminderSetting(imRedDotReminderSetting);
            chatRecord.setImGeneralConfig(imGeneralConfig);
        } else {
            List<Integer> existingImVisibleSetting = imGeneralConfig.getImVisibleSetting();
            if (CollectionUtil.isEmpty(existingImVisibleSetting)) {
                // 若原配置为空则直接覆盖
                imGeneralConfig.setImVisibleSetting(imVisibleSetting);
            } else {
                // 追加新配置到现有列表（去重）
                imGeneralConfig.setImVisibleSetting(Stream.concat(existingImVisibleSetting.stream(), imVisibleSetting.stream())
                        .distinct()
                        .collect(Collectors.toList()));
            }

            List<Integer> existingRedDotReminderSetting = imGeneralConfig.getImRedDotReminderSetting();
            if (CollectionUtil.isEmpty(existingRedDotReminderSetting)) {
                imGeneralConfig.setImRedDotReminderSetting(imRedDotReminderSetting);
            } else {
                imGeneralConfig.setImRedDotReminderSetting(Stream.concat(existingRedDotReminderSetting.stream(), imRedDotReminderSetting.stream())
                        .distinct()
                        .collect(Collectors.toList()));
            }
        }
    }

    /**
     * 异步处理其他业务逻辑
     * 后面迭代如果有需要增加的逻辑，在这个方法里面增加/修改
     * 可优化项：存在重复调用接口
     * @param record
     * @param urls
     */
    private void asynchronousDealOtherBusinessLogic(ChatRecord record, List<UrlTrans> urls) {
        //创建问诊待回复待办
        handleUnderConsultationWaitForReplyBacklog(record);
        //im消息AI解答标识处理
        sendMsgHandleAiIcon(record);
        // 微信公众号 通知
        sendMessageToPatientWechat(record);
        //患者私聊 工单通知
        sendMessagePrivateChatNew(record, urls);
        //健管/BD/医生发送消息处理私聊标记
        sendMessageDealPrivateChatFlag(record);
        //患者发送消息记录回复工单
        sendMessagePatientChat(record);
        //失效待工单
        sendMsgInvalid(record);
        //医生私聊 工单通知
        sendMessageDoctorChat(record, urls);
        //处理缓存已读记录
        handleCacheMsgReadRecord(record.getMsg_id());
        //消息发送给智能体
        sendToPrescriptionWaitBuyAiAgent(record);
    }

    private void expireUnderConsultationWaitForReplyBacklog(Long msgId) {
        try {
            List<ImMsgRecordVO> imMsgRecordVOS = imChatRecordApi.getChatRecordsByMsgIds(Lists.newArrayList(msgId)).getData();
            if (CollectionUtils.isEmpty(imMsgRecordVOS)) {
                log.info("当前IM消息为空,不做处理,msgid:{}", msgId);
                return;
            }
            ImMsgRecordVO msgRecordVO = imMsgRecordVOS.iterator().next();
            if (ImAdminEnum.isImAdmin(msgRecordVO.getFrom())) {
                log.info("当前IM消息为管理员发送,不做处理,msgid:{}", msgRecordVO.getMsgId());
                return;
            }
            if (ObjectUtil.notEqual(IMConstant.GROUP_CHAT_TYPE.GROUP_CHAT, msgRecordVO.getChatType())) {
                log.info("当前IM消息不是群聊消息,不做处理,msgid:{}", msgRecordVO.getMsgId());
                return;
            }
            UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(msgRecordVO.getFrom());
            if (ObjectUtil.notEqual(userTypeEnum, UserTypeEnum.PATIENT)) {
                log.info("当前IM消息非患者发送,不做处理,msgid:{}", msgRecordVO.getMsgId());
                return;
            }
            if (notDisplaymsgTypeList.contains(msgRecordVO.getMsgType())) {
                log.info("当前IM消息是非患者可见的空白消息,不做处理,msgid:{}", msgRecordVO.getMsgId());
                return;
            }
            GroupBaseInfoVO groupBaseInfoVO = imGroupCommonApi.getGroupBaseInfoByGroupId(msgRecordVO.getTo());
            if (Objects.isNull(groupBaseInfoVO) || ObjectUtil.notEqual(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), groupBaseInfoVO.getGroupType())) {
                log.info("当前IM消息非发送到三方医患群,不做处理,msgid:{}", msgRecordVO.getMsgId());
                return;
            }
            CommonResponse<GroupMemberVO> groupMembers = imGroupCommonApi.getGroupMembers(msgRecordVO.getTo());
            if (CollUtil.isNotEmpty(msgRecordVO.getMsgRecipients()) && !msgRecordVO.getMsgRecipients().contains(UserUtil.getEmUserId(groupMembers.getData().getOwnerInfo().getUcUserId(), UserTypeEnum.DOCTOR))) {
                log.info("当前IM消息并非发送给三方医患群内的医生,不做处理,msgid:{}", msgRecordVO.getMsgId());
                return;
            }
            MsgReadNotifyDelayMqMsg msgReadNotifyDelayMqMsg = MsgReadNotifyDelayMqMsg.builder()
                    .msgWithdraw(Boolean.TRUE)
                    .msgId(msgRecordVO.getMsgId())
                    .ucUserId(groupMembers.getData().getOwnerInfo().getUcUserId())
                    .identityType(UserTypeEnum.PATIENT.getValue())
                    .build();
            mqMessageHandler.sendSelfDefineDelayMsg(megReadDelayNotifyTopic, null, createUnderConsultationWaitForReplyBacklogDelaySeconds, msgReadNotifyDelayMqMsg);
            log.info("sendSelfDefineDelayMsg msgReadNotifyDelayMqMsg:{}", JSON.toJSONString(msgReadNotifyDelayMqMsg));
        } catch (Exception e) {
            log.error("失效接诊未读待办出现异常", e);
        }
    }

    private void handleUnderConsultationWaitForReplyBacklog(ChatRecord record) {
        try {
            if (ImAdminEnum.isImAdmin(record.getFrom())) {
                log.info("当前IM消息为管理员发送,不做处理,msgid:{}", record.getMsg_id());
                return;
            }
            if (ObjectUtil.notEqual(IMConstant.GROUP_CHAT_TYPE.GROUP_CHAT, record.getChat_type())) {
                log.info("当前IM消息不是群聊消息,不做处理,msgid:{}", record.getMsg_id());
                return;
            }
            UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(record.getFrom());
            if (ObjectUtil.notEqual(userTypeEnum, UserTypeEnum.PATIENT)) {
                log.info("当前IM消息非患者发送,不做处理,msgid:{}", record.getMsg_id());
                return;
            }
            if (notDisplaymsgTypeList.contains(record.getMsgType())) {
                log.info("当前IM消息是非患者可见的空白消息,不做处理,msgid:{}", record.getMsg_id());
                return;
            }
            GroupBaseInfoVO groupBaseInfoVO = imGroupCommonApi.getGroupBaseInfoByGroupId(record.getTo());
            if (Objects.isNull(groupBaseInfoVO) || ObjectUtil.notEqual(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), groupBaseInfoVO.getGroupType())) {
                log.info("当前IM消息非发送到三方医患群,不做处理,msgid:{}", record.getMsg_id());
                return;
            }
            CommonResponse<GroupMemberVO> groupMembers = imGroupCommonApi.getGroupMembers(record.getTo());
            if (CollUtil.isNotEmpty(record.getDirect_users()) && !record.getDirect_users().contains(UserUtil.getEmUserId(groupMembers.getData().getOwnerInfo().getUcUserId(), UserTypeEnum.DOCTOR))) {
                log.info("当前IM消息并非发送给三方医患群内的医生,不做处理,msgid:{}", record.getMsg_id());
                return;
            }
            CreateUnderConsultationWaitForReplyBacklogMqMsg backlogMqMsg = CreateUnderConsultationWaitForReplyBacklogMqMsg.builder()
                    .msgId(record.getMsg_id())
                    .groupId(Long.valueOf(groupBaseInfoVO.getGroupId()))
                    .patientUcId(Long.valueOf(record.getFrom().substring(1)))
                    .doctorUcId(groupMembers.getData().getOwnerInfo().getUcUserId())
                    .build();
            log.info("sendSelfDefineDelayMsg backlogMqMsg:{}", JSON.toJSONString(backlogMqMsg));
            mqMessageHandler.sendSelfDefineDelayMsg(createUnderConsultationWaitForReplyBacklogTopic, null, createUnderConsultationWaitForReplyBacklogDelaySeconds, backlogMqMsg);
        } catch (Exception e) {
            log.error("生成接诊未读待办出现异常", e);
        }
    }

    private void initChatRecord(ChatRecord record) {
        try {
            if (StrUtil.equals(record.getChat_type(), IMConstant.GROUP_CHAT_TYPE.GROUP_CHAT) && (CollUtil.isEmpty(imUserReader) || imUserReader.contains(record.getFrom()))) {
                //初始化保存已读记录表
                ReadChatDTO chatDTO = ReadChatDTO.builder().msgId(record.getMsg_id()).groupId(record.getTo()).build();
                CommonResponse<ChatReadRecordVO> readRecordResp = imServiceApi.initChatReadRecord(chatDTO);
                log.info("消息回调保存已读记录,msgId:{}, readRecord:{}", record.getMsg_id(), JSONUtil.toJsonStr(readRecordResp.getData()));
                if (readRecordResp.isSuccess() && ObjectUtil.isNotNull(readRecordResp.getData())) {
                    record.setGroupMemberSnapshotId(readRecordResp.getData().getGroupMemberSnapshotId());
                }
            }
        } catch (Exception e) {
            log.error("IM消息回调保存已读记录异常", e);
        }
    }

    private void handleCacheMsgReadRecord(Long msgId) {
        try {
            imServiceApi.handleCacheMsgReadRecord(ReadChatDTO.builder().msgId(msgId).build());
        } catch (Exception e) {
            log.error("处理缓存已读记录异常,msgId:{}", msgId, e);
        }
    }

    private void handleReadAck(ChatRecord record) {
        log.info("消息已读回执回调处理,msgId:{},form:{}", record.getMsg_id(), record.getFrom());
        Long messageId = Optional.ofNullable(record).map(ChatRecord::getPayload).map(PayLoad::getAck_message_id).orElse(null);
        if (ObjectUtil.isNull(messageId)) {
            log.error("IM已读回执回调msgId为空,record:{}", JSONUtil.toJsonStr(record));
        }
        try {
            ReadChatDTO chatDTO = ReadChatDTO.builder().msgId(messageId).from(record.getFrom()).build();
            imServiceApi.updateMsgReader(chatDTO);
        } catch (Exception e) {
            log.error("消息已读回执回调异常", e);
        }
    }

    private void sendMessageDealPrivateChatFlag(ChatRecord record) {
        try {
            if (ImAdminEnum.isImAdmin(record.getFrom())) {
                log.info("当前IM消息为管理员发送，不做处理：{}", record.getFrom());
                return;
            }
            UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(record.getFrom());
            if (Objects.equals(userTypeEnum, UserTypeEnum.ASSISTANT)
                    || Objects.equals(userTypeEnum, UserTypeEnum.DOCTOR)
                    || Objects.equals(userTypeEnum, UserTypeEnum.DOCTOR_ASSISTANT)) {
                CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(record.getTo());
                log.info("查询群组，发送MQ处理私聊标记信息：{}", response);
                if (response.isSuccess() && response.getData() != null) {
                    PrivateGroupMemberInfoVO vo = response.getData();
                    DealPrivateChatWorkOrderFlagMqMsg msg = new DealPrivateChatWorkOrderFlagMqMsg();
                    msg.setGroupId(vo.getGroupId());
                    msg.setGroupType(vo.getGroupType());
                    msg.setUcUserId(Long.valueOf(record.getFrom().substring(1)));
                    msg.setUserType(userTypeEnum.getValue());
                    mqMessageHandler.sendMsg(privateChatWorkOrderFlagTopic, null, msg);
                }
            }
        } catch (Exception e) {
            log.error("健管/BD/医生发送消息处理私聊标记异常,消息={}", record, e);
        }
    }

    private void sendMessagePatientChat(ChatRecord record) {
        try {
            UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(record.getFrom());
            if (Objects.equals(userTypeEnum, UserTypeEnum.PATIENT)) {
                CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(record.getTo());
                log.info("查询群组，发送MQ处理工单相关信息：{}", response);
                if (response.isSuccess() && response.getData() != null) {
                    PrivateGroupMemberInfoVO vo = response.getData();
                    PatientReplyWorkOrderMqMsg msg = new PatientReplyWorkOrderMqMsg();
                    msg.setGroupId(vo.getGroupId());
                    msg.setGroupType(vo.getGroupType());
                    msg.setReplyTime(new Date(record.getTimestamp()));
                    mqMessageHandler.sendMsg(patientReplyWorkorderTopic, null, msg);
                }
            }
        } catch (Exception e) {
            log.error("患者发送消息记录回复工单异常,消息={}", record, e);
        }
    }

    /**
     * 处理补录时  消息已被撤回的情况
     *
     * @param map
     * @param record
     */
    private void handleRecallSave(Map<String, Object> map, ChatRecord record) {
        if (map.get("retryFlag") != null) {
            Object value = redisTemplate.opsForValue().get(MISS_RECALL_REDIS_KEY_PRE + record.getMsg_id());
            if (value != null) {
                log.info("该消息已被撤回，直接保存撤回状态的记录：msgId={}", record.getMsg_id());
                record.setMsgStatus(-1);
                try {
                    record.setRecallTimestamp(Long.valueOf(value.toString()));
                } catch (Exception e) {
                    log.error("类型转换异常，recallTimestamp={}, msgId={}", value, record.getMsg_id());
                }
            }
        }
    }

    /**
     * 对接口传入的 url 进行处理,如果包含了?号,会导致返回的链接具有特殊含义,医生端或者健管端展示出现问题
     * <p/>反例:chat/23454803/113491/health/chatfiles/819745a0-9e5f40?em-redirect=true&share-secret=gZdssLK2dOkL,这种链接前端展示会出现问题
     * <p/>该方法处理后的url: chat/23454803/113491/health/chatfiles/819745a0-9e5f40/75edf04545d04818a7452df4f20c1ce0
     *
     * @author liuqiuyi
     * @date 2024/1/26 20:17
     */
    private String formatUploadUrl(String uploadUrl) {
        int index = uploadUrl.indexOf(QUESTION_MARK);
        if (ObjectUtil.equal(index, -1)) {
            return uploadUrl;
        }
        // 如果包含?,需要将?后面的 url 截取,重新拼接url
        String substr = uploadUrl.substring(0, index);
        String finallyStr = substr + "/" + IdUtil.simpleUUID();
        log.info("当前传入的url地址包含问号,处理后的最终url为:{}", finallyStr);
        return finallyStr;
    }

    @Override
    public void imFile(String message) {
        log.info("receive topic imFileTopic message: {}", message);
        BaseMessage baseMessage = JSONObject.parseObject(message, BaseMessage.class);
        List<UrlTrans> urlTrans = JSONArray.parseArray(baseMessage.getContent(), UrlTrans.class);

        // 已处理的list, 因为有可能会移除，所以重启一个list
        List<UrlTrans> effectUrlTrans = new ArrayList<>();
        for (UrlTrans url : urlTrans) {
            // 跳过处理异常数据
            if (com.drstrong.health.common.utils.StringUtils.isEmpty(url.getUploadUrl()) || url.getUploadUrl().equals("/undefined") ||
                    com.drstrong.health.common.utils.StringUtils.isEmpty(url.getUrlWithSecret()) || url.getUrlWithSecret().equals("/undefined")) {
                continue;
            }
            String uploadUrl = formatUploadUrl(url.getUploadUrl());
            // 分别处理
            CommonResponse response = feignClient.uploadWithUrl(url.getUrlWithSecret(), uploadUrl);
            if (!response.isSuccess()) {
                throw new BusinessException("环信文件上传七牛云失败：response:" + response + " ,url: " + url.toString());
            }
            url.setUploadUrl(uploadUrl);
            effectUrlTrans.add(url);
        }
        // 都成功后更新到mongo
        log.info("文件上传七牛云处理成功, msgId:{}, effectUrlTrans={}", urlTrans.get(0).getMsgId(), effectUrlTrans);
        chatRecordMongoService.updateUrls(effectUrlTrans);
    }

//    public void sendMessagePrivateChat(ChatRecord record) {
//        if (!chectPrivateChat(record)) {
//            return;
//        }
////      2、患者和医助群聊
//        Long user = Long.valueOf(record.getFrom().substring(1));
//        //如果发送人是患者自己，新增数据
//        // 检验发送者是否是患者自己,保存数据，校验数据是否有有效数据，如果有，比较时间是否超过15分钟，没有，就忽略，有就新增
//        UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(record.getFrom());
//        ChatRecordMqMsg chatRecordMqMsg = buildPrivateChatMqMsg(record);
//        chatRecordMqMsg.setUserType(userTypeEnum == null ? -1 : userTypeEnum.getValue());
//        if (userTypeEnum.equals(UserTypeEnum.PATIENT)) {
//            chatRecordMqMsg.setEventId(DockingConstant.CHAT_RECORD_EVENT);
//            chatRecordMqMsg.setUcPatientId(user);
//        }
//        //如果是bd/医助 查询该群聊是否有数据，1.有数据 如果已经生成工单数据，就发送工单完成事件，没有生成工单就更新记录为失效，2.没有就忽略
//        if (userTypeEnum.equals(UserTypeEnum.ASSISTANT)) {
//            chatRecordMqMsg.setEventId(DockingConstant.FINISH_EVENT);
//            chatRecordMqMsg.setUcBDId(user);
//        }
//        //如果是bd/医助 查询该群聊是否有数据，1.有数据 如果已经生成工单数据，就发送工单完成事件，没有生成工单就更新记录为失效，2.没有就忽略
//        if (userTypeEnum.equals(UserTypeEnum.DOCTOR_ASSISTANT)) {
//            chatRecordMqMsg.setEventId(DockingConstant.FINISH_EVENT);
//            chatRecordMqMsg.setUcAssistantId(user);
//        }
//        mqMessageHandler.sendMsg(imPrivateChatTopic, null, chatRecordMqMsg);
//        log.info("患者私聊，bd/医助回复，发送记录生成消息topic=[{}]，验证通过，患者信息=[{}]", imPrivateChatTopic, chatRecordMqMsg);
//
//    }

    public void sendMessagePrivateChatNew(ChatRecord chatRecord, List<UrlTrans> urls) {
        try {
            if (chectPrivateChat(chatRecord)) {
                log.info("开始处理私聊会话信息，入参为：{}", chatRecord);
                UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(chatRecord.getFrom());
                Long ucUserId = Long.valueOf(chatRecord.getFrom().substring(1));

                PrivateChatWorkOrderMqMsg msg = buildPrivateChatWorkOrderMqMsg(chatRecord);
                msg.setUserType(userTypeEnum == null ? -1 : userTypeEnum.getValue());
                msg.setUcUserId(ucUserId);


                LocalDateTime chatTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(chatRecord.getTimestamp()), ZoneId.systemDefault());
                // 将时间截断到最近的整秒
                LocalDateTime chatTimeEarly = chatTime.truncatedTo(ChronoUnit.SECONDS);
                String nowStr = DateUtil.formatLocalDateTime(chatTimeEarly);
                msg.setPrivateChatMsgTimeValue(nowStr);

                String groupId = chatRecord.getTo();
                Map<String, Object> body = chatRecord.getPayload().getBodies().get(0);
                msg.setMsgType(chatRecord.getMsgType());
                buildMsgContent(msg, body);
                if (!CollectionUtils.isEmpty(urls)) {
                    msg.setMsgUrl(JSONArray.toJSONString(urls));
                }
                if (Objects.equals(userTypeEnum, UserTypeEnum.PATIENT)) {
                    CommonResponse<Long> commonResponse = imServiceApi.getUcDoctorIdByPrivateGroupId(groupId);
                    log.info("私聊工单：获取医生ucId：结果为：{}", commonResponse);
                    Long ucDoctorId = commonResponse.getData();
                    msg.setUcDoctorId(ucDoctorId);
                    msg.setUcPatientId(ucUserId);
                    if (ifCheckPatientAssistantFlag) {
                        try {
                            //查询今日是否已经创建过预约单
                            AssistantPatientIfCreateResponse chatRightNow = checkIfCreatePrivateChatRightNow(ucUserId, ucDoctorId);
                            if (Objects.nonNull(chatRightNow) && Boolean.TRUE.equals(chatRightNow.getIfCreateFlag()) && Objects.nonNull(chatRightNow.getWorkOrderId())) {
                                //直接创建患者私聊健管工单
                                mqMessageHandler.sendMsg(imPrivateChatAssistantWorkOrderTopic, null, msg);
                                log.info("患者私聊：直接创建健管工单：发送记录生成消息topic=[{}]，MQ消息内容=[{}]", imPrivateChatAssistantWorkOrderTopic, msg);
                                patientCheckAndAddRelation(ucUserId, ucDoctorId, chatRightNow.getWorkOrderId());
                                return;
                            }
                        } catch (Exception e) {
                            log.error("患者私聊：直接创建健管工单失败，错误信息", e);
                        }
                    }

                    String redisKey = RedisKeyGenerator.genPrivateChatPatientSendMsgKey(groupId);
                    String redisValue = (String) redisTemplate.opsForValue().get(redisKey);
                    if (redisValue == null) {
                        if (ObjectUtil.equals(chatRecord.getMsgType(), MsgTypeEnum.TXT.getBusinessType())) {
                            Object content = chatRecord.getPayload().getBodies().get(0).getOrDefault("msg", "");
                            if (checkEndStatement(ucUserId, ucDoctorId, StrUtil.toString(content))) {
                                return;
                            }
                        }
                        redisTemplate.opsForValue().setIfAbsent(redisKey, nowStr, 20, TimeUnit.MINUTES);
                        log.info("患者私聊：患者发消息：缓存没有值：设置缓存");
                    } else {
                        LocalDateTime msgDateTime = DateUtil.parseLocalDateTime(redisValue);
                        if (Duration.between(msgDateTime, chatTimeEarly).getSeconds() > twoRecordIntervalSeconds) {
                            mqMessageHandler.sendMsg(imPrivateChatWorkOrderTopic, null, msg);
                            log.info("患者私聊：患者发消息：缓存有值：消息间隔大于5分钟(测试环境30秒)：发送记录生成消息topic=[{}]，MQ消息内容=[{}]", imPrivateChatWorkOrderTopic, msg);
                        }
                    }
                    mqMessageHandler.sendSelfDefineDelayMsg(imPrivateChatWorkOrderDelayTopic, imPrivateChatWorkOrderDelayTag, privateChatWorkOrderDelaySeconds, msg);
                    log.info("患者私聊：患者发消息：15分钟规则(测试环境90秒)：发送延迟消息topic=[{}]，tag=[{}]，MQ消息内容=[{}]", imPrivateChatWorkOrderDelayTopic, imPrivateChatWorkOrderDelayTag, msg);
                } else if (Objects.equals(userTypeEnum, UserTypeEnum.ASSISTANT) || Objects.equals(userTypeEnum, UserTypeEnum.DOCTOR_ASSISTANT) ||
                        Objects.equals(userTypeEnum, UserTypeEnum.DOCTOR_HELPER) || chatRecord.getFrom().equals(ImAdminEnum.AI_ASSISTANT.getValue())) {
                    String redisKey = RedisKeyGenerator.genPrivateChatPatientSendMsgKey(groupId);
                    String redisValue = (String) redisTemplate.opsForValue().get(redisKey);
                    if (redisValue != null) {
                        //清除缓存
                        redisTemplate.delete(redisKey);
                        log.info("患者私聊：bd/医助/医生辅助号回复：缓存有值：清除缓存");
                    }
                    if (ifFinishPatientAssistantFlag){
                        mqMessageHandler.sendMsg(imPrivateChatWorkOrderTopic, null, msg);
                        log.info("患者私聊：bd/医助/医生辅助号回复：发送处理工单消息topic=[{}]，MQ消息内容=[{}]", imPrivateChatWorkOrderTopic, msg);
                    }
                }
            }
        } catch (Exception e) {
            log.error("患者私聊 工单通知消息异常,消息={}", chatRecord, e);
        }
    }

    public AssistantPatientIfCreateResponse checkIfCreatePrivateChatRightNow(Long ucPatientId, Long ucDoctorId) {
        //1.是否是第二次创建
        //2.该患者是否有待分配、待处理、处理中的工单
        //3.上个私聊工单是否有工单痕迹
        try {
            StrongGrayRequestContext strongGrayRequestContext = new StrongGrayRequestContext();
            strongGrayRequestContext.put("env", envHeader);
            StrongGrayRequestContextHolder.setCurrentContext(strongGrayRequestContext);
            CommonResponse<AssistantPatientIfCreateResponse> rightNowResponse = doctorAssistantFeignClient.checkIfCreatePrivateChatRightNow(ucPatientId, ucDoctorId);
            log.info("查询是否可以直接创建患者私聊健管工单rightNowResponse:{} ucPatientId:{} ucDoctorId:{}", rightNowResponse, ucPatientId, ucDoctorId);
            if (rightNowResponse.isSuccess() && Objects.nonNull(rightNowResponse.getData())) {
                return rightNowResponse.getData();
            }
            return null;
        } finally {
            StrongGrayRequestContextHolder.clearContext();
        }
    }

    private void patientCheckAndAddRelation(Long ucPatientId, Long ucDoctorId, Long workOrderId) {
        //1.查询上一个完成私聊工单的健管是否坐班
        //2.如果不坐班随机分配
        //3.如果坐班则关联da_doctor_patient_relation数据
        try {
            StrongGrayRequestContext strongGrayRequestContext = new StrongGrayRequestContext();
            strongGrayRequestContext.put("env", envHeader);
            StrongGrayRequestContextHolder.setCurrentContext(strongGrayRequestContext);
            PatientAddRelationDTO patientAddRelationDTO = new PatientAddRelationDTO();
            patientAddRelationDTO.setUcDoctorId(ucDoctorId);
            patientAddRelationDTO.setUcPatientId(ucPatientId);
            patientAddRelationDTO.setWorkOrderId(workOrderId);
            doctorAssistantFeignClient.patientCheckAndAddRelation(patientAddRelationDTO);
        } finally {
            StrongGrayRequestContextHolder.clearContext();
        }
    }

    public void sendMessageDoctorChat(ChatRecord chatRecord, List<UrlTrans> urls) {
        log.info("sendMessageDoctorChat[]chatRecord:{} urls:{}", chatRecord, urls);
        try {
            if (chectDoctorChat(chatRecord)) {
                log.info("开始处理医生私聊会话信息，入参为：{}", chatRecord);
                UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(chatRecord.getFrom());
                long ucUserId;
                if (Objects.equals(userTypeEnum,UserTypeEnum.DOCTOR)){
                    ucUserId = Long.parseLong(chatRecord.getFrom());
                }else {
                    ucUserId = Long.parseLong(chatRecord.getFrom().substring(1));
                }


                PrivateChatWorkOrderMqMsg msg = buildPrivateChatWorkOrderMqMsg(chatRecord);
                msg.setUserType(userTypeEnum == null ? -1 : userTypeEnum.getValue());
                msg.setUcUserId(ucUserId);


                LocalDateTime chatTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(chatRecord.getTimestamp()), ZoneId.systemDefault());
                // 将时间截断到最近的整秒
                LocalDateTime chatTimeEarly = chatTime.truncatedTo(ChronoUnit.SECONDS);
                String nowStr = DateUtil.formatLocalDateTime(chatTimeEarly);
                msg.setPrivateChatMsgTimeValue(nowStr);

                String groupId = chatRecord.getTo();
                Map<String, Object> body = chatRecord.getPayload().getBodies().get(0);
                msg.setMsgType(chatRecord.getMsgType());
                buildMsgContent(msg, body);
                if (!CollectionUtils.isEmpty(urls)) {
                    msg.setMsgUrl(JSONArray.toJSONString(urls));
                }
                if (Objects.equals(userTypeEnum, UserTypeEnum.DOCTOR)) {
                    msg.setUcDoctorId(ucUserId);
                    String redisKey = RedisKeyGenerator.genPrivateChatDoctorSendMsgKey(groupId);
                    String redisValue = (String) redisTemplate.opsForValue().get(redisKey);
                    if (redisValue == null) {
                        redisTemplate.opsForValue().setIfAbsent(redisKey, nowStr, 20, TimeUnit.MINUTES);
                        log.info("医生私聊：医生发消息：缓存没有值：设置缓存:{}", redisKey);
                    } else {
                        LocalDateTime msgDateTime = DateUtil.parseLocalDateTime(redisValue);
                        if (Duration.between(msgDateTime, chatTimeEarly).getSeconds() > twoRecordIntervalSeconds) {
                            mqMessageHandler.sendMsg(imPrivateChatWorkOrderDoctorTopic, null, msg);
                            log.info("医生私聊：医生发消息：缓存有值：消息间隔大于5分钟(测试环境30秒)：发送记录生成消息topic=[{}]，MQ消息内容=[{}]", imPrivateChatWorkOrderDoctorTopic, msg);
                        }
                    }
                    mqMessageHandler.sendSelfDefineDelayMsg(imPrivateChatWorkOrderDelayDoctorTopic, imPrivateChatWorkOrderDelayDoctorTag, privateChatWorkOrderDelayDoctorSeconds, msg);
                    log.info("医生私聊：医生发消息：15分钟规则(测试环境90秒)：发送延迟消息topic=[{}]，tag=[{}]，MQ消息内容=[{}]", imPrivateChatWorkOrderDelayDoctorTopic, imPrivateChatWorkOrderDelayDoctorTag, msg);
                }else if (Objects.equals(userTypeEnum, UserTypeEnum.ASSISTANT) || Objects.equals(userTypeEnum, UserTypeEnum.DOCTOR_ASSISTANT) ||
                        Objects.equals(userTypeEnum, UserTypeEnum.DOCTOR_HELPER)) {
                    String redisKey = RedisKeyGenerator.genPrivateChatDoctorSendMsgKey(groupId);
                    String redisValue = (String) redisTemplate.opsForValue().get(redisKey);
                    if (redisValue != null) {
                        //清除缓存
                        redisTemplate.delete(redisKey);
                        log.info("医生私聊：bd/医助/医生辅助号回复：缓存有值：清除缓存");
                    }

                    CommonResponse<PrivateChatGroupInfoVO> groupIdReal = imServiceApi.getPrivateGroupByGroupIdReal(groupId);
                    if (!groupIdReal.isSuccess() || Objects.isNull(groupIdReal.getData()) || Objects.isNull(groupIdReal.getData().getOwner())) {
                        log.info("医生私聊：bd/医助/医生辅助号回复：获取不到医生信息");
                        return;
                    }
                    msg.setUcDoctorId(groupIdReal.getData().getOwner());
                    mqMessageHandler.sendMsg(imPrivateChatWorkOrderDoctorTopic, null, msg);
                    log.info("医生私聊：bd/医助/医生辅助号回复：发送处理工单消息topic=[{}]，MQ消息内容=[{}]", imPrivateChatWorkOrderDoctorTopic, msg);
                }
            }
        } catch (Exception e) {
            log.error("医生私聊 工单通知消息异常,消息={}", chatRecord, e);
        }
    }

    public void sendToPrescriptionWaitBuyAiAgent(ChatRecord chatRecord) {
        log.info("进入智能体回调方法,msgId:{}", chatRecord.getMsg_id());
        try {
            if (ObjectUtil.isNull(chatRecord) || ObjectUtil.equals(chatRecord.getMsgType(), MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType())) {
                return;
            }
            String groupId = chatRecord.getTo();
            //处方待购ai智能体服务黑名单
            if (agentProperties.checkGroupIdInBlackList(groupId)) {
                return;
            }
            if (!BooleanUtil.isTrue(agentProperties.checkGroupIdInWhiteList(groupId))) {
                return;
            }
            String from = chatRecord.getFrom();
            if (StrUtil.isEmpty(from) || isPureNumber(from)) {
                return;
            }
            //只放行患者、bd、健管消息
            if (preWaitBuyAiAgentMsgEmIdPreFix.stream().noneMatch(from::startsWith) || isPureLetter(from)) {
                return;
            }
            ImMsgInfoMqMsg msgInfoMqMsg = ImMsgInfoMqMsg.builder().msgId(StrUtil.toString(chatRecord.getMsg_id()))
                    .msgType(chatRecord.getMsgType()).groupId(chatRecord.getTo()).emUserId(from).build();
            if (ObjectUtil.equals(chatRecord.getMsgType(), MsgTypeEnum.TXT.getBusinessType())) {
                Optional.ofNullable(chatRecord.getPayload())
                        .flatMap(payload -> Optional.ofNullable(payload.getBodies()).filter(bodies -> !bodies.isEmpty())
                                .map(bodies -> (String) bodies.get(0).get("msg")).filter(StrUtil::isNotEmpty))
                        .ifPresent(msgInfoMqMsg::setMsgContent);
            }
            log.info("智能体AI场景服务中，发送消息msgId:{}", chatRecord.getMsg_id());
            mqMessageHandler.sendMsg(prescriptionWaitBuyAiAgentTopic, null, msgInfoMqMsg);
        } catch (Exception e) {
            log.error("发送给智能体消息异常", e);
        }
    }

    private void buildMsgContent(PrivateChatWorkOrderMqMsg msg, Map<String, Object> body) {
        log.info("buildContent，入参为：{}", body);
        if (Objects.equals(msg.getMsgType(), MsgTypeEnum.TXT.getBusinessType())) {
            msg.setMsgContent((String) body.getOrDefault("msg", ""));
        } else {
            msg.setMsgUrl((String) body.getOrDefault("url", ""));
        }
    }

    private Boolean chectPrivateChat(ChatRecord record) {
        if (CommonConstant.EM_SYSTEM_ADMIN.equals(record.getFrom()) || CommonConstant.EM_ADMIN.equals(record.getFrom())) {
            return false;
        }
        if (Objects.equals(record.getChat_type(), CommonConstant.CHAT_TYPE_SINGLE)) {
            return false;
        }
        if (Objects.equals(record.getMsgType(), MsgTypeEnum.EFFICACY_TRACKING_EVALUATED.getBusinessType())) {
            return false;
        }
        if (Objects.equals(record.getMsgType(), MsgTypeEnum.EFFICACY_FEEDBACK_EVALUATED.getBusinessType())) {
            return false;
        }
        CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(record.getTo());
        log.info("查询群组信息：{}", response);
        if (response.isSuccess()) {
            if (response.getData().getGroupType() == 2) {
                return true;
            }
        }
        return false;
    }


    private Boolean chectDoctorChat(ChatRecord record) {
        if (CommonConstant.EM_SYSTEM_ADMIN.equals(record.getFrom()) || CommonConstant.EM_ADMIN.equals(record.getFrom())) {
            return false;
        }
        if (Objects.equals(record.getChat_type(), CommonConstant.CHAT_TYPE_SINGLE)) {
            return false;
        }
        if (Objects.equals(record.getMsgType(), MsgTypeEnum.EFFICACY_TRACKING_EVALUATED.getBusinessType())) {
            return false;
        }
        CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(record.getTo());
        log.info("查询群组信息：{}", response);
        if (response.isSuccess()) {
            if (response.getData().getGroupType().equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue())) {
                return true;
            }
        }
        return false;
    }

//    private ChatRecordMqMsg buildPrivateChatMqMsg(ChatRecord record) {
//        ChatRecordMqMsg mqMsg = new ChatRecordMqMsg();
//        mqMsg.setMsgId(record.getMsg_id());
//        mqMsg.setAssistantPatientGroupId(record.getTo());
//        mqMsg.setCreatedAt(DateUtils.formatDate(new Date(), "yyyy-MM-dd hh:mm:ss"));
//        return mqMsg;
//    }

    private PrivateChatWorkOrderMqMsg buildPrivateChatWorkOrderMqMsg(ChatRecord chatRecord) {
        PrivateChatWorkOrderMqMsg msg = new PrivateChatWorkOrderMqMsg();
        msg.setMsgId(chatRecord.getMsg_id());
        msg.setAssistantPatientGroupId(chatRecord.getTo());
        return msg;
    }

    private void sendMsgHandleAiIcon(ChatRecord record) {
        try {
            if (ObjectUtil.isNull(record) || ObjectUtil.notEqual(record.getMsgType(), MsgTypeEnum.TXT.getBusinessType())) {
                return;
            }
            String from = record.getFrom();
            if (StrUtil.isEmpty(from) || BooleanUtil.isFalse(from.startsWith("p"))) {
                return;
            }

            // 使用 Optional 处理可能为空的对象
            Optional.ofNullable(record.getPayload())
                    .map(payload -> payload.getExt())  // 获取 map
                    .ifPresent(map -> {
                        // 获取消息内容
                        Optional.ofNullable(record.getPayload().getBodies())
                                .filter(bodies -> !bodies.isEmpty())  // 确保 bodies 不为空
                                .map(bodies -> (String) bodies.get(0).get("msg"))
                                .filter(StrUtil::isNotEmpty)  // 确保 msg 不为空
                                .ifPresent(msg -> {
                                    // 判断 AI 是否能回复
                                    Optional.ofNullable(map.get(CommonConstant.AI_CAN_REPLY))
                                            .filter(aiCanReply -> ObjectUtil.isNotNull(aiCanReply))
                                            .ifPresent(aiCanReply -> {
                                                // 发送消息
                                                ImMsgAiMqMsg imMsgAiMqMsg = ImMsgAiMqMsg.builder().msgId(record.getMsg_id()).content(msg).build();
                                                mqMessageHandler.sendMsg(imAssistantAiTopic, null, imMsgAiMqMsg);
                                            });
                                });
                    });
        } catch (Exception e) {
            log.error("患者im消息增加ai标识异常,msgId:{}", record.getMsg_id(), e);
        }
    }

    /**
     * 将im消息推送到患者微信公众号
     *
     * @param record
     * @return
     * @author lx
     * @date 2022/3/28 11:29
     */
    private void sendMessageToPatientWechat(ChatRecord record) {
        try {
            EmUserVO emUserVOParam = new EmUserVO();
            // 是否需要发送
            if (!checkBeforeSend(record, emUserVOParam)) {
                return;
            }
            log.info("转发环信消息到患者微信公众号，消息id=[{}]，验证通过，患者信息=[{}]", record.getMsg_id(), emUserVOParam);

            // 构建消息内容
            Long ucPatientId = Long.valueOf(emUserVOParam.getUserId());
            Long ucDoctorId = Long.valueOf(emUserVOParam.getUcDoctorId());
            WeChatMqMsg weChatMqMsg = buildWeChatMqMsg(record, ucPatientId, ucDoctorId);

            // 发送消息到mq，由health-patient服务处理
            mqMessageHandler.sendMsg(imWechatTopic, null, weChatMqMsg);
            log.info("转发环信消息到患者微信公众号，消息id=[{}]，发送到mq成功，消息内容=[{}]，等待patient服务消息", record.getMsg_id(), weChatMqMsg);

            // 如果是普通消息，缓存患者信息到redis，用来处理普通消息三分钟内不能重复推送到当前患者微信
            if (String.valueOf(record.getMsgType()).startsWith(COMMON_MSG_PREFIX)) {
                String redisKey = RedisConstant.getLimitPushMsg2PatientWeChatKey(ucPatientId);
                redisTemplate.opsForValue().set(redisKey, 1, RedisConstant.LIMIT_PUSH_MSG_2_PATIENT_SECONDS, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            log.error("转发微信公众号消息异常,消息={}", record, e);
        }
    }

    /**
     * 发送患者微信公众号前的检验
     *
     * @param record        环信消息实体
     * @param emUserVOParam 用来传递患者用户中心id
     * @return {@link boolean}
     * @author lx
     * @date 2022/3/28 11:45
     */
    private boolean checkBeforeSend(ChatRecord record, EmUserVO emUserVOParam) {
        String fromEmUserId = record.getFrom();
        Long msgId = record.getMsg_id();
        String groupId = record.getTo();
        Integer msgTypeValue = record.getMsgType();

        // 检验发送者是否是管理员
        if (CommonConstant.EM_SYSTEM_ADMIN.equals(fromEmUserId)) {
            log.warn("转发环信消息到患者微信公众号，消息类型=[{}]，消息id=[{}]，发送者是管理员:{}，不再推送微信", msgTypeValue, msgId, fromEmUserId);
            return false;
        }

        // 检验发送者是否是患者自己
        UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(fromEmUserId);
        // 环信的id规则，如果以数字开头说明是医生，如果以p开头说明是患者，如果是a开头说明是销售bd，以z开头说明是医生助手
        if (userTypeEnum.equals(UserTypeEnum.PATIENT)) {
            log.info("转发环信消息到患者微信公众号，消息类型=[{}]，消息id=[{}]，患者自己发送的消息，不再推送微信", msgTypeValue, msgId);
            return false;
        }

        // 检验自定义消息类型是否符合产品需求
        boolean sendThisTypeMsgToPatientWeChat = isSendThisTypeMsgToPatientWeChat(msgTypeValue);
        if (!sendThisTypeMsgToPatientWeChat) {
            log.info("转发环信消息到患者微信公众号，消息类型=[{}]，消息id=[{}]，非指定类型消息，不再推送微信", msgTypeValue, msgId);
            return false;
        }

        // 检验是否是普通消息，如果是普通消息，3分钟不能重复推送普通消息
        CommonResponse<EmUserVO> result = imServiceApi.getPatientOnlineInfoWithGroupId(groupId);
        log.info("转发环信消息到患者微信公众号，根据groupId=[{}]，获取患者用户中心id和在线状态，结果：[{}]", groupId, result);
        if (result == null || !result.isSuccess()) {
            log.error("转发环信消息到患者微信公众号，根据groupId=[{}]，获取患者用户中心id和在线状态失败", groupId);
            return false;
        }
        EmUserVO emUserVO = result.getData();
        //获取患者用户中心id
        Long ucPatientId = Long.valueOf(emUserVO.getUserId());
        if (String.valueOf(msgTypeValue).startsWith(COMMON_MSG_PREFIX)) {
            String redisKey = RedisConstant.getLimitPushMsg2PatientWeChatKey(ucPatientId);
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                log.info("转发环信消息到患者微信公众号，消息类型=[{}]，消息id=[{}]，普通消息3分钟不能重复推送", msgTypeValue, msgId);
                return false;
            }
        }

        Long ucDoctorId = emUserVO.getUcDoctorId();
        if (CommonConstant.EM_ADMIN.equals(fromEmUserId) && (ucDoctorId == null || ucDoctorId == 0L)) {
            log.warn("转发环信消息到患者微信公众号，消息类型=[{}]，消息id=[{}]，发送者是管理员:{},但是获取不到医生信息，不再推送微信,record={}", msgTypeValue, msgId, fromEmUserId, record);
            return false;
        }

        // 检验患者是否患者小程序是否在线，如果在线，不再推送微信公众号消息
        Boolean online = emUserVO.getOnline();
        if (Boolean.TRUE.equals(online)) {
            log.info("转发环信消息到患者微信公众号，消息类型=[{}]，消息id=[{}]，患者小程序在线，不再推送微信", msgTypeValue, msgId);
            return false;
        }

        // 设置患者用户中心id，后续操作需要用到
        emUserVOParam.setUserId(emUserVO.getUserId());
        emUserVOParam.setUcDoctorId(ucDoctorId);

        return true;
    }

    /**
     * 构建推送微信公众号mq消息对象
     *
     * @param record
     * @param ucPatientId 患者用户中心id，消费时根据此字段获取用户openId等
     * @param ucDoctorId  医生用户中心id
     * @return {@link WeChatMqMsg}
     * @author lx
     * @date 2022/3/28 16:25
     */
    private WeChatMqMsg buildWeChatMqMsg(ChatRecord record, Long ucPatientId, Long ucDoctorId) {
        WeChatMqMsg weChatMqMsg = new WeChatMqMsg();
        String from = record.getFrom();

        fillWeChatMqMsgFromInfo(weChatMqMsg, from, ucDoctorId);

        weChatMqMsg.setToId(ucPatientId);
        weChatMqMsg.setMsgId(record.getMsg_id() + "");

        Integer msgType = record.getMsgType();
        if (String.valueOf(msgType).startsWith(COMMON_MSG_PREFIX)) {
            // 文字、图片、语音、视频都归为同一种普通消息
            weChatMqMsg.setMsgType(MsgTypeEnum.COMMON.getBusinessType());
        } else {
            weChatMqMsg.setMsgType(msgType);
            Map<String, Object> customExts = record.getPayload().getBodies().get(0);
            Map<String, Object> msgContent = (Map<String, Object>) customExts.get("customExts");
            weChatMqMsg.setData(msgContent);
        }
        log.info("转发环信消息到患者微信公众号，构建后的消息内容={}", weChatMqMsg);
        return weChatMqMsg;
    }

    private void fillWeChatMqMsgFromInfo(WeChatMqMsg weChatMqMsg, String from, Long ucDoctorId) {
        //如果是strongHealthAdmin，设置发送者的信息为医生
        if (Objects.equals(from, CommonConstant.EM_ADMIN)) {
            weChatMqMsg.setFromId(ucDoctorId);
            weChatMqMsg.setFromType(UserTypeEnum.DOCTOR.getValue());
            return;
        }
        // 根据环信id获取用户中心id
        Long fromUcUserId = UserUtil.getUcUserIdByEmUserId(from);
        // 获取发送者类型
        UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(from);

        weChatMqMsg.setFromId(fromUcUserId);
        weChatMqMsg.setFromType(userTypeEnum == null ? -1 : userTypeEnum.getValue());
    }

    /**
     * 是否发送给患者微信推送此消息
     *
     * @param msgTypeValue
     * @return {@link boolean}
     * @author lx
     * @date 2022/1/18 11:47
     */
    private boolean isSendThisTypeMsgToPatientWeChat(Integer msgTypeValue) {
        return msgTypeToPatientSet.contains(msgTypeValue);
    }

    private void dealManyObjectToOne(ChatRecord record) {
        Map<String, Object> map = record.getPayload().getBodies().get(0);
        if (map.keySet().contains("customExts")) {
            Map<String, String> finalMap = new HashMap<>();
            List<Map<String, String>> customExts = (List<Map<String, String>>) map.get("customExts");
            for (Map<String, String> customExt : customExts) {
                finalMap.putAll(customExt);
            }
            map.put("customExts", finalMap);
        }
    }

    /**
     * 匹配消息的业务类型
     *
     * @param type
     * @param customEvent
     * @return
     */
    private MsgTypeEnum getMsgType(String type, String customEvent) {
        switch (type) {
            case "txt":
                return MsgTypeEnum.TXT;
            case "img":
                return MsgTypeEnum.IMG;
            case "audio":
                return MsgTypeEnum.AUDIO;
            case "video":
                return MsgTypeEnum.VIDEO;
            case "file":
                return MsgTypeEnum.FILE;
            case "loc":
                return MsgTypeEnum.LOC;
            case "custom":
                MsgTypeEnum msgType = MsgTypeEnum.getByBusinessType(Integer.valueOf(customEvent));
                if (msgType == null) {
                    // 没匹配到没关系，大概率是没有重启consumer服务，不需要error日志  改为warn
                    log.warn("match msgType fail, type={}, customEvent={}", type, customEvent);
                }
                return msgType;
            case "cmd":
                log.info("cmd message, do not write to mongo, break~ type={}, customEvent={}", type, customEvent);
                return null;
            default:
                log.error("getMsgType param error, type={}, customEvent={}", type, customEvent);
                return null;
        }
    }

    /**
     * 替换消息中包含的环信url
     *
     * @param record
     * @param msgType
     * @return
     */
    private List<UrlTrans> getEmUrls(ChatRecord record, MsgTypeEnum msgType) {
        List<UrlTrans> urls = new ArrayList<>();
        if (msgType == null) {
            return urls;
        }
        Map<String, Object> map = record.getPayload().getBodies().get(0);
        String url = "";
        String secret = "";
        String urlWithSecret = "";
        String join = "?share-secret=";
        // 因为环信的资源库只保存一定时间，所以我们将所有url下载下来并上传到七牛云，七牛云url路径基本保持一致，只替换对应的url域名
        switch (msgType) {
            case IMG:
            case AUDIO:
            case FILE:
                url = map.getOrDefault("url", "").toString();

                // 小程序聊天文件目前直接上传到七牛云，不再经过环信，此时不需要再重复上传到七牛云
                if (url.startsWith(qiniuyunDomain)) {
                    break;
                }
                secret = map.getOrDefault("secret", "").toString();
                urlWithSecret = url + (StringUtils.isEmpty(secret) ? "" : join + secret);
                // 将需要处理的url加入到list 通过mq发送到文件服务器处理
                urls.add(new UrlTrans().setUrlWithSecret(urlWithSecret)
                        .setMsgId(String.valueOf(record.getMsg_id())).setFlag(1)
                        .setUploadUrl(getUploadUrl(url, record.getTo())));
                break;
            // 不处理视频类型  小程序端直接上传七牛云
            default:
                break;
        }
        return urls;
    }

    /**
     * 截取第三个 斜杠 拼接
     *
     * @param url
     * @param groupId
     * @return
     */
    private String getUploadUrl(String url, String groupId) {
        int beginIndex = url.indexOf("/");
        for (int i = 0; i < 2; i++) {
            beginIndex = url.indexOf("/", beginIndex + 1);
        }
        return beginIndex >= 0 ? "chat/" + groupId + url.substring(beginIndex) : url;
    }

    public void sendMessageEfficacyTracking(ChatRecord record) {
        log.info("im 回调疗效跟踪 工单");
        String substring = record.getFrom().substring(1);
        String patientInfo = FollowUpConstant.EFFICACY_TRACKING + substring + record.getTo();
        log.info("patientInfo:{}", patientInfo);
        Object o = redisTemplate.opsForValue().get(patientInfo);
        if (!Objects.isNull(o)) {
            try {
                doctorAssistantFeignClient.createEfficacyTrackingWorkOrder(o);
            } catch (Exception e) {
                log.error("生成随访工单失败 e:{}", e);
                return;
            }
        }
        redisTemplate.delete(patientInfo);

    }

    private void sendMsgInvalid(ChatRecord record) {
        try {
            //BD回复私聊群、三方群，失效待接诊工单，限制5分钟一次;
            UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(record.getFrom());
            if (Objects.equals(userTypeEnum, UserTypeEnum.ASSISTANT)) {
                List<Integer> groupTypes = Arrays.asList(
                        ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
                        ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()
                );
                CommonResponse<PrivateGroupMemberInfoVO> response = imServiceApi.getPrivateChatGroupMemberInfo(record.getTo());
                if (response.isSuccess() && Objects.nonNull(response.getData())) {
                    PrivateGroupMemberInfoVO groupInfo = response.getData();
                    if(!groupTypes.contains(response.getData().getGroupType())){
                        return;
                    }
                    Long ucDoctorId, ucPatientId;
                    if (Objects.equals(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), groupInfo.getGroupType())) {
                        ucDoctorId = groupInfo.getOwner();
                        ucPatientId = Long.valueOf(groupInfo.getGroupBusinessId());
                    } else {
                        ucDoctorId = Long.valueOf(groupInfo.getGroupBusinessId());
                        ucPatientId = groupInfo.getOwner();
                    }
                    sendToBeReceivedInvalidEvent(ucDoctorId,ucPatientId);
                    sendCommonInvalidEvent(ucDoctorId,ucPatientId);
                }
            }
        } catch (Exception e) {
            log.error("BD群聊/私聊回复,失效待接诊工单异常,消息={}", record, e);
        }
    }

    /**
     * 公共失效事件
     */
    public void sendCommonInvalidEvent(Long ucDoctorId, Long ucPatientId) {
        String key = RedisKeyGenerator.genIMCommonWorkOrderPool(ucPatientId, ucDoctorId);
        if(Boolean.TRUE.equals(redisTemplate.hasKey(key))){
            if (doSendCommonInvalidEvent(ucDoctorId, ucPatientId)){
                redisTemplate.delete(key);
            }
        }
    }

    /**
     * 公共失效事件
     */
    public Boolean doSendCommonInvalidEvent(Long ucDoctorId, Long ucPatientId) {
        log.info("BD回复聊天，公共失效事件，ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        CommonInvalidEventMqMsg reminderInvalidEventMqMsg = CommonInvalidEventMqMsg.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .invalidType(CommonInvalidEventMqMsg.INVALID_TYPE_IM)
                .build();
       return mqMessageHandler.sendMsgR(doctorAssistantTopic, commonInvalidEventTag, reminderInvalidEventMqMsg);
    }

    /**
     * 复诊提醒失效工单
     */
    public void sendReminderInvalidEvent(Long ucDoctorId, Long ucPatientId) {
        String key = RedisKeyGenerator.genWorkOrderReminder(ucPatientId, ucDoctorId);
        if(Boolean.TRUE.equals(redisTemplate.hasKey(key))){
            doSendReminderInvalidEvent(ucDoctorId, ucPatientId);
            redisTemplate.delete(key);
        }
    }

    /**
     * 复诊提醒失效工单
     */
    public void doSendReminderInvalidEvent(Long ucDoctorId, Long ucPatientId) {
        log.info("BD回复聊天，失效复诊提醒工单，ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        ReminderInvalidEventMqMsg reminderInvalidEventMqMsg = ReminderInvalidEventMqMsg.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                 .invalidType(4)
                .build();
        mqMessageHandler.sendMsg(doctorAssistantTopic, reminderInvalidEventTag, reminderInvalidEventMqMsg);
    }

    /**
     * 待接诊失效
     */
    public void sendToBeReceivedInvalidEvent(Long ucDoctorId, Long ucPatientId) {
        String key = RedisKeyGenerator.genWorkOrderToBeReceived(ucPatientId, ucDoctorId);
        if(Boolean.TRUE.equals(redisTemplate.hasKey(key))){
            doSendToBeReceivedInvalidEvent(ucDoctorId, ucPatientId);
            redisTemplate.delete(key);
        } else {
            log.info("缓存不存在待接诊工单,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
        }
    }
    /**
     * 待接诊失效
     */
    public void doSendToBeReceivedInvalidEvent(Long ucDoctorId, Long ucPatientId) {
        log.info("BD回复聊天，失效待接诊工单，ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        ToBeReceivedInvalidEventMqMsg toBeReceivedInvalidEventMqMsg = ToBeReceivedInvalidEventMqMsg.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .build();
        toBeReceivedInvalidEventMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.RECEIVED_BD_CONTACT_DOCTOR);
        mqMessageHandler.sendMsg(doctorAssistantTopic, toBeReceivedInvalidEventTag, toBeReceivedInvalidEventMqMsg);
    }


    private void sendIMCommonWorkOrderMsg(ChatRecord record,Integer imType) {
        try {
            UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(record.getFrom());
            if (Objects.equals(userTypeEnum, UserTypeEnum.PATIENT)) {
                sendIMCommonWorkOrderMsg(record.getTo(),imType);
            }
        }catch (Exception e){
            e.printStackTrace();
            log.error("sendIMCommonWorkOrderMsg error:{}",e.getMessage());
        }
    }

    public void sendIMCommonWorkOrderMsg(String assistantPatientGroupId,Integer imType) {
        String key = RedisKeyGenerator.genIMRevocationCommonWorkOrderPool(assistantPatientGroupId);
        String value = stringStringRedisTemplate.opsForValue().get(key);
        if (Objects.isNull(value)){
            return;
        }
        CommonImEventMqMsg commonImEventMqMsg = JSONObject.parseObject(value,CommonImEventMqMsg.class);
        commonImEventMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.PRIVATE_CHAT_REVOKE_ALL_MESSAGE);
        commonImEventMqMsg.setImEventType(imType);
        log.info("BD回复聊天，IM消息处理事件，CommonImEventMqMsg:{}", commonImEventMqMsg);
        mqMessageHandler.sendMsgR(doctorAssistantTopic, workOrderImEventTag, commonImEventMqMsg);
    }

    public boolean isPureLetter(String emUserId) {
        return emUserId != null && emUserId.matches("^[A-Za-z]+$");
    }

    public boolean isPureNumber(String str) {
        return str != null && str.matches("^[0-9]+$");
    }

    private Boolean checkEndStatement(Long ucPatientId, Long ucDoctorId, String content) {
        Boolean flag = Boolean.FALSE;
        if (StrUtil.isEmpty(content)) {
            return flag;
        }
        try {
            log.info("患者私聊结束语判断,ucPatientId:{}, ucDoctorId:{}, content:{}", ucDoctorId, ucPatientId, content);
            CommonResponse<String> response = doctorAssistantFeignClient.chat(String.valueOf(IdWorker.getId()), ucPatientId, ucDoctorId, content, "chatOver");
            if (BooleanUtil.isTrue(response.isSuccess()) && response.getData() != null && response.getData().equals("yes")) {
                flag = Boolean.TRUE;
            }
        } finally {
            StrongGrayRequestContextHolder.clearContext();
        }
        return flag;
    }
}