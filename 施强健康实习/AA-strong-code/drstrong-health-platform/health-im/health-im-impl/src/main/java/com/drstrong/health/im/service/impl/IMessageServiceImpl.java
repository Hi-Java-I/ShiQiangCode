package com.drstrong.health.im.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.constant.ImMsgConstant;
import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.enums.ImAdminEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.ImMsgAiMqMsg;
import com.drstrong.health.common.mq.ImMsgDelaySendMqMsg;
import com.drstrong.health.common.mq.MonitoringGroupMqMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgInspectionRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.request.im.QueryImMsgRequest;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.im.config.AIProperties;
import com.drstrong.health.im.config.ImMsgSettingConfig;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.dto.GroupChatRecordDTO;
import com.drstrong.health.im.domain.dto.PartGroupChatDTO;
import com.drstrong.health.im.domain.message.DirectedMessage;
import com.drstrong.health.im.domain.message.TxtMessageBody;
import com.drstrong.health.im.domain.mongo.*;
import com.drstrong.health.im.domain.vo.ChatRecordDataVO;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.entity.BatchSendMsgRecordEntity;
import com.drstrong.health.im.manager.ImMessageManager;
import com.drstrong.health.im.mapper.BatchSendMsgRecordMapper;
import com.drstrong.health.im.service.IChatReadRecordService;
import com.drstrong.health.im.mq.utils.MqMessageHandler;
import com.drstrong.health.im.service.IGroupService;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.im.service.mongo.IBatchSendMsgRecordMongoService;
import com.drstrong.health.im.service.mongo.IChatReadRecordMongoService;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.model.EffectiveSimpleChatRecord;
import com.drstrong.health.imapi.domain.model.FilterNoResponseEntity;
import com.drstrong.health.imapi.domain.vo.*;
import com.easemob.im.server.model.EMKeyValue;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mongodb.client.result.UpdateResult;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static com.drstrong.health.common.enums.AccountTypeEnum.getUserTypeByAccountType;

/**
 * @description: 发送消息服务实现类
 * @author: xushaohua
 * @date: 2021-8-10
 */
@Slf4j
@Service
public class IMessageServiceImpl implements IMessageService {
    @Autowired
    private IChatReadRecordMongoService chatReadRecordMongoService;
    @Autowired
    private ImMessageManager messageManager;

    @Autowired
    private ImGroupMongoService groupMongoService;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private IChatRecordMongoService chatRecordMongoService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private IBatchSendMsgRecordMongoService sendMsgRecordMongoService;

    @Autowired
    private BatchSendMsgRecordMapper batchSendMsgRecordMapper;

    @Autowired
    private ImGroupMongoService imGroupMongoService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IChatReadRecordService chatReadRecordService;

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private AIProperties aiProperties;

    @Value("${health.im.imMsg-assistant-ai-topic}")
    private String imAssistantAiTopic;

    /**
     * 创建一个限速器，每1秒，产生10个令牌  考虑到其他
     */
    private static RateLimiter batchSendMsgRateLimiter = RateLimiter.create(5, 1, TimeUnit.SECONDS);

    /**
     * 2.2.2 问诊优化修改 2022-1-26上线
     */
    @Value("${health.im.msg.doctorSendHello}")
    private String doctorSendHello;

    /**
     * 2.2.2 问诊优化修改 2022-1-26上线
     */
    @Value("${health.im.msg.adminSendHello}")
    private String adminSendHello;

    private static final String doctorSendHelloText = "您好！很高兴为您提供咨询~请开始描述您的症状和问题吧~";

    @Value("${file.url.prefix}")
    private String pathPrefix;

    /**
     * 定时任务一次处理的数据量
     */
    @Value("${health.im.batchSend.job.num}")
    private int jobHandleNum;

    /**
     * 定时任务 处理多长时间之前的数据
     */
    @Value("${health.im.batchSend.job.hoursAgo}")
    private long hoursAgo;

    @Value("${health.im.private.chat.order.nowMinusSeconds}")
    private long nowMinusSeconds;

    @Value("${health.im.send.scan.switch:0}")
    private String sendSwitch;

    @Value("${im.send.delay.msg.topic}")
    private String imSendDelayMsgTopic;

    @Value("${im.send.delay.msg.tag}")
    private String imSendDelayMsgTag;

    @Resource
    @Qualifier("msgReadAsyncTaskExecutor")
    private Executor groupExecutor;

    /**
     * @see com.drstrong.health.common.enums.AccountTypeEnum (对应的端的数字)
     */
    @Value("${im-message-recall-settings[1]}")
    private String msgRecallSetting1;

    @Value("${im-message-recall-settings[2]}")
    private String msgRecallSetting2;

    @Value("${im-message-recall-settings[3]}")
    private String msgRecallSetting3;

    @Value("${im-message-recall-settings[4]}")
    private String msgRecallSetting4;

    @Value("${health.im.msg.max.num:100}")
    private Integer msgMaxNum;

    @Value("${im.monitoring.group.msg.topic}")
    private String monitoringGroupMsgTopic;

    @Value("${im.monitoring.group.msg.tag}")
    private String monitoringGroupMsgTag;

    @Value("${check.read.switch:false}")
    private boolean checkReadSwitch;

    @Resource
    private ImMsgSettingConfig imMsgSettingConfig;

    private Boolean checkSendSwitch(Integer msgType) {
        log.info("checkSendSwitch[]sendSwitch:{} msgType:{}", sendSwitch, msgType);
        if (Objects.isNull(sendSwitch) || StringUtils.isEmpty(sendSwitch)) {
            return Boolean.TRUE;
        }

        //如果含有配置的msgType，则不发放
        List<Integer> sendList = Arrays.stream(sendSwitch.split(",")).map(Integer::parseInt).collect(Collectors.toList());
        log.info("checkSendSwitch[]sendList:{}", sendList);
        if (sendList.contains(msgType)) {
            return Boolean.FALSE;
        }

        return Boolean.TRUE;
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessage(CustomMessageDTO dto, String emFromUserId) {
        if (dto == null) {
            return CommonResponse.fail("消息体不能为空");
        }
        if (Objects.nonNull(dto.getMsgType()) && Boolean.FALSE.equals(checkSendSwitch(dto.getMsgType()))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }
        if (StrUtil.isEmpty(emFromUserId)) {
            // 用户中心id转环信id
            emFromUserId = getFromEmUserId(dto.getFromType(), dto.getFrom());
        }
        //value转字符串
        Map<String, Object> data = dto.getData();
        Map<String, Object> dataString = dto.getData();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        return sendMsgToEm(dto.getChatType(), emFromUserId, dto.getTo(), String.valueOf(dto.getMsgType()), emKeyValues);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageAndExt(CustomMessageDTO dto, String emFromUserId) {
        if (dto == null) {
            return CommonResponse.fail("消息体不能为空");
        }
        if (Objects.nonNull(dto.getMsgType()) && Boolean.FALSE.equals(checkSendSwitch(dto.getMsgType()))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }
        if (StrUtil.isEmpty(emFromUserId)) {
            // 用户中心id转环信id
            emFromUserId = getFromEmUserId(dto.getFromType(), dto.getFrom());
        }
        //value转字符串
        Map<String, Object> data = dto.getData();
        Map<String, Object> dataString = dto.getData();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        Set<EMKeyValue> extEMKeyValue = EMKeyValue.of(dto.getExtension());
        return sendMsgAndExtToEm(dto.getChatType(), emFromUserId, dto.getTo(), String.valueOf(dto.getMsgType()), emKeyValues, extEMKeyValue);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageWithPatientDoctor(CustomMessagePatientDoctorDTO dto) {
        if (dto == null) {
            return CommonResponse.fail("消息体不能为空");
        }
        if (Objects.nonNull(dto.getMsgType()) && Boolean.FALSE.equals(checkSendSwitch(dto.getMsgType()))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }
        String to = null;
        if (Objects.isNull(dto.getGroupId())) {
            //根据医生和患者id查询群组id
            CommonResponse<String> response = groupService.getGroupIdByOwnerAndPatientId(dto.getDoctorId(), dto.getPatientId());
            to = response.getData();
        }else{
            to = dto.getGroupId();
        }
        if (StringUtils.isBlank(to)) {
            return CommonResponse.fail("根据医生和患者id查询不到群组id");
        }
        // 用户中心id转环信id
        String emFromUserId = getFromEmUserId(dto.getFromType(), dto.getFrom());
        //value转字符串
        Map<String, Object> data = dto.getData();
        Map<String, Object> dataString = dto.getData();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        return sendMsgToEm(dto.getChatType(), emFromUserId, to, String.valueOf(dto.getMsgType()), emKeyValues);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageAndExtWithPatientDoctor(CustomMessagePatientDoctorDTO dto) {
        if (dto == null) {
            return CommonResponse.fail("消息体不能为空");
        }
        if (Objects.nonNull(dto.getMsgType()) && Boolean.FALSE.equals(checkSendSwitch(dto.getMsgType()))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }
        String to = null;
        if (Objects.isNull(dto.getGroupId())) {
            //根据医生和患者id查询群组id
            CommonResponse<String> response = groupService.getGroupIdByOwnerAndPatientId(dto.getDoctorId(), dto.getPatientId());
            to = response.getData();
        }else{
            to = dto.getGroupId();
        }
        if (StringUtils.isBlank(to)) {
            return CommonResponse.fail("根据医生和患者id查询不到群组id");
        }
        // 用户中心id转环信id
        String emFromUserId = getFromEmUserId(dto.getFromType(), dto.getFrom());
        //value转字符串
        Map<String, Object> data = dto.getData();
        Map<String, Object> dataString = dto.getData();
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        Set<EMKeyValue> extKeyValues = EMKeyValue.of(dto.getExtension());
        return sendMsgAndExtToEm(dto.getChatType(), emFromUserId, to, String.valueOf(dto.getMsgType()), emKeyValues, extKeyValues);
    }

    private String getFromEmUserId(UserTypeEnum fromType, String from) {
        if (StringUtils.isEmpty(from)) {
            return CommonConstant.EM_DEFAULT_FROM;
        }
        return UserUtil.getEmUserId(from, fromType);
    }

    @Override
    public void doctorSendHello(Long owner, String groupId, String ucPatientId, String doctorName) {
        String msg = String.format(doctorSendHello, doctorName);
        Map<String, Object> map = new HashMap<>();
        map.put("toPatient", msg);
        map.put("toDoctor", msg);
        map.put("toBd", msg);
        map.put("toDa", msg);
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(map);

        // 用户中心id转环信id
        String emFromUserId = getFromEmUserId(UserTypeEnum.DOCTOR, owner.toString());
        String msgType = String.valueOf(MsgTypeEnum.PATIENT_SCAN_DOCTOR_QR_CODE.getBusinessType());

        messageManager.sendCustomMessageToGroup(emFromUserId, groupId, msgType, emKeyValues);
    }

    @Override
    public void adminSendHello(Long owner, String groupId, String ucPatientId, String doctorName) {
        String msg = String.format(adminSendHello, doctorName);
        Map<String, Object> map = new HashMap<>();
        map.put("toPatient", msg);
        map.put("toDoctor", msg);
        map.put("toBd", msg);
        map.put("toDa", msg);
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(map);
        String msgType = String.valueOf(MsgTypeEnum.PATIENT_SCAN_DOCTOR_QR_CODE.getBusinessType());
        messageManager.sendCustomMessageToGroup(CommonConstant.EM_ADMIN, groupId, msgType, emKeyValues);
    }

    @Override
    public CommonResponse<Void> recommendInvalid(RecommendInvalidDTO recommendInvalidDTO) {
        return chatRecordMongoService.recommendInvalid(recommendInvalidDTO.getMsgId());
    }

    @Override
    public CommonResponse<Void> orderInvalid(OrderInvalidDTO orderInvalidDTO) {
        return chatRecordMongoService.orderInvalid(orderInvalidDTO);
    }


    @Override
    public CommonResponse<Void> updateOfflineCaseMessageData(MessageDadaDTO messageDadaDTO) {
        return chatRecordMongoService.updateOfflineCaseMessageData(messageDadaDTO);
    }


    @Override
    public CommonResponse<Boolean> doctorStartCure(String groupId, Long timestamp) {
        // 查询群组，获取医生id
        ImGroup info = groupMongoService.getGroupInfo(groupId);
        if (info == null) {
            return CommonResponse.fail("群组不存在");
        }
        List<ChatRecord> chatRecords = chatRecordMongoService.listGroupMessagesWithTimestamp(groupId, info.getOwner(), timestamp);
        if (CollectionUtils.isEmpty(chatRecords)) {
            return CommonResponse.success(false);
        }
        // 过滤掉医生给患者定时发送的复诊提醒
        List<Integer> integers = Arrays.asList(MsgTypeEnum.RE_CONSULT_REMIND_TO_PATIENT.getBusinessType());
        List<ChatRecord> filterList = chatRecords.stream()
                .filter(chatRecord -> !integers.contains(chatRecord.getMsgType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filterList)) {
            return CommonResponse.success(false);
        }
        return CommonResponse.success(true);
    }

    @Override
    public CommonResponse<MsgVO> sendCmdMessage(CmdMessageDTO cmdMessageDTO) {
        CommonResponse<MsgVO> result;

        String chatType = cmdMessageDTO.getChatType();
        // 用户中心id转环信id
        String emFromUserId = getFromEmUserId(cmdMessageDTO.getFromType(), cmdMessageDTO.getFrom());
        // 获取自定义消息内容
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(cmdMessageDTO.getData());
        // 获取扩展消息内容，解决flutter客户端接收不到自定义消息内容
        Set<EMKeyValue> extensionSet = EMKeyValue.of(cmdMessageDTO.getExtension());
        // 将extensionSet 判空 初始化
        if (CollectionUtils.isEmpty(extensionSet)) {
            extensionSet = new HashSet<>();
        }
        extensionSet.addAll(emKeyValues);

        if (Constant.EM_CHAT_TYPE.USER.equals(chatType)) {
            // 用户中心id转环信id
            String emToUserId = UserUtil.getEmUserId(cmdMessageDTO.getTo(), cmdMessageDTO.getToType());
            result = messageManager.sendCmdMessageToUser(emFromUserId,
                    emToUserId,
                    String.valueOf(cmdMessageDTO.getAction()),
                    emKeyValues,
                    extensionSet);
        } else if (Constant.EM_CHAT_TYPE.GROUP.equals(chatType)) {
            result = messageManager.sendCmdMessageToGroup(emFromUserId,
                    cmdMessageDTO.getTo(),
                    String.valueOf(cmdMessageDTO.getAction()),
                    emKeyValues,
                    extensionSet);
        } else {
            return CommonResponse.fail("暂不支持其他聊天类型");
        }
        if (!result.isSuccess()) {
            log.error("发送透传消息失败：{}", cmdMessageDTO);
        }
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendCmdMessages(CmdMessageDTO cmdMessageDTO) {
        CommonResponse<MsgVO> result;

        String chatType = cmdMessageDTO.getChatType();
        // 用户中心id转环信id
        String emFromUserId = getFromEmUserId(cmdMessageDTO.getFromType(), cmdMessageDTO.getFrom());
        // 获取自定义消息内容
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(cmdMessageDTO.getData());
        // 获取扩展消息内容，解决flutter客户端接收不到自定义消息内容
        Set<EMKeyValue> extensionSet = EMKeyValue.of(cmdMessageDTO.getExtension());
        // 将extensionSet 判空 初始化
        if (CollectionUtils.isEmpty(extensionSet)) {
            extensionSet = new HashSet<>();
        }
        extensionSet.addAll(emKeyValues);

        if (Constant.EM_CHAT_TYPE.USER.equals(chatType)) {
            // 用户中心id转环信id
            List<String> toUserIds = Arrays.asList(cmdMessageDTO.getTo().split(StrUtil.COMMA));
            Set<String> emUsernames = toUserIds.stream().map(toUserId -> UserUtil.getEmUserId(toUserId, cmdMessageDTO.getToType())).collect(Collectors.toSet());
            result = messageManager.sendCmdMessageToUsers(emFromUserId,
                    emUsernames,
                    String.valueOf(cmdMessageDTO.getAction()),
                    emKeyValues,
                    extensionSet);
        } else if (Constant.EM_CHAT_TYPE.GROUP.equals(chatType)) {
            List<String> toUserIds = Arrays.asList(cmdMessageDTO.getTo().split(","));
            result = messageManager.sendCmdMessageToGroups(emFromUserId,
                    new HashSet<>(toUserIds),
                    String.valueOf(cmdMessageDTO.getAction()),
                    emKeyValues,
                    extensionSet);
        } else {
            return CommonResponse.fail("暂不支持其他聊天类型");
        }
        if (!result.isSuccess()) {
            log.error("发送透传消息失败：{}", cmdMessageDTO);
        }
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToUserByAdmin(Integer userType, Long ucUserId, String content) {
        String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(userType));
        return messageManager.sendTextMessageToUser(CommonConstant.EM_ADMIN, emUserId, content);
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToGroup(String from, String groupId, String content) {
        return messageManager.sendTextMessageToGroup(from, groupId, content);
    }

    @Override
    public CommonResponse<MsgVO> sendImageMessageToGroup(Integer fromUserType, String fromUcUserId, String groupId, String imgUrl) {
        // 获取用的环信id
        String emUserId = UserUtil.getEmUserId(fromUcUserId, UserTypeEnum.getByValue(fromUserType));
        return messageManager.sendImageMessageToGroup(emUserId, groupId, imgUrl);
    }

    @Override
    public CommonResponse<MsgVO> batchSendTextMessageToGroup(String from, String groupId, String content, Map<String, Object> extension) {
        return messageManager.batchSendTextMessageToGroup(from, groupId, content, extension);
    }

    @Override
    public CommonResponse<MsgVO> batchSendImageMessageToGroup(Integer fromUserType, String fromUcUserId, String groupId, String imgUrl, Map<String, Object> extension) {
        // 获取用的环信id
        String emUserId = UserUtil.getEmUserId(fromUcUserId, UserTypeEnum.getByValue(fromUserType));
        return messageManager.batchSendImageMessageToGroup(emUserId, groupId, imgUrl, extension);
    }

    @Override
    public CommonResponse<List<BatchMsgVO>> batchSendMessageToGroups(Integer fromUserType, String fromUcUserId, Set<String> groupIds, String content, MsgTypeEnum msgTypeEnum, Map<String, Object> extension) {
        // 获取用的环信id
        String emUserId = UserUtil.getEmUserId(fromUcUserId, UserTypeEnum.getByValue(fromUserType));
        return messageManager.batchSendMessageToGroups(emUserId, groupIds, content, msgTypeEnum, extension);
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAdmin(String groupId, String content) {
        return messageManager.sendTextMessageToGroup(CommonConstant.EM_ADMIN, groupId, content);
    }

    @Override
    public CommonResponse<MsgVO> sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin(SendNoDisturbingMsgDTO sendNoDisturbingMsgDTO) {
        log.info("sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin param:{}", sendNoDisturbingMsgDTO);
        LocalDateTime currentTime = LocalDateTime.now();
        long delaySeconds;
        ImMsgDelaySendMqMsg imMsgDelaySendMqMsg = BeanUtil.copyProperties(sendNoDisturbingMsgDTO, ImMsgDelaySendMqMsg.class);
        if (Objects.nonNull(sendNoDisturbingMsgDTO.getNoDisturbingStartTime()) && Objects.nonNull(sendNoDisturbingMsgDTO.getNoDisturbingEndTime()) &&
                (currentTime.getHour() >= sendNoDisturbingMsgDTO.getNoDisturbingStartTime() || currentTime.getHour() < sendNoDisturbingMsgDTO.getNoDisturbingEndTime())) {
            //延迟消息发送
            LocalDateTime targetTime = null;
            if (currentTime.getHour() >= sendNoDisturbingMsgDTO.getNoDisturbingStartTime()) {
                targetTime = currentTime.plusDays(1).withHour(sendNoDisturbingMsgDTO.getNoDisturbingEndTime()).withMinute(0).withSecond(0);
            } else if (currentTime.getHour() < sendNoDisturbingMsgDTO.getNoDisturbingEndTime()) {
                targetTime = currentTime.withHour(sendNoDisturbingMsgDTO.getNoDisturbingEndTime()).withMinute(0).withSecond(0);
            }
            delaySeconds = ChronoUnit.SECONDS.between(currentTime, targetTime);
            delaySeconds += new Random().nextInt(60 * 30);
            log.info("sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin targetTime:{}, delaySeconds:{}", targetTime, delaySeconds);
            if (delaySeconds >= 0) {
                mqMessageHandler.sendSelfDefineDelayMsg(imSendDelayMsgTopic, imSendDelayMsgTag, delaySeconds, imMsgDelaySendMqMsg);
            }
        } else {
            this.sendSignForTipMsg(imMsgDelaySendMqMsg);
        }
        return CommonResponse.success();
    }

    @Override
    public void sendSignForTipMsg(ImMsgDelaySendMqMsg imMsgDelaySendMqMsg) {
        if (Objects.isNull(imMsgDelaySendMqMsg.getGroupId()) || com.drstrong.health.common.utils.StringUtils.isEmpty(imMsgDelaySendMqMsg.getMsg())) {
            return;
        }
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = this.sendTextMessageToGroupWithGroupIdByAdmin(imMsgDelaySendMqMsg.getGroupId(), imMsgDelaySendMqMsg.getMsg());
            if (StringUtil.isNotBlank(imMsgDelaySendMqMsg.getCallBackUrl())) {
                //回调
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                Map<String, Object> payload = new HashMap<>();
                payload.put("businessJSON", imMsgDelaySendMqMsg.getBusinessJSON());
                payload.put("msgId", msgVOCommonResponse.getData().getMsgId());
                String url = imMsgDelaySendMqMsg.getCallBackUrl();
                HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
                restTemplate.postForEntity(url, requestEntity, Void.class);
                log.info("sendSignForTipMsg imMsgDelaySendMqMsg:{}", JSONObject.toJSON(imMsgDelaySendMqMsg));
            }
        } catch (Exception e) {
            log.error("sendSignForTipMsg imMsgDelaySendMqMsg:{}", JSONObject.toJSON(imMsgDelaySendMqMsg), e);
        }
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToGroupWithPdByAdmin(Long ucDoctorId, Long ucPatientId, String content) {
        //根据医生和患者id查询群组id
        CommonResponse<String> response = groupService.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        String groupId = response.getData();
        if (StringUtils.isBlank(groupId)) {
            return CommonResponse.fail("根据医生和患者id查询不到群组id");
        }
        return messageManager.sendTextMessageToGroup(CommonConstant.EM_ADMIN, groupId, content);
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToAssistantByAdmin(Long ucUserId, String content) {
        return sendTextMessageToUserByAdmin(UserTypeEnum.ASSISTANT.getValue(), ucUserId, content);
    }

    /**
     * 发送消息到环信
     *
     * @param chatType
     * @param from
     * @param to
     * @param msgType
     * @param emKeyValues
     * @return
     */
    private CommonResponse<MsgVO> sendMsgToEm(String chatType, String from, String to, String msgType, Set<EMKeyValue> emKeyValues) {
        CommonResponse<MsgVO> result;
        //如果发送者为空，使用默认值admin。发送消息时如果有from属性且该值为null，会发送失败
        if (StringUtils.isBlank(from)) {
            log.info("sendCustomMessage from is null, use default value:{}, to:{} content:{}", CommonConstant.EM_DEFAULT_FROM, to, emKeyValues);
            from = CommonConstant.EM_DEFAULT_FROM;
        }
        if (Constant.EM_CHAT_TYPE.USER.equals(chatType)) {
            result = messageManager.sendCustomMessageToUser(from, to, msgType, emKeyValues);
        } else if (Constant.EM_CHAT_TYPE.GROUP.equals(chatType)) {
            result = messageManager.sendCustomMessageToGroup(from, to, msgType, emKeyValues);
        } else {
            return CommonResponse.fail("暂不支持其他聊天类型");
        }
        return result;
    }

    private CommonResponse<MsgVO> sendMsgAndExtToEm(String chatType, String from, String to, String msgType, Set<EMKeyValue> emKeyValues, Set<EMKeyValue> extEMKeyValue) {
        CommonResponse<MsgVO> result;
        //如果发送者为空，使用默认值admin。发送消息时如果有from属性且该值为null，会发送失败
        if (StringUtils.isBlank(from)) {
            log.info("sendCustomMessage from is null, use default value:{}, to:{} content:{}", CommonConstant.EM_DEFAULT_FROM, to, emKeyValues);
            from = CommonConstant.EM_DEFAULT_FROM;
        }
        if (Constant.EM_CHAT_TYPE.USER.equals(chatType)) {
            result = messageManager.sendCustomMessageAndExtToUser(from, to, msgType, emKeyValues, extEMKeyValue);
        } else if (Constant.EM_CHAT_TYPE.GROUP.equals(chatType)) {
            result = messageManager.sendCustomMessageAndExtToGroup(from, to, msgType, emKeyValues, extEMKeyValue);
        } else {
            return CommonResponse.fail("暂不支持其他聊天类型");
        }
        return result;
    }

    @Override
    public CommonResponse<PageResult<ChatRecordVO>> getGroupChatRecord(Long userId, Integer identityType, GroupChatRecordDTO dto) {
        // 确认用户在该群聊中 才能获取聊天记录  并获取用户加入群聊的时间(这里兼容了 BD 管理层查看的场景)
        CommonResponse<Map<String, Object>> vo = groupService.getJoinGroupTimeWithBdManagement(userId, dto.getGroupId(), identityType);
        if (vo.isSuccess() && vo.getData() != null && vo.getData().get("joinTime") != null) {
            // 从mongo中获取聊天记录  过滤条件为=groupId，<msgId, >加入群聊时间
            PageResult<ChatRecordVO> chatRecord = chatRecordMongoService.getChatRecord(dto
                    , (Date) vo.getData().get("joinTime"), (Integer) vo.getData().get("groupType"));
            //标记群聊已读未读,忽略BD管理层查看的场景
            if (Boolean.TRUE.equals(vo.getData().get("ignoreUserIdCheck"))) {
                return CommonResponse.success(chatRecord);
            }
            chatReadRecordService.fillMsgReaderInfo(chatRecord.getList());
            return CommonResponse.success(chatRecord);
        }
        return CommonResponse.fail(vo.getMsg());
    }


    @Override
    public CommonResponse<PageResult<ChatRecordVO>> getGroupChatRecordNoCheckJoin(Long userId, Integer identityType, GroupChatRecordDTO dto) {
        //不校验是否加入群聊
        PrivateGroupMemberInfoVO groupInfo = groupService.getGroupInfo(dto.getGroupId());
        if (Objects.isNull(groupInfo)){
            return CommonResponse.success();
        }
        // 从mongo中获取聊天记录  过滤条件为=groupId，<msgId, >加入群聊时间
        PageResult<ChatRecordVO> chatRecord = chatRecordMongoService.getChatRecord(dto
                , null, groupInfo.getGroupType());
        //标记群聊已读未读
        chatReadRecordService.fillMsgReaderInfo(chatRecord.getList());
        return CommonResponse.success(chatRecord);
    }

    @Override
    public List<ChatRecordVO> getRecentGroupChatRecord(Long doctorUcId, Long patientUcId) {
        CommonResponse<PatientGroupChatIdDTO> patientGroupChatIdDTOCommonResponse = groupService.getPatientGroupIdByUcPatientIdAndUcDoctorId(patientUcId, doctorUcId, Constant.GROUP_TYPE.DOCTOR_TO_PATIENT);
        if (Objects.isNull(patientGroupChatIdDTOCommonResponse) || Objects.isNull(patientGroupChatIdDTOCommonResponse.getData())) {
            return Lists.newArrayList();
        }
        ImGroup imGroup = imGroupMongoService.getGroupInfo(patientGroupChatIdDTOCommonResponse.getData().getGroupId());
        List<ChatRecordVO> chatRecordVOS = chatRecordMongoService.getRecentGroupChatRecord(patientGroupChatIdDTOCommonResponse.getData().getGroupId());
        for (ChatRecordVO chatRecordVO : chatRecordVOS) {
            chatRecordVO.setFromIdentityType(imGroup.getGroupMembers().stream().filter(s -> chatRecordVO.getFrom().contains(s.getUserId().toString())).map(GroupMember::getIdentityType).findFirst().orElse(null));
        }
        return chatRecordVOS;
    }

    @Override
    public CommonResponse<PageResult<ChatRecordVO>> getUserChatRecord(Integer page, Integer pageSize, String from, String lastMsgId) {
        Long userId = UserUtil.getUserId();
        Integer identityType = UserUtil.getIdentityType();
        String to = UserUtil.getEmUserId(userId, UserTypeEnum.getByValue(identityType));
        PageResult<ChatRecordVO> userChatRecord = chatRecordMongoService.getUserChatRecord(page, pageSize, lastMsgId, from, to);
        return CommonResponse.success(userChatRecord);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToUserByAdmin(Integer userType, Long ucUserId, String msgType, Map<String, Object> content) {
        //value转字符串
        Map<String, Object> dataString = content;
        for (Map.Entry<String, Object> entry : content.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        //用户中心id转环信id
        String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(userType));
        return messageManager.sendCustomMessageToUser(CommonConstant.EM_ADMIN, emUserId, msgType, emKeyValues);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToGroupByAdmin(String groupId, String msgType, Map<String, Object> content) {

        if (Objects.nonNull(msgType) && Boolean.FALSE.equals(checkSendSwitch(Integer.valueOf(msgType)))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }
        //value转字符串
        Map<String, Object> dataString = content;
        for (Map.Entry<String, Object> entry : content.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        return messageManager.sendCustomMessageToGroup(CommonConstant.EM_ADMIN, groupId, msgType, emKeyValues);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByAdmin(String groupId, String msgType, Map<String, Object> bodyMap, Map<String, Object> extMap) {
        if (Objects.nonNull(msgType) && Boolean.FALSE.equals(checkSendSwitch(Integer.valueOf(msgType)))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }
        //value转字符串
        Map<String, Object> bodyString = bodyMap;
        for (Map.Entry<String, Object> entry : bodyMap.entrySet()) {
            bodyString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> bodyEMKeyValue = EMKeyValue.of(bodyString);
        Set<EMKeyValue> extEMKeyValue = EMKeyValue.of(extMap);
        return messageManager.sendCustomMessageAndExtToGroup(CommonConstant.EM_ADMIN, groupId, msgType, bodyEMKeyValue, extEMKeyValue);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToGroupWithPdByAdmin(Long ucDoctorId, Long ucPatientId, String msgType, Map<String, Object> content) {
        //根据医生和患者id查询群组id
        CommonResponse<String> response = groupService.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        String groupId = response.getData();
        if (StringUtils.isBlank(groupId)) {
            return CommonResponse.fail("根据医生和患者id查询不到群组id");
        }
        // 处理客户端接口消息异常情况，将消息map中非字符串类型转字符串，
        Set<EMKeyValue> emKeyValues = handleMsgContent(content);
        return messageManager.sendCustomMessageToGroup(CommonConstant.EM_ADMIN, groupId, msgType, emKeyValues);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(Long ucPatientId, String msgType, Map<String, Object> content) {
        //根据医生和患者id查询群组id
        CommonResponse<String> response = groupService.getPatientToPlatformGroupIdByOwner(ucPatientId);
        String groupId = response.getData();
        if (StringUtils.isBlank(groupId)) {
            return CommonResponse.fail("根据医生和患者id查询不到群组id");
        }
        // 处理客户端接口消息异常情况，将消息map中非字符串类型转字符串，
        Set<EMKeyValue> emKeyValues = handleMsgContent(content);
        return messageManager.sendCustomMessageToGroup(CommonConstant.EM_ADMIN, groupId, msgType, emKeyValues);
    }

    private Set<EMKeyValue> handleMsgContent(Map<String, Object> content) {
        for (Map.Entry<String, Object> entry : content.entrySet()) {
            content.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        return EMKeyValue.of(content);
    }


    @Override
    public CommonResponse<Boolean> doctorIsSendMsgWithTime(String groupId, Long startTime, Long endTime) {
        // 查询群组，获取医生id
        ImGroup info = groupMongoService.getGroupInfo(groupId);
        if (info == null) {
            return CommonResponse.fail("群组不存在");
        }
        List<ChatRecord> chatRecords = chatRecordMongoService.listGroupMessagesWithTime(groupId, info.getOwner(), startTime, endTime);
        if (CollectionUtils.isEmpty(chatRecords)) {
            return CommonResponse.success(false);
        }
        // 过滤掉医生给患者定时发送的复诊提醒和问诊结束，这两种类型的消息是以医生的身份发送的
        List<Integer> integers = Arrays.asList(MsgTypeEnum.RE_CONSULT_REMIND_TO_PATIENT.getBusinessType(),
                MsgTypeEnum.CONSULT_END.getBusinessType());
        List<ChatRecord> filterList = chatRecords.stream()
                .filter(chatRecord -> !integers.contains(chatRecord.getMsgType()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filterList)) {
            return CommonResponse.success(false);
        }
        return CommonResponse.success(true);
    }

    @Override
    public void doctorSendHelloText(Long owner, String groupId) {
        // 医生id没有前缀  不需要转化
        messageManager.sendTextMessageToGroup(String.valueOf(owner), groupId, doctorSendHelloText);
    }

    @Override
    public List<ChatRecordVO> getByMsgId(List<Long> msgIdList) {
        return chatRecordMongoService.listVOByMsgIds(msgIdList);
    }

    @Override
    public ChatRecordVO getChatRecordByMsgId(Long msgId) {
        List<ChatRecordVO> msgs = getByMsgId(Collections.singletonList(msgId));
        if (CollectionUtil.isEmpty(msgs)) {
            return null;
        }
        return msgs.get(0);
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByDoctorAssistant(String groupId, String content) {
        return messageManager.sendTextMessageToGroup(CommonConstant.EM_DOCTOR_ASSISTANT_ADMIN, groupId, content);
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToGroupWithGroupIdByAIAssistant(String groupId, String content) {
        return messageManager.sendTextMessageToGroup(ImAdminEnum.AI_ASSISTANT_ADMIN.getValue(), groupId, content);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToGroupWithGroupIdByAIAssistant(String from, String groupId, String msgType, Map<String, Object> content) {
        if (StrUtil.equals(from, ImAdminEnum.AI_ASSISTANT.getValue())) {
            content.putAll(buildSettingBodyMap());
        }
        Map<String, Object> dataString = content;
        for (Map.Entry<String, Object> entry : content.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        if (StrUtil.isEmpty(from)) {
            from = ImAdminEnum.AI_ASSISTANT_ADMIN.getValue();
        }
        if (StrUtil.equals(from, ImAdminEnum.AI_ASSISTANT.getValue())) {
            //AI消息免打扰
            Set<EMKeyValue> extEMKeyValue = EMKeyValue.of(buildSettingExtMap());
            return messageManager.sendCustomMessageAndExtToGroup(from, groupId, msgType, emKeyValues, extEMKeyValue);
        }
        return messageManager.sendCustomMessageToGroup(from, groupId, msgType, emKeyValues);
    }

    @Override
    public CommonResponse<MsgVO> sendTextMessageToGroupWithPdByDoctorAssistant(Long ucDoctorId, Long ucPatientId, String content) {
        //根据医生和患者id查询群组id
        CommonResponse<String> response = groupService.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        String groupId = response.getData();
        if (StringUtils.isBlank(groupId)) {
            return CommonResponse.fail("根据医生和患者id查询不到群组id");
        }
        return messageManager.sendTextMessageToGroup(CommonConstant.EM_DOCTOR_ASSISTANT_ADMIN, groupId, content);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageToGroupByDoctorAssistant(String groupId, String msgType, Map<String, Object> content) {
        if (Objects.nonNull(msgType) && Boolean.FALSE.equals(checkSendSwitch(Integer.valueOf(msgType)))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }

        //value转字符串
        Map<String, Object> dataString = content;
        for (Map.Entry<String, Object> entry : content.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        return messageManager.sendCustomMessageToGroup(CommonConstant.EM_DOCTOR_ASSISTANT_ADMIN, groupId, msgType, emKeyValues);
    }

    @Override
    public CommonResponse<MsgVO> sendCustomMessageAndExtToGroupByDoctorAssistant(String groupId, String msgType, Map<String, Object> bodyMap, Map<String, Object> extMap) {
        if (Objects.nonNull(msgType) && Boolean.FALSE.equals(checkSendSwitch(Integer.valueOf(msgType)))) {
            log.warn("限制发放");
            return CommonResponse.success(new MsgVO("1"));
        }

        //value转字符串
        Map<String, Object> dataString = bodyMap;
        for (Map.Entry<String, Object> entry : bodyMap.entrySet()) {
            dataString.put(entry.getKey(), String.valueOf(entry.getValue()));
        }
        Set<EMKeyValue> emKeyValues = EMKeyValue.of(dataString);
        Set<EMKeyValue> extEMKeyValue = EMKeyValue.of(extMap);
        return messageManager.sendCustomMessageAndExtToGroup(CommonConstant.EM_DOCTOR_ASSISTANT_ADMIN, groupId, msgType, emKeyValues, extEMKeyValue);
    }

    @Override
    public List<NormalMessageVO> getGroupLastLimitChatRecords(GroupLastLimitChatRecordDTO dto) {
        List<ChatRecord> chatRecords = chatRecordMongoService.getGroupLastLimitChatRecords(dto);
        return chatRecords.stream().map(chatRecord -> {
            String from = chatRecord.getFrom();
            String groupId = dto.getGroupId();
            Date date = chatRecord.getDate();
            Map<String, Object> body = chatRecord.getPayload().getBodies().get(0);
            Object msg = body.getOrDefault("msg", "");
            String type = (String) body.getOrDefault("type", "");
            String url = (String) body.getOrDefault("url", "");
            Object audioLength = body.getOrDefault("length", 0);
            // 如果环信的自定义消息类型，type转成消息业务类型编码
            if ("custom".equals(type)) {
                type = String.valueOf(chatRecord.getMsgType());
            }
            NormalMessageVO normalMessageVO = new NormalMessageVO();
            normalMessageVO.setUsername(from);
            normalMessageVO.setRoleId(UserUtil.getUcUserTypeByEmUserId(from).getValue());
            normalMessageVO.setType(type);
            normalMessageVO.setContent(msg.toString());
            normalMessageVO.setUrl(getFileUrl(url, groupId));
            normalMessageVO.setDuration(Integer.valueOf(audioLength.toString()));
            normalMessageVO.setCreateTime(DateUtil.format(date, "yyyy-MM-dd HH:mm:ss"));
            normalMessageVO.setMsgId(chatRecord.getMsgId() + "");

            return normalMessageVO;
        }).collect(Collectors.toList());
    }

    /**
     * 得到文件url
     * 可能获取到未上传七牛云前的环信聊天文件，这里返回的url为最终七牛云的url
     *
     * @return {@link String}
     */
    private String getFileUrl(String url, String groupId) {
        if (StringUtils.isBlank(url)) {
            return StringUtils.EMPTY;
        }
        if (!url.startsWith(pathPrefix)) {
            // 环信文件url
            int beginIndex = url.indexOf("/");
            for (int i = 0; i < 2; i++) {
                beginIndex = url.indexOf("/", beginIndex + 1);
            }
            return beginIndex >= 0 ? pathPrefix + "/chat/" + groupId + url.substring(beginIndex) : url;
        }
        return url;
    }


    @Override
    public ChatRecordDataVO getGroupChatByIdAndDate(PartGroupChatDTO partGroupChatDTO) {
        ChatRecordDataVO vo = new ChatRecordDataVO();
        List<ChatRecordVO> list = chatRecordMongoService.getPartRecordByIdAndTime(partGroupChatDTO);
        //标记群聊已读未读
        chatReadRecordService.fillMsgReaderInfo(list);
        vo.setChatRecordVoList(list);
        return vo;
    }

    @Override
    public CommonResponse<Void> batchSendMsg(BatchSendMsgDTO message) {
        // 参数校验
        if (!checkBatchSendMessageParam(message)) {
            log.error("/batch/sendMsg batchSendMsg 群发消息参数异常，message={}", message);
            return CommonResponse.fail("群发消息参数异常");
        }
        // 入库插入mongo前校验
        if (sendMsgRecordMongoService.countByRequestSerialNum(message.getRequestSerialNum()) > 0) {
            log.info("/batch/sendMsg batchSendMsg 已处理该请求，requestSerialNum={},直接结束", message.getRequestSerialNum());
            return CommonResponse.success();
        }

        // 开始处理发送逻辑  单独开启一个线程处理
        Thread thread = new Thread(() -> {
            // 处理创建群聊
            handleCreatePrivateGroups(message);

            AssertUtils.notTrue(CollectionUtil.isEmpty(message.getGroupIds()), "/batch/sendMsg batchSendMsg 待发送列表为空");

            // 批量入库插入mongo
            List<BatchSendMsgRecord> records = saveSendMsgInfos(message);

            // 设置参数  情况groupIds释放内存
            Set<String> groupIdMsgTypeSet = records.stream().map(i -> i.getGroupId() + CommonConstant.UNDERLINE_SEPARATOR
                    + i.getMsgType()).collect(Collectors.toSet());
            message.setGroupIdMsgTypeSet(groupIdMsgTypeSet);
            message.setGroupIds(null);

            batchSendMsgImpl(message, true);
        });
        thread.setName(message.getRequestSerialNum() + "异步处理发送线程");
        thread.start();
        return CommonResponse.success();
    }

    private void handleCreatePrivateGroups(BatchSendMsgDTO message) {
        if (CollectionUtil.isEmpty(message.getCreatePrivateGroupDTOS())) {
            return;
        }
        // 开始处理创建私聊群
        List<CreatePrivateGroupDTO> createParams = message.getCreatePrivateGroupDTOS();
        log.info("/batch/sendMsg batchSendMsg 开始创建私聊群 size={}", createParams.size());
        List<String> createSuccessGroupIds = new ArrayList<>();
        List<CreatePrivateGroupDTO> failParams = new ArrayList<>();
        for (CreatePrivateGroupDTO createParam : createParams) {
            try {
                CommonResponse<CreatPrivateGroupVO> response = groupService.createPrivateGroup(createParam);
                if (response.isSuccess() && response.getData() != null) {
                    // 记录成功
                    createSuccessGroupIds.add(response.getData().getGroupId());
                } else {
                    // 记录失败
                    failParams.add(createParam);
                }
            } catch (Exception e) {
                // 记录失败
                failParams.add(createParam);
                log.error("/batch/sendMsg batchSendMsg 创建私聊群异常", e);
            }
        }
        log.info("/batch/sendMsg batchSendMsg 创建私聊群成功{}个, groupIds={}", createSuccessGroupIds.size(), createSuccessGroupIds);
        if (failParams.size() > 0) {
            log.error("/batch/sendMsg batchSendMsg 创建私聊群失败{}个, 失败参数：{}", failParams.size(), failParams);
        }
        // 将创建成功的私聊群id放入参数中
        message.getGroupIds().addAll(createSuccessGroupIds);
        message.setCreateGroupIds(createSuccessGroupIds);
    }

    @Override
    public boolean batchSendMsgJob() {
        String key = RedisKeyGenerator.genBatchSendMsgJob();
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 10, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.error("batchSendMsgJob /batch/sendMsg batchSendMsg 当前定时任务正在处理中，请稍后再试, redisKey={}", key);
            return false;
        }

        // 查询mongo 获取需要处理的数据
        try {
            // 查询24小时前现在未发送成功的任务 一次查询 jobHandleNum 数量处理
            long minTimestamp = System.currentTimeMillis() - hoursAgo * 60 * 60 * 1000;
            List<BatchSendMsgRecord> records = sendMsgRecordMongoService
                    .getByMinCreatedAtAndNeStatusAndLimit(CommonConstant.BATCH_SEND_SUCCESS, minTimestamp, jobHandleNum);
            if (CollectionUtils.isEmpty(records)) {
                log.info("batchSendMsgJob /batch/sendMsg batchSendMsg 未查询到需要处理的数据，结束任务");
                return true;
            }

            Map<Boolean, List<BatchSendMsgRecord>> recordMap = records.stream().collect(Collectors.partitioningBy(record -> ObjectUtil.isNull(record.getParams())));
            for (Map.Entry<Boolean, List<BatchSendMsgRecord>> entry : recordMap.entrySet()) {
                List<BatchSendMsgRecord> recordList = entry.getValue();
                if (CollUtil.isEmpty(recordList)) {
                    continue;
                }
                if (BooleanUtil.isFalse(entry.getKey())) {
                    Map<String, List<BatchSendMsgRecord>> map = recordList.stream()
                            .collect(Collectors.groupingBy(BatchSendMsgRecord::getRequestSerialNum));
                    log.info("batchSendMsgJob /batch/sendMsg batchSendMsg 查询出{}条数据需要补偿处理, 包含请求批次数量：{}"
                            , records.size(), map.size());
                    for (Map.Entry<String, List<BatchSendMsgRecord>> batchKey : map.entrySet()) {
                        List<BatchSendMsgRecord> singleRecordList = batchKey.getValue();
                        BatchSendMsgDTO params = null;
                        if (!CollectionUtils.isEmpty(singleRecordList)) {
                            try {
                                // 构造本批次的参数
                                params = singleRecordList.get(0).getParams();
                                Set<String> groupIdMsgTypeSet = singleRecordList.stream().map(i -> i.getGroupId() + CommonConstant.UNDERLINE_SEPARATOR
                                        + i.getMsgType()).collect(Collectors.toSet());
                                params.setGroupIdMsgTypeSet(groupIdMsgTypeSet);
                                params.setGroupIds(null);
                                // 开始按批次处理  不需要清理redisKey
                                batchSendMsgImpl(params, false);
                            } catch (Exception e) {
                                log.error("batchSendMsgJob /batch/sendMsg batchSendMsg 批量处理失败 requestSerialNum={}", params.getRequestSerialNum());
                            }
                        }
                    }
                } else {
                    // 单条记录处理
                    log.info("定时任务处理群发失败消息");
                    batchSendMsgImpl(recordList);
                }
            }
            return true;
        } finally {
            redisTemplate.delete(key);
        }

    }

    @Override
    public CommonResponse<Void> insertBatchSendRecord(Long ucUserId, Integer groupType, Integer sendType, Integer sendNum, String contacts, String content, String imgUrl, String requestSerialNum) {
        BatchSendMsgRecordEntity entity = new BatchSendMsgRecordEntity();
        entity.setUcUserId(ucUserId);
        entity.setGroupType(groupType);
        entity.setSendType(sendType);
        entity.setSendNum(sendNum);
        entity.setContacts(contacts);
        entity.setContent(content == null ? "" : content);
        entity.setImgUrl(imgUrl == null ? "" : imgUrl);
        entity.setRequestSerialNum(requestSerialNum);
        batchSendMsgRecordMapper.insertRecord(entity);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<List<BatchSendMsgInfoVO>> getBatchSendRecordByUcUserId(Long ucUserId) {
        LambdaQueryWrapper<BatchSendMsgRecordEntity> queryWrapper = Wrappers.<BatchSendMsgRecordEntity>lambdaQuery()
                .eq(BatchSendMsgRecordEntity::getUcUserId, ucUserId)
                .orderByDesc(BatchSendMsgRecordEntity::getCreatedAt);
        List<BatchSendMsgRecordEntity> entityList = batchSendMsgRecordMapper.selectList(queryWrapper);
        List<BatchSendMsgInfoVO> list = new ArrayList<>();
        if (!entityList.isEmpty()) {
            entityList.forEach(l -> {
                BatchSendMsgInfoVO vo = new BatchSendMsgInfoVO();
                BeanUtils.copyProperties(l, vo);
                list.add(vo);
            });
        }
        return CommonResponse.success(list);
    }

    @Override
    public CommonResponse<Integer> getBatchSendingRecordByUniqueId(String requestSerialNum) {
        long count = sendMsgRecordMongoService.countAlreadySendByRequestSerialNum(requestSerialNum, 0);
        return CommonResponse.success((int) count);
    }

    @Override
    public CommonResponse<BatchSendMsgInfoVO> getBatchSendDetailById(Long batchSendId, Long ucUserId) {
        LambdaQueryWrapper<BatchSendMsgRecordEntity> queryWrapper = Wrappers.<BatchSendMsgRecordEntity>lambdaQuery()
                .eq(BatchSendMsgRecordEntity::getId, batchSendId)
                .eq(BatchSendMsgRecordEntity::getUcUserId, ucUserId);
        BatchSendMsgRecordEntity entity = batchSendMsgRecordMapper.selectOne(queryWrapper);
        BatchSendMsgInfoVO vo = new BatchSendMsgInfoVO();
        BeanUtils.copyProperties(entity, vo);
        return CommonResponse.success(vo);
    }

    @Override
    public CommonResponse<Boolean> bdWhetherReplyMessage(String groupId, Long bdUcId, Long startTime, Long endTime) {
        String emUserId = UserUtil.getEmUserId(bdUcId, UserTypeEnum.ASSISTANT);
        List<ChatRecord> chatRecords = chatRecordMongoService.listGroupMessagesWithTime(groupId, emUserId, startTime, endTime, null);
        return CommonResponse.success(CollectionUtils.isEmpty(chatRecords));
    }


    @Override
    public CommonResponse<Boolean> getMessageFromBDOrDA(String groupId) {
        Instant instant = Instant.now().minus(nowMinusSeconds, ChronoUnit.SECONDS);
        Timestamp timestamp = Timestamp.from(instant);
        Boolean result = chatRecordMongoService.getMessageFromBDOrDA(groupId, timestamp.getTime());
        return CommonResponse.success(result);
    }


    @Value(value = "${health.im.rocketmq.delay-seconds.private-chat-work-order-doctor}")
    private Long privateChatWorkOrderDelayDoctorSeconds;

    @Override
    public CommonResponse<Boolean> getMessageFromBDOrDAForDoctorWork(String groupId) {
        Instant instant = Instant.now().minus(privateChatWorkOrderDelayDoctorSeconds, ChronoUnit.SECONDS);
        Timestamp timestamp = Timestamp.from(instant);
        Boolean result = chatRecordMongoService.getMessageFromBDOrDA(groupId, timestamp.getTime());
        return CommonResponse.success(result);
    }

    @Override
    public CommonResponse<String> batchAsyncSendMessage(BatchSendMessageDTO dto) {
        Long ucUserId = dto.getUcUserId();
        Integer identityType = dto.getIdentityType();
        String requestSerialNum = dto.getRequestSerialNum();
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("ucUserId不能为空");
        Ensure.that(identityType).isNotNull().orThrowParameterException("发送人类型不能为空");
        if (StrUtil.isEmpty(requestSerialNum)) {
            return CommonResponse.fail("请求编码不能为空");
        }
        List<AsyncBatchSendMsgDTO> asyncMsgList = dto.getAsyncMsgList();
        if (CollUtil.isEmpty(asyncMsgList)) {
            return CommonResponse.fail("消息列表不能为空");
        }
        String key = RedisKeyGenerator.genCheckRepeatBatchSendMsgKey(requestSerialNum);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 20, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在处理中，请稍后再试, redisKey={}", key);
            return CommonResponse.fail("当前正在处理中，请稍后再试");
        }
        try {
            // 入库插入mongo前校验
            if (sendMsgRecordMongoService.countByRequestSerialNum(requestSerialNum) > 0) {
                log.info("batch/asyncSendMessage batchAsyncSendMessage 已处理该请求，requestSerialNum={},直接结束", requestSerialNum);
                return CommonResponse.success();
            }
            ThreadUtil.execAsync(() -> {
                asyncBatchSendMsg(asyncMsgList, requestSerialNum);
            });
        } finally {
            redisTemplate.delete(key);
        }
        return CommonResponse.success(requestSerialNum);
    }

    @Override
    public CommonResponse<List<BatchSendMsgRecordVO>> getBatchSendMsgRecord(QueryBatchSendMsgDTO request) {
        List<BatchSendMsgRecord> batchSendMsgRecord = sendMsgRecordMongoService.getBatchSendMsgRecord(request);
        if (CollUtil.isEmpty(batchSendMsgRecord)) {
            return CommonResponse.success(Collections.emptyList());
        }
        List<BatchSendMsgRecordVO> batchSendMsgRecordVOS = BeanUtil.copyToList(batchSendMsgRecord, BatchSendMsgRecordVO.class);
        return CommonResponse.success(batchSendMsgRecordVOS);
    }

    private void asyncBatchSendMsg(List<AsyncBatchSendMsgDTO> dtoList, String batchUniqueCode) {

        dtoList = dtoList.stream().peek(dto -> dto.setRequestSerialNum(batchUniqueCode)).collect(Collectors.toList());

        // 批量入库插入mongo im_batch_send_msg_record
        batchSaveBatchSendMsgRecord(dtoList);

        //处理发送，更新msgId
        List<BatchSendMsgRecord> records = sendMsgRecordMongoService.getRecordBySerialNum(batchUniqueCode);
        if (CollUtil.isEmpty(records)) {
            log.warn("批量发送记录查询为空,batchUniqueCode{}", batchUniqueCode);
            return;
        }
        batchSendMsgImpl(records);
    }

    private void batchSendMsgImpl(List<BatchSendMsgRecord> records) {
        //发送消息
        CommonResponse<MsgVO> msgResp = null;
        Map<String, Object> extension = new HashMap<>();
        extension.put(CommonConstant.SEND_TYPE, CommonConstant.SEND_TYPE_BATCH_SEND);

        int successCount = 0;
        int failCount = 0;

        for (BatchSendMsgRecord record : records) {
            try {
                //令牌桶限速
                double acquire = batchSendMsgRateLimiter.acquire();
                String fromEmUserId = record.getFromEmUserId();
                if (MsgTypeEnum.TXT.getBusinessType().equals(record.getMsgType()) && StringUtils.isNotEmpty(record.getMsgContent())) {
                    msgResp = this.batchSendTextMessageToGroup(fromEmUserId, record.getGroupId(), record.getMsgContent(), extension);
                } else if (MsgTypeEnum.IMG.getBusinessType().equals(record.getMsgType()) && StringUtils.isNotEmpty(record.getMsgContent())) {
                    Long ucUserId = UserUtil.getUcUserIdByEmUserId(fromEmUserId);
                    UserTypeEnum userTypeEnum = UserUtil.getUcUserTypeByEmUserId(fromEmUserId);
                    msgResp = this.batchSendImageMessageToGroup(userTypeEnum.getValue(), String.valueOf(ucUserId), record.getGroupId(), record.getMsgContent(), extension);
                }
                if (msgResp != null && msgResp.isSuccess() && ObjectUtil.isNotNull(msgResp.getData())) {
                    record.setMsgId(msgResp.getData().getMsgId());
                    record.setSendStatus(1);
                    successCount++;
                } else {
                    record.setSendStatus(-1);
                    failCount++;
                }
            } catch (Exception e) {
                log.error("/batch/asyncSendMessage asyncBatchSendMsg 发送消息失败：requestSerialNum={}, recordId={}", record.getRequestSerialNum(), record.getId());
            }
            //更新msgId和发送状态
            sendMsgRecordMongoService.updateById(record.getId(), record.getSendStatus(), record.getMsgId());
        }
        log.info("batchSendMsgImpl->群发消息处理完毕,successCount:{},failCount:{}", successCount, failCount);
    }

    private void batchSendMsgImpl(BatchSendMsgDTO message, boolean deleteKeyFlag) {
        // 单线程处理发送问题
        int successCount = 0;
        int failCount = 0;
        // 发送成功未写入mongo成功的情况: 会重复消费
        int errorCount = 0;
        log.info("/batch/sendMsg batchSendMsg send begin. 总共需要发送的条数为：{}, requestSerialNum={}"
                , message.getGroupIdMsgTypeSet().size(), message.getRequestSerialNum());
        long begin = System.currentTimeMillis();
        for (String groupIdMsgType : message.getGroupIdMsgTypeSet()) {
            try {
                // sendStatusFlag: -1:异常 0：失败  1：成功
                int sendStatusFlag = sendMsgImpl(message, groupIdMsgType);
                if (sendStatusFlag == 1) {
                    successCount++;
                }
                if (sendStatusFlag == 0) {
                    failCount++;
                }
                if (sendStatusFlag == -1) {
                    errorCount++;
                }
            } catch (Exception e) {
                failCount++;
                log.error("/batch/sendMsg batchSendMsg 发送消息失败：requestSerialNum={}, groupIdMsgType={}",
                        message.getRequestSerialNum(), groupIdMsgType);
            }
            // 每100条打印一次日志，记录发送进度
            if ((successCount + failCount + errorCount) % 100 == 0) {
                log.info("/batch/sendMsg batchSendMsg sending. requestSerialNum={}, successCount={}, failCount={}, errorCount={}, 耗时cost={}ms",
                        message.getRequestSerialNum(), successCount, failCount, errorCount, System.currentTimeMillis() - begin);
            }
        }
        log.info("/batch/sendMsg batchSendMsg end. requestSerialNum={}, successCount={}, failCount={}, errorCount={}, 耗时cost={}ms",
                message.getRequestSerialNum(), successCount, failCount, errorCount, System.currentTimeMillis() - begin);
        BatchSendMsgRecordEntity entity = new BatchSendMsgRecordEntity();
        if (StringUtils.isNotBlank(message.getMsgContent()) && StringUtils.isNotBlank(message.getImgUrl())) {
            entity.setSuccessNum(successCount / 2);
        } else {
            entity.setSuccessNum(successCount);
        }
        entity.setUcUserId(dealEmUcUserId(message.getFromEmUserId()));
        log.info("updateSuccessRecordStatus entity参数为：{}，deleteKeyFlag为：{}", entity, deleteKeyFlag);
        if (deleteKeyFlag) {
            // 发送完之后清除redisKey;
            String key = RedisKeyGenerator.genBatchSendMsgBd(message.getFromEmUserId());
            redisTemplate.delete(key);
            batchSendMsgRecordMapper.updateSuccessRecordStatus(entity);
        } else {
            batchSendMsgRecordMapper.updateSuccessRecordStatusByJob(entity);
        }
    }

    private Long dealEmUcUserId(String fromEmUserId) {
        return Long.parseLong(fromEmUserId.substring(1));
    }

    /**
     * sendStatusFlag: -1:异常 0：失败  1：成功
     *
     * @param message
     * @param groupIdMsgType: groupId_msgType
     * @return
     */
    private int sendMsgImpl(BatchSendMsgDTO message, String groupIdMsgType) {
        int sendStatusFlag = 0;
        String[] split = groupIdMsgType.split(CommonConstant.UNDERLINE_SEPARATOR);
        String groupId = split[0];
        Integer msgType = Integer.valueOf(split[1]);

        // 处理加入群聊问题 ：刚刚创建的群聊不需要校验加入
        if (CollectionUtil.isEmpty(message.getCreateGroupIds()) || !message.getCreateGroupIds().contains(groupId)) {
            ImGroup group = imGroupMongoService.getGroupByGroupId(groupId);
            handleJoinGroupSingle(message, group);
        }

        // 处理群发消息问题  获取用的环信id  设置群发标识
        Long ucUserId = message.getUcUserId();
        String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(UserTypeEnum.ASSISTANT.getValue()));
        Map<String, Object> extension = new HashMap<>();
        extension.put(CommonConstant.SEND_TYPE, CommonConstant.SEND_TYPE_BATCH_SEND);

        double acquire = batchSendMsgRateLimiter.acquire();
        // log.info("/batch/sendMsg batchSendMsg acquire 获取令牌桶等待时间：{}", acquire);
        // RateLimiterEnum rateLimiterEnum = handler.acquire(CommonConstant.BATCH_SEND_MSG);

        // 发送前校验  查出数据大于0返回true  查询有数据时说明已发 不处理
        if (!checkRepeatSend(message.getRequestSerialNum(), groupId, CommonConstant.BATCH_SEND_SUCCESS, msgType)) {
            CommonResponse<MsgVO> response = null;
            // 发送文本类型消息
            if (MsgTypeEnum.TXT.getBusinessType().equals(msgType) && StringUtils.isNotEmpty(message.getMsgContent())) {
                response = this.batchSendTextMessageToGroup(emUserId, groupId, message.getMsgContent(), extension);
            }
            if (MsgTypeEnum.IMG.getBusinessType().equals(msgType) && StringUtils.isNotEmpty(message.getImgUrl())) {
                response = this.batchSendImageMessageToGroup(UserTypeEnum.ASSISTANT.getValue(),
                        String.valueOf(ucUserId), groupId, message.getImgUrl(), extension);
            }
            if (response != null && response.isSuccess()) {
                sendStatusFlag = 1;
                // 发送后更新状态
                UpdateResult result = sendMsgRecordMongoService.updateSendStatusBySerialNumAndGroupId(
                        message.getRequestSerialNum(), groupId, CommonConstant.BATCH_SEND_SUCCESS, msgType, response.getData().getMsgId());
                if (result.getModifiedCount() < 1) {
                    // 如果更新失败记录日志  如果更新失败可能会导致重复发送
                    log.error("/batch/sendMsg batchSendMsg, updateSendStatusBySerialNumAndGroupId result: " +
                                    "requestSerialNum={}, groupId={}, matchedCount={}, modifiedCount={}",
                            message.getRequestSerialNum(), groupId, result.getMatchedCount(), result.getModifiedCount());
                    // 此时状态为异常
                    sendStatusFlag = -1;
                }
            } else {
                log.error("/batch/sendMsg batchSendMsg batchSendMessageToGroup fail, response={}", response);
            }
        }
        return sendStatusFlag;
    }

    /**
     * 查询有数据返回true  没有返回false
     *
     * @param requestSerialNum
     * @param groupId
     * @param sendStatus       1 成功 0 失败  -1 异常
     * @param msgType
     * @return
     */
    private boolean checkRepeatSend(String requestSerialNum, String groupId, int sendStatus, Integer msgType) {
        return sendMsgRecordMongoService.countBySerialNumAndGroupIdAndStatus(requestSerialNum, groupId, sendStatus, msgType) > 0;
    }

    private List<BatchSendMsgRecord> saveSendMsgInfos(BatchSendMsgDTO message) {
        List<BatchSendMsgRecord> records = new ArrayList<>();
        Date now = new Date();
        String date = DateUtil.format(now, "yyyy-MM-dd HH:mm:ss");

        // copy参数 用于定时任务重试
        BatchSendMsgDTO params = BeanMapper.map(message, BatchSendMsgDTO.class);
        params.setGroupIds(null);
        for (String groupId : message.getGroupIds()) {
            if (StringUtils.isNotEmpty(message.getMsgContent())) {
                BatchSendMsgRecord record = new BatchSendMsgRecord();
                record.setFromEmUserId(message.getFromEmUserId()).setFlag(0).setMsgType(MsgTypeEnum.TXT.getBusinessType())
                        .setMsgContent(message.getMsgContent()).setRequestSerialNum(message.getRequestSerialNum())
                        .setSendStatus(0).setGroupId(groupId).setCreatedAt(date).setChangeAt(date)
                        .setParams(params).setCreateAtTimestamp(now.getTime());
                records.add(record);
            }
            if (StringUtils.isNotEmpty(message.getImgUrl())) {
                BatchSendMsgRecord record = new BatchSendMsgRecord();
                record.setFromEmUserId(message.getFromEmUserId()).setFlag(0).setMsgType(MsgTypeEnum.IMG.getBusinessType())
                        .setMsgContent(message.getImgUrl()).setRequestSerialNum(message.getRequestSerialNum())
                        .setSendStatus(0).setGroupId(groupId).setCreatedAt(date).setChangeAt(date)
                        .setParams(params).setCreateAtTimestamp(now.getTime());
                records.add(record);
            }
        }
        sendMsgRecordMongoService.batchSaveRecord(records);
        log.info("/batch/sendMsg batchSendMsg 保存mongo成功, records.size={}, requestSerialNum={}, createGroupSize={}, createGroupIds={}",
                records.size(), message.getRequestSerialNum(), CollectionUtil.isEmpty(message.getCreateGroupIds())
                        ? 0 : message.getCreateGroupIds().size(), message.getCreateGroupIds());
        return records;
    }

    private List<BatchSendMsgRecord> batchSaveBatchSendMsgRecord(List<AsyncBatchSendMsgDTO> dtoList) {
        List<BatchSendMsgRecord> records = new ArrayList<>();
        Date currentDate = com.drstrong.health.common.utils.DateUtil.getCurrentDate();
        String date = com.drstrong.health.common.utils.DateUtil.formatDate(currentDate, "yyyy-MM-dd HH:mm:ss");
        for (AsyncBatchSendMsgDTO sendMsg : dtoList) {
            if (StringUtils.isNotEmpty(sendMsg.getContent())) {
                String emUserId = UserUtil.getEmUserId(sendMsg.getUcUserId(), UserTypeEnum.getByValue(sendMsg.getIdentityType()));
                BatchSendMsgRecord record = new BatchSendMsgRecord();
                record.setFromEmUserId(emUserId).setFlag(0).setMsgType(sendMsg.getMsgType())
                        .setMsgContent(sendMsg.getContent()).setRequestSerialNum(sendMsg.getRequestSerialNum())
                        .setSendStatus(0).setGroupId(sendMsg.getGroupId()).setCreatedAt(date).setChangeAt(date)
                        .setMsgIdentifier(sendMsg.getMsgIdentifier()).setCreateAtTimestamp(currentDate.getTime());
                records.add(record);
            } else {
                log.error("消息内容为空param:{}", sendMsg);
            }
        }
        sendMsgRecordMongoService.batchSaveRecord(records);
        log.info("/batch/asyncSendMessage batchSaveBatchSendMsgRecord 保存mongo成功, records.size={},", records.size());
        return records;
    }

    private boolean checkBatchSendMessageParam(BatchSendMsgDTO message) {
        if ((CollectionUtil.isEmpty(message.getGroupIds()) && CollectionUtil.isEmpty(message.getCreatePrivateGroupDTOS()))
                || StringUtils.isEmpty(message.getRequestSerialNum())
                || StringUtils.isEmpty(message.getFromEmUserId())
                || message.getUcUserId() == null
                || (StringUtils.isEmpty(message.getImgUrl()) && StringUtils.isEmpty(message.getMsgContent()))) {
            return false;
        }
        if (message.isNeedJoinFlag()) {
            if (message.getJoinUserIdentityType() == null || StringUtils.isEmpty(message.getUsername())) {
                return false;
            }
            if (message.getHeadUrl() == null) {
                message.setHeadUrl("");
            }
        }
        return true;
    }

    private void handleJoinGroupBatch(BatchSendMsgDTO message) {
        if (!message.isNeedJoinFlag()) {
            return;
        }
        // 需要处理加入群聊时 开始查询群聊信息  判断是私聊群且不在群内才加入
        List<ImGroup> groups = imGroupMongoService.getGroupByGroupIdList(message.getGroupIds());
        for (ImGroup group : groups) {
            handleJoinGroupSingle(message, group);
        }
    }

    private void handleJoinGroupSingle(BatchSendMsgDTO message, ImGroup group) {
        if (!message.isNeedJoinFlag()) {
            return;
        }
        if (CommonConstant.GROUP_PATIENT_DA == group.getGroupType()) {
            long count = group.getGroupMembers().stream().filter(i -> GroupMemberContant.ASSISTANT.equals(i.getIdentityType())
                    && i.getUserId().equals(message.getUcUserId()) && (i.getDeleteFlag() == null || !i.getDeleteFlag())).count();
            if (count == 0) {
                // 不在群聊内则处理加入群聊操作
                GroupMemberDTO dto = new GroupMemberDTO();
                dto.setGroupId(group.getGroupId()).setUsername(message.getUsername()).setUserId(message.getUcUserId())
                        .setIdentityType(message.getJoinUserIdentityType()).setHeadUrl(message.getHeadUrl());
                CommonResponse<Void> response = groupService.addGroupMember(dto);
                if (response.isSuccess()) {
                    log.info("/batch/sendMsg batchSendMsg 群发时加入私聊成功，groupId={}, 销售ucUerId={}，姓名={}",
                            group.getGroupId(), message.getUcUserId(), message.getUsername());
                } else {
                    log.error("/batch/sendMsg batchSendMsg 群发时加入私聊失败，groupId={}, 销售ucUerId={}，姓名={}，errorMsg={}",
                            group.getGroupId(), message.getUcUserId(), message.getUsername(), response.getMsg());
                }
            }
        }
    }

    @Override
    public CommonResponse<String> read(List<String> groupIds) {
        ReadStatus readStatus = new ReadStatus();
        readStatus.setPatient(CommonConstant.READ);
        Query query = Query.query(Criteria.where("to").in(groupIds).and("from").regex(".*?z.*"))
                .with(Sort.by(Sort.Order.desc("msg_id")));
        List<ChatRecord> chatRecords = mongoTemplate.find(query.limit(1), ChatRecord.class);
        UpdateResult result = mongoTemplate.updateMulti(query.addCriteria(Criteria.where("readStatus").exists(false))
                , new Update().set("readStatus", readStatus), ChatRecord.class);
        log.info("read result: matchedCount={}, modifiedCount={}", result.getMatchedCount(), result.getModifiedCount());

        if (!CollectionUtils.isEmpty(chatRecords)) {
            return CommonResponse.success(chatRecords.get(0).getMsgId().toString());
        }
        return CommonResponse.success(StringUtils.EMPTY);
    }

    @Override
    public CommonResponse<Void> updateEvaluation(EvaluationDTO dto) {
        chatRecordMongoService.updateEvaluation(dto);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<UpdateEvaluationVO> updateEvaluationNew(EvaluationDTO dto) {
        ChatRecord record = chatRecordMongoService.updateEvaluation(dto);
        GroupBaseInfoVO group = groupService.getGroupBaseInfoByGroupId(record.getTo());
        UpdateEvaluationVO vo = new UpdateEvaluationVO().setGroupId(record.getTo())
                .setGroupType(group.getGroupType()).setPrivateGroupFlag(false);

        if (group.getGroupType() == Constant.GROUP_TYPE.DOCTOR_TO_PATIENT) {
            // 如果是医患群  群主是医生  groupBusinessId是患者
            vo.setUcDoctorId(group.getOwner()).setUcPatientId(Long.valueOf(group.getGroupBusinessId()));
        }
        if (group.getGroupType() == Constant.GROUP_TYPE.PATIENT_TO_DA) {
            // 如果是私聊群  群主是患者  groupBusinessId是医生
            vo.setUcDoctorId(Long.valueOf(group.getGroupBusinessId())).setUcPatientId(group.getOwner()).setPrivateGroupFlag(true);
        }
        if (group.getGroupType() == Constant.GROUP_TYPE.DOCTOR_TO_DOCTOR) {
            // 如果是医生团队群  群主是医生  无患者
            vo.setUcDoctorId(group.getOwner());
        }
        if (group.getGroupType() == Constant.GROUP_TYPE.PATIENT_TO_PLATFORM) {
            // 如果是导诊导医群  群主是患者
            vo.setUcPatientId(group.getOwner());
        }
        return CommonResponse.success(vo);
    }

    @Override
    public void updateAIGuideReply(Long msgId) {
        chatRecordMongoService.updateAIGuideReply(msgId);
    }

    @Override
    public CommonResponse<Boolean> getMessageFromBDOrDA(String groupId, Long timestamp) {
        return CommonResponse.success(chatRecordMongoService.getMessageFromBDOrDA(groupId, timestamp));
    }

    @Override
    public CommonResponse<Boolean> whetherUsersChatInGroups(List<String> groupIds, Long ucUserId, Integer userType, Long startTime, Long endTime, List<Integer> msgTypeList) {
        Boolean result = Boolean.FALSE;
        List<ChatRecord> chatRecords = new ArrayList<>();
        if (Objects.nonNull(ucUserId)) {
            String emUserId = UserUtil.getEmUserId(ucUserId, userType);
            if (!CollectionUtils.isEmpty(groupIds)) {
                for (String groupId : groupIds) {
                    chatRecords = chatRecordMongoService.listGroupMessagesWithTime(groupId, emUserId, startTime, endTime, msgTypeList);
                    if (!CollectionUtils.isEmpty(chatRecords)) {
                        break;
                    }
                }
            }
        } else {
            chatRecords = chatRecordMongoService.listMsgByGroupIdsAndUserType(groupIds, userType, startTime, endTime, msgTypeList, null);
        }
        if (!CollectionUtils.isEmpty(chatRecords)) {
            result = Boolean.TRUE;
        }
        return CommonResponse.success(result);
    }


    @Override
    public List<ChatRecordDTO> whetherUsersChatInGroupsInfos(List<String> groupIds, Long ucUserId, Integer userType, Long startTime, Long endTime, List<Integer> msgTypeList, List<Integer> notMsgTypeList) {
        List<ChatRecordDTO> chatRecordDTOS;
        List<ChatRecord> chatRecords = new ArrayList<>();
        if (Objects.nonNull(ucUserId)) {
            String emUserId = UserUtil.getEmUserId(ucUserId, userType);
            if (!CollectionUtils.isEmpty(groupIds)) {
                chatRecords = chatRecordMongoService.listGroupsMessagesWithTime(groupIds, emUserId, startTime, endTime, msgTypeList, notMsgTypeList);
            }
        } else {
            chatRecords = chatRecordMongoService.listMsgByGroupIdsAndUserType(groupIds, userType, startTime, endTime, msgTypeList, notMsgTypeList);
        }
        chatRecordDTOS = ChatSummaryServiceImpl.chatRecordTurnDTO(chatRecords);
        return chatRecordDTOS;
    }

    @Override
    public List<ChatRecordDTO> whetherUsersChatInGroupsInfosV2(ImChatRecordRequest request) {
        List<ChatRecordDTO> chatRecordDTOS;
        List<ChatRecord> chatRecords = chatRecordMongoService.listGroupsMessagesByImChatRecordRequest(request);
        chatRecordDTOS = ChatSummaryServiceImpl.chatRecordTurnDTO(chatRecords);
        return chatRecordDTOS;
    }


    @Override
    public ChatRecordDTO getRecentCommunicateMsg(List<String> groupIdList, Long ucUserId, Integer userType, List<Integer> msgTypeList, List<Integer> notMsgTypeList) {
        String emUserId = UserUtil.getEmUserId(ucUserId, userType);
        ChatRecordDTO dto;
        ChatRecord chatRecord = chatRecordMongoService.getRecentChatRecord(groupIdList, emUserId, msgTypeList, notMsgTypeList);
        if (chatRecord == null) {
            dto = null;
        } else {
            dto = BeanMapper.map(chatRecord, ChatRecordDTO.class);
        }
        return dto;
    }


    @Override
    public CommonResponse<Void> doctorSurveySelected(DoctorSurveySelectedDTO doctorSurveySelectedDTO) {
        return chatRecordMongoService.doctorSurveySelected(doctorSurveySelectedDTO.getMsgId(), doctorSurveySelectedDTO.getIllnessName());
    }

    @Override
    public CommonResponse<Void> satisfactionEvaluationInvalid(Long msgId) {
        return chatRecordMongoService.satisfactionEvaluationInvalid(msgId);
    }

    @Override
    public CommonResponse<Void> operateSuggestJoinGroup(Long msgId) {
        return chatRecordMongoService.operateSuggestJoinGroup(msgId);
    }

    @Override
    public List<ChatRecordDTO> getEveryGroupRecentCommunicateMsgList(List<String> groupIdList, List<Integer> msgTypeList, List<Integer> notMsgTypeList) {
        List<ChatRecordDTO> list = new ArrayList<>(groupIdList.size());
        List<ChatRecord> chatRecordList = chatRecordMongoService.getEveryGroupRecentChatRecord(groupIdList, msgTypeList, notMsgTypeList, null);
        if (CollUtil.isNotEmpty(chatRecordList)) {
            list = BeanMapper.mapList(chatRecordList, ChatRecord.class, ChatRecordDTO.class);
        }
        return list;
    }

    @Override
    public CommonResponse<List<BatchMsgVO>> batchSendMessage(BatchSendMessageDTO dto) {
        if (CollUtil.isEmpty(dto.getGroupIds())) {
            log.warn("群发消息groupIds不能为空");
            throw new BusinessException("群发消息groupIds不能为空");
        }
        Integer msgType = dto.getMsgType();
        if (StrUtil.isEmpty(dto.getContent())) {
            throw new BusinessException("群发消息不能为空");
        }
        Map<String, Object> extension = new HashMap<>();
        extension.put(CommonConstant.SEND_TYPE, CommonConstant.SEND_TYPE_BATCH_SEND);
        return batchSendMessageToGroups(
                dto.getIdentityType(),
                StrUtil.toString(dto.getUcUserId()),
                CollUtil.newHashSet(dto.getGroupIds()),
                dto.getContent(),
                MsgTypeEnum.getByBusinessType(msgType),
                extension
        );
    }

    @Override
    public CommonResponse<Void> updateReversedConfirmStatus(Long msgId, Integer reserveState) {
        return chatRecordMongoService.updateReversedConfirmStatus(msgId, reserveState);
    }

    @Override
    public CommonResponse<Integer> updateRecomBuyFlag(Long ucDoctorId, Long ucPatientId, List<Long> recomIds) {
        String groupId = groupMongoService.getGroupIdByOwnerAndPatient(ucDoctorId, ucPatientId);
        if (StrUtil.isEmpty(groupId)) {
            log.info("updateRecomBuyFlag 未查询到该医患群, 无法更新购买状态 ucDoctorId={}, ucPatientId={}", ucDoctorId, ucPatientId);
            return CommonResponse.success();
        }
        return chatRecordMongoService.updateRecomBuyFlag(groupId, recomIds);
    }

    @Override
    public ImCommonConfigVO getImCommonConfig() {
        ImCommonConfigVO imCommonConfigVO = ImCommonConfigVO.builder()
                .readUnreadSwitch(chatReadRecordService.getImReadUnreadSwitch())
                .bdAIKnowledgePermission(aiProperties.checkBdAIFunctionPermission())
                .build();
        return imCommonConfigVO;
    }

    @Override
    public void updateMsgReader(ReadChatDTO readChatDTO) {
        chatReadRecordService.updateMsgReader(readChatDTO.getMsgId(), readChatDTO.getFrom());
    }

    @Override
    public ChatReadRecordVO initChatReadRecord(ReadChatDTO readChatDTO) {
        ChatReadRecord chatReadRecord = chatReadRecordService.initChatReadRecord(readChatDTO.getMsgId(), readChatDTO.getGroupId());
        if (ObjectUtil.isNotNull(chatReadRecord)) {
            log.info("初始化IM消息已读记录, msgId:{}, groupMemberSnapshotId:{}", chatReadRecord.getMsgId(), chatReadRecord.getGroupMemberSnapshotId());
            return BeanUtil.toBean(chatReadRecord, ChatReadRecordVO.class);
        }
        return null;
    }

    @Override
    public void batchUpdateMsgReader(BatchUpdateMsgReaderDTO batchUpdateMsgReaderDTO) {
        if(Objects.isNull(batchUpdateMsgReaderDTO)||CollectionUtils.isEmpty(batchUpdateMsgReaderDTO.getMsgIdList())){
            return;
        }
        chatReadRecordService.batchUpdateMsgReader(batchUpdateMsgReaderDTO.getMsgIdList());
    }

    @Override
    public Boolean checkMsgRead(Long msgId, Long ucUserId, Integer identityType) {
        return chatReadRecordService.checkMsgRead(msgId, ucUserId, identityType);
    }

    @Override
    public void handleCacheMsgReadRecord(Long msgId) {
        log.info("invoke IMessageServiceImpl handleCacheMsgReadRecord msgId:{}", msgId);
        if (ObjectUtil.isNull(msgId)) {
            return;
        }
        chatReadRecordService.handleCacheMsgReadRecord(msgId);
    }

    @Override
    public ChatRecordDTO getLastMsgRecord(Long ucUserId, Integer userType) {
        ChatRecord chatRecord =  chatRecordMongoService.getLastMsgRecord(ucUserId, userType);
        return BeanMapper.map(chatRecord, ChatRecordDTO.class);
    }

    @Override
    public List<FilterNoResponseEntity> filterNoResponseAndGetEffectiveChatRecords(List<FilterNoResponseEntity> request) {
        // 获取群组列表
        // Map<String, ImGroup> groupInfoMap = getAllGroupInfoMap(request);

        // 每个基准时间条件不一样，没法批量处理，只能分别处理
        for (FilterNoResponseEntity filterNoResponse : request) {
            handleSingleFilterNoResponse(filterNoResponse);
        }
        return request;
    }

//    private Map<String, ImGroup> getAllGroupInfoMap(List<FilterNoResponseEntity> request) {
//        Set<String> groupIdSet = new HashSet<>();
//        for (FilterNoResponseEntity filterNoResponse : request) {
//            Set<String> groupIdSet = filterNoResponse.getGroupIds();
//            if (CollUtil.isNotEmpty(groupIdSet)) {
//                groupIdSet.addAll(groupIdSet);
//            }
//        }
//        List<ImGroup> simpleGroupInfos = groupMongoService.getSimpleGroupInfos(groupIdSet);
//        if (CollUtil.isNotEmpty(simpleGroupInfos)) {
//            return simpleGroupInfos.stream().collect(Collectors.toMap(ImGroup::getGroupId, Function.identity()));
//        }
//        return new HashMap<>();
//    }

    @Override
    public Long getMsgIndex(String groupId, Long msgId) {
        if (StrUtil.isEmpty(groupId) || Objects.isNull(msgId)){
            return null;
        }
        return chatRecordMongoService.getMsgIndex(groupId, msgId);
    }

    private void handleSingleFilterNoResponse(FilterNoResponseEntity filterNoResponse) {
        // 以key为维度去查： 查询最近的聊天记录条件：1、timestamp 大于等于baseTime 2、查询'to'字段in groupIds 3、查询'from'字段=医患的环信用户名 或者 a开头的
        List<ChatRecord> chatRecords = chatRecordMongoService.getChatRecordsByTimestampAndTo(filterNoResponse.getGroupIds(), filterNoResponse.getBaseTime());
        // 过滤出有效的聊天记录  BD 医生 健管说话都算 以及患者
        chatRecords = filterEffectiveChatRecord(chatRecords);

        if (CollectionUtil.isEmpty(chatRecords)) {
            filterNoResponse.setEffectiveChatRecordList(Lists.newArrayList());
            return;
        }

        List<EffectiveSimpleChatRecord> effectiveChatRecordList = new ArrayList<>();
        for (ChatRecord chatRecord : chatRecords) {
            EffectiveSimpleChatRecord effectiveSimpleChatRecord = new EffectiveSimpleChatRecord()
                    .setFrom(chatRecord.getFrom())
                    .setGroupId(chatRecord.getTo())
                    .setMsgId(chatRecord.getMsgId())
                    .setMsgType(chatRecord.getMsgType())
                    .setTimestamp(chatRecord.getTimestamp());
            effectiveChatRecordList.add(effectiveSimpleChatRecord);
        }
        filterNoResponse.setEffectiveChatRecordList(effectiveChatRecordList);
    }

    private List<ChatRecord> filterEffectiveChatRecord(List<ChatRecord> chatRecords) {
        List<ChatRecord> chatRecordList = new ArrayList<>();
        for (ChatRecord chatRecord : chatRecords) {
            // 写一个正则  chatRecord.getFrom() 匹配全数字  或者 以 a,z,p开头 后面全数字
            if (StrUtil.isNotEmpty(chatRecord.getFrom()) && StrUtil.isNotEmpty(chatRecord.getTo())) {
                if (chatRecord.getFrom().matches("[0-9]+") || chatRecord.getFrom().matches("[a-zA-Z]+[0-9]+")) {
                    chatRecordList.add(chatRecord);
                }
            }
        }
        return chatRecordList;
    }


    @Override
    public List<GroupAndChatVo> getGroupAndChatByCondition(Long doctorId, Long patientId, Long beginDate, Long endDate, Integer type) {
        List<GroupAndChatVo> result = new ArrayList<>();
        GroupAndChatVo groupChatsByCondition = null;
        switch (type){
            case 0:
                groupChatsByCondition =    this.getGroupChatsByCondition(doctorId, patientId, beginDate, endDate, Constant.GROUP_TYPE.DOCTOR_TO_PATIENT);
                break;
            case 2:
                groupChatsByCondition = this.getGroupChatsByCondition(patientId, doctorId, beginDate, endDate, Constant.GROUP_TYPE.PATIENT_TO_DA);
                break;
            case 3:
                groupChatsByCondition = this.getGroupChatsByCondition(patientId, -1L, beginDate, endDate, Constant.GROUP_TYPE.PATIENT_TO_PLATFORM);
                break;
            case 4:
                groupChatsByCondition = this.getGroupChatsByCondition(doctorId, doctorId, beginDate, endDate, Constant.GROUP_TYPE.DOCTOR_TO_DA);
                break;
        }
        result.add(groupChatsByCondition);
        return result;
    }

    @Override
    public List<GroupAndChatVo> getGroupAndChatByCondition(Long doctorId, Long patientId, Long beginDate, Long endDate) {
        List<GroupAndChatVo> result = new ArrayList<>();
        CompletableFuture<Void> threeChats = CompletableFuture.runAsync(() -> result.add(
                this.getGroupChatsByCondition(doctorId, patientId, beginDate, endDate, Constant.GROUP_TYPE.DOCTOR_TO_PATIENT)), groupExecutor);

        CompletableFuture<Void> doctor = CompletableFuture.runAsync(() -> result.add(
                this.getGroupChatsByCondition(doctorId, doctorId, beginDate, endDate, Constant.GROUP_TYPE.DOCTOR_TO_DA)), groupExecutor);

        CompletableFuture<Void> patient = CompletableFuture.runAsync(() -> result.add(
                this.getGroupChatsByCondition(patientId, doctorId, beginDate, endDate, Constant.GROUP_TYPE.PATIENT_TO_DA)), groupExecutor);

        CompletableFuture<Void> guided = CompletableFuture.runAsync(() -> result.add(
                this.getGroupChatsByCondition(patientId, -1L, beginDate, endDate, Constant.GROUP_TYPE.PATIENT_TO_PLATFORM)), groupExecutor);

        try {
            CompletableFuture.allOf(threeChats, doctor, patient, guided).get(5, TimeUnit.SECONDS);
        } catch (ExecutionException | InterruptedException | TimeoutException e) {
            log.error("GroupServiceImpl#list,occur exception");
            e.printStackTrace();
        }
        return result;
    }

    private GroupAndChatVo getGroupChatsByCondition(Long ownerId, Long businessId, Long beginDate, Long endDate, Integer type) {
        GroupAndChatVo result = new GroupAndChatVo();
        if (Objects.isNull(businessId)){
            return result;
        }
        try {
            ImGroup imGroup = imGroupMongoService.getGroupByOwnerAndBusinessIdAndType(ownerId, businessId.toString(), type);
            if (Objects.isNull(imGroup)) {
                return result;
            }
            //封装群组基本信息
            GroupBaseInfoVO groupBaseInfoVO = new GroupBaseInfoVO();
            BeanUtils.copyProperties(imGroup, groupBaseInfoVO);
            //封装群组成员信息
            List<GroupMemberInfoVO> groupMemberInfoVOS = getGroupMemberInfoVOS(imGroup);
            //封装消息已读状态
            result.setChatRecordVOS(this.queryAndBuildResp(imGroup.getGroupId(), beginDate, endDate));
            result.setGroupBaseInfoVO(groupBaseInfoVO);
            result.setGroupMemberInfoVO(groupMemberInfoVOS);
        } catch (Exception e) {
            log.error("查询类别type={}出错，错误信息message={}", type, e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    private List<SimpleChatRecordVO> queryAndBuildResp(String groupId, Long beginDate, Long endDate) {
        PartGroupChatDTO queryData = new PartGroupChatDTO();
        queryData.setGroupId(groupId);
        queryData.setEndTime(endDate);
        queryData.setStartTime(beginDate);
        List<ChatRecordVO> chatRecords = chatRecordMongoService.getPartRecordByIdAndTime(queryData);
        if (CollectionUtils.isEmpty(chatRecords)) {
            return new ArrayList<>();
        }
        //标记群聊已读未读
        chatReadRecordService.fillMsgAllReaderInfo(chatRecords);
        return chatRecords.stream().map(item->{
            SimpleChatRecordVO recordVO = new SimpleChatRecordVO();
            BeanUtils.copyProperties(item,recordVO);
            return recordVO;
        }).collect(Collectors.toList());
    }

    private List<GroupMemberInfoVO> getGroupMemberInfoVOS(ImGroup group) {
        List<GroupMember> memberInfos = group.getGroupMembers();
        memberInfos.add(group.getOwnerInfo());
        List<GroupMemberInfoVO> vos = BeanMapper.mapList(memberInfos, GroupMember.class, GroupMemberInfoVO.class);
        vos.forEach(i -> {
            Long ucUserId = Long.valueOf(i.getUserId());
            String emUserId = UserUtil.getEmUserId(ucUserId, UserTypeEnum.getByValue(i.getIdentityType()));
            i.setUcUserId(ucUserId);
            i.setUserId(emUserId);
        });
        return vos;
    }

    @Override
    public Boolean checkMsgReadByGroupId(Long groupId) {
        return chatReadRecordService.checkMsgReadByGroupId(groupId);
    }
    @Override
    public Boolean checkMsgReadByGroupIdUcUser(Long groupId) {
        return chatReadRecordService.checkMsgReadByGroupIdUcUser(groupId);
    }
    @Override
    public List<GroupBaseInfoVO> checkMultiGroupReadStatus(CheckMultiGroupReadDTO request) {
        if (checkReadSwitch) {
            return Collections.emptyList();
        }
        // 这个医生 + 患者 的所有群信息
        BatchQueryGroupDTO queryGroupDTO = new BatchQueryGroupDTO();
        queryGroupDTO.setUcDoctorId(request.getUcDoctorId());
        queryGroupDTO.setUcPatientId(request.getUcPatientId());
        List<ImGroup> imGroups = new ArrayList<>();

        List<Integer> groupTypeList = request.getGroupTypeList();
        if (CollUtil.isEmpty(request.getGroupTypeList())) {
            return Collections.emptyList();
        }
        if (Objects.isNull(request.getUcPatientId())) {
            queryGroupDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
            imGroups = imGroupMongoService.getGroupInfoByUcUserIds(queryGroupDTO);
        } else if (groupTypeList.size() == 1) {
            queryGroupDTO.setGroupType(groupTypeList.get(0));
            imGroups = imGroupMongoService.getGroupInfoByUcUserIds(queryGroupDTO);
        } else {
            List<ImGroup> partialGroups = imGroupMongoService.getGroupInfoByUcUserIds(queryGroupDTO);
            queryGroupDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
            List<ImGroup> doctorGroups = imGroupMongoService.getGroupInfoByUcUserIds(queryGroupDTO);
            imGroups.addAll(partialGroups);
            imGroups.addAll(doctorGroups);
        }
        // 如果没有任何群，则直接视为“全部已读”。
        if (CollUtil.isEmpty(imGroups)) {
            return Collections.emptyList();
        }
        List<String> groupIds = imGroups.stream().filter(s -> groupTypeList.contains(s.getGroupType()))
                .map(ImGroup::getGroupId).collect(Collectors.toList());

        if (CollUtil.isEmpty(groupIds)) {
            return Collections.emptyList();
        }
        List<ChatRecord> allMatchedRecords = chatRecordMongoService.listLatestChatRecordNoAdmin(groupIds, request.getDateTime());
        List<Long> msgIds = allMatchedRecords.stream()
                .filter(record -> !record.getFrom().equals(UserUtil.getEmUserId(UserUtil.getUserId(), UserUtil.getRole())))
                .map(ChatRecord::getMsgId).collect(Collectors.toList());
        if (CollUtil.isEmpty(msgIds)) {
            return Collections.emptyList();
        }
        List<Long> notReadMsgIds = chatReadRecordMongoService.checkWhetherReadMsg(msgIds, UserUtil.getUserId());
        List<String> notReaderGroupIds = allMatchedRecords.stream().filter(i -> notReadMsgIds.contains(i.getMsgId())).map(ChatRecord::getTo).collect(Collectors.toList());
        return imGroups.stream().filter(i -> notReaderGroupIds.contains(i.getGroupId())).map(i -> {
            GroupBaseInfoVO groupBaseInfoVO = new GroupBaseInfoVO();
            groupBaseInfoVO.setGroupId(i.getGroupId());
            groupBaseInfoVO.setGroupType(i.getGroupType());
            return groupBaseInfoVO;
        }).collect(Collectors.toList());
    }

    /**
     * 判断某条消息是否已读
     */
    private boolean checkMsgReadUcUser(Long msgId) {
        if (Objects.isNull(msgId) || Objects.isNull(UserUtil.getUserId())) {
            return false;
        }
        // 查到对应的ChatReadRecord
        ChatReadRecord chatReadRecord = chatReadRecordMongoService.getChatReadRecordByMsgId(msgId);
        if (chatReadRecord == null || CollectionUtils.isEmpty(chatReadRecord.getReader())) {
            return false;
        }
        // 校验当前用户是否在已读列表中
        ReadMsgMember readMsgMember = chatReadRecord.getReader().stream()
                .filter(s -> s.getUcUserId().equals(UserUtil.getUserId())
                        && s.getIdentityType().equals(getUserTypeByAccountType(UserUtil.getRole())))
                .findFirst().orElse(null);

        return readMsgMember != null;
    }
    @Override
    public List<ImMessageRecallVO> getMessageRecallSettings() {
        Map<Integer, String> imMsgRecallSettings = new HashMap<>();
        imMsgRecallSettings.put(1, msgRecallSetting1);
        imMsgRecallSettings.put(2, msgRecallSetting2);
        imMsgRecallSettings.put(3, msgRecallSetting3);
        imMsgRecallSettings.put(4, msgRecallSetting4);
        // 需要对这个配置进行解析转化
        List<ImMessageRecallVO> recallVOList = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : imMsgRecallSettings.entrySet()) {
            Integer serverType = entry.getKey();
            String recallConfig = entry.getValue();

            if (StrUtil.isNotBlank(recallConfig)) {
                // 解析字符串：例如"0-3000" -> [0, 3000]
                String[] parts = recallConfig.split("-");
                Integer recallSwitch = Integer.parseInt(parts[0]); // 是否可以撤回
                Integer recallTime = Integer.parseInt(parts[1]);   // 撤回时间

                // 构建ImMessageRecallVO对象
                ImMessageRecallVO recallVO = ImMessageRecallVO.builder()
                        .serverType(serverType)
                        .messageRecallSwitch(recallSwitch)
                        .messageRecallTime(recallTime)
                        .build();

                // 添加到List中
                recallVOList.add(recallVO);
            }
        }
        return recallVOList;
    }

    @Override
    public List<ImImgMsgInfoVO> getGroupImgMsgUrlsByGroupId(String groupId) {
        List<ChatRecord> chatRecords = chatRecordMongoService.getChatRecordsByGroupIdAndMsgType(groupId, MsgTypeEnum.IMG.getBusinessType(), msgMaxNum);
        if (CollUtil.isEmpty(chatRecords)) {
            return Collections.emptyList();
        }
        List<ImImgMsgInfoVO> result = chatRecords.stream()
                .filter(chatRecord -> chatRecord != null && chatRecord.getPayload() != null)
                .map(chatRecord -> {
                    ImImgMsgInfoVO infoVO = ImImgMsgInfoVO.builder().msgId(StrUtil.toString(chatRecord.getMsgId()))
                            .timestamp(chatRecord.getTimestamp()).build();
                    List<Map<String, Object>> bodies = chatRecord.getPayload().getBodies();
                    if (CollUtil.isNotEmpty(bodies)) {
                        String url = (String) bodies.get(0).get("url");
                        infoVO.setUrl(url);
                    }
                    return infoVO;
                }).collect(Collectors.toList());
        // 反转排序
        Collections.reverse(result);
        return result;
    }

    @Override
    public CommonResponse<MsgVO> sendDirectedMessage(DirectedMessageDTO dto) {
        // 校验发送者
        if ((StrUtil.isEmpty(dto.getFrom())) && (Objects.isNull(dto.getUcUserId()) || Objects.isNull(dto.getFromType()))) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        // 转化为环信发送消息实体
        DirectedMessage directedMessage = convertToDirectedMessage(dto);
        // 发送定向消息
        return messageManager.sendDirectedMessageToGroup(directedMessage);
    }

    @Override
    public Map<Long, Integer> batchGetMsgShowAi(List<Long> msgIds) {
        if (CollUtil.isEmpty(msgIds)) {
            return MapUtil.empty();
        }
        List<ChatRecordVO> chatRecordVOS = chatRecordMongoService.listVOByMsgIdsAndMsgType(msgIds, MsgTypeEnum.TXT.getBusinessType());
        if (CollUtil.isEmpty(chatRecordVOS)) {
            return MapUtil.empty();
        }
        Map<Long, Integer> result = MapUtil.newHashMap(chatRecordVOS.size());
        chatRecordVOS.forEach(record -> {
            Object aiCanReply = record.getExt().get("aiCanReply");
            result.put(record.getMsgId(), ObjectUtil.isEmpty(aiCanReply) ? null : (Integer) aiCanReply);
            if (ObjectUtil.isNotNull(aiCanReply) && ObjectUtil.equals(aiCanReply, 0)) {
                String msg = (String) record.getBodies().get("msg");
                ImMsgAiMqMsg imMsgAiMqMsg = ImMsgAiMqMsg.builder().msgId(record.getMsgId()).content(msg).build();
                mqMessageHandler.sendMsg(imAssistantAiTopic, null, imMsgAiMqMsg);
            }
        });
        return result;
    }

    @Override
    public void updateMsgAiByMsgId(ImMsgAiDTO imMsgAiDTO) {
        log.info("修改im消息ai标识参数,{}", JSONUtil.toJsonStr(imMsgAiDTO));
        Long msgId = imMsgAiDTO.getMsgId();
        if (ObjectUtil.isNull(imMsgAiDTO) || ObjectUtil.isNull(msgId)) {
            return;
        }

        Integer aiCanReply = imMsgAiDTO.getAiCanReply();

        List<ChatRecord> chatRecords = chatRecordMongoService.listByMsgIds(Collections.singletonList(msgId));
        if (CollUtil.isEmpty(chatRecords)) {
            log.warn("消息不存在,msgId:{}", msgId);
            return;
        }

        ChatRecord chatRecord = chatRecords.stream().findFirst().get();
        Map<String, Object> ext = chatRecord.getPayload().getExt();
        if (MapUtil.isEmpty(ext) || Objects.isNull(ext.getOrDefault("aiCanReply", StrUtil.EMPTY))) {
            return;
        }
        if (ObjectUtil.isNull(aiCanReply) || ObjectUtil.isNull(ImMsgShowAiTypeEnum.getByValue(aiCanReply))) {
            log.warn("ai显示状态参数异常,msgId:{}, aiCanReply:{}", msgId, aiCanReply);
            //异常情况默认不显示
            aiCanReply = ImMsgShowAiTypeEnum.NOT_SHOW_AI_ICON.getValue();
        }
        chatRecordMongoService.updateMsgAiByMsgId(msgId, aiCanReply);
    }

    @Override
    public List<ImMsgRecordVO> getChatRecordByMsgIds(List<Long> msgIds) {
        if (CollUtil.isEmpty(msgIds)) {
            return Collections.emptyList();
        }
        List<ChatRecordVO> chatRecords = chatRecordMongoService.listVOByMsgIds(msgIds);
        if (CollUtil.isNotEmpty(chatRecords)) {
            return BeanUtil.copyToList(chatRecords, ImMsgRecordVO.class);
        }
        return Collections.emptyList();
    }

    private DirectedMessage convertToDirectedMessage(DirectedMessageDTO dto) {
        DirectedMessage directedMessage = new DirectedMessage();
        String emUserId = StrUtil.isNotEmpty(dto.getFrom()) ? dto.getFrom() : UserUtil.getEmUserId(dto.getUcUserId(), dto.getFromType());
        directedMessage.setFrom(emUserId);
        directedMessage.setTo(Collections.singletonList(dto.getTo()));
        MsgTypeEnum msgTypeEnum = MsgTypeEnum.getByBusinessType(dto.getMsgType());
        directedMessage.setType(msgTypeEnum.getText());

        // body参数
        switch (msgTypeEnum) {
            case TXT:
                TxtMessageBody messageBody = new TxtMessageBody();
                messageBody.setMsg(dto.getMsg());
                messageBody.setType(msgTypeEnum.getBusinessType());
                directedMessage.setBody(messageBody);
                break;
            default:
                DirectedMessage.DirectedBody directedBody = new DirectedMessage.DirectedBody();
                directedBody.setCustomEvent(String.valueOf(dto.getMsgType()));
                directedBody.setCustomExts(dto.getData());
                directedMessage.setBody(directedBody);
        }
        DirectedMessage.DirectedExt directedExt = new DirectedMessage.DirectedExt();
        if(dto.getMsgType().equals(MsgTypeEnum.CARD_MESSAGE.getBusinessType())){
            directedExt.setFake_direct_users(dto.getFakeDirectUsers());
        } else{
            directedExt.setEm_ignore_notification(Boolean.TRUE);
        }
        if (CollectionUtil.isNotEmpty(dto.getImVisibleSetting())) {
            directedExt.setImVisibleSetting(dto.getImVisibleSetting());
        }
        if (CollectionUtil.isNotEmpty(dto.getImRedDotReminderSetting())) {
            directedExt.setImRedDotReminderSetting(dto.getImRedDotReminderSetting());
        }
        directedMessage.setExt(directedExt);
        directedMessage.setUsers(dto.getUsers());
        return directedMessage;
    }

    @Override
    public CommonResponse<Void> sendDelayMsgByAdmin(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO) {
        log.info("start invoke sendDelayMsgByAdmin adminMsgSendMonitoringDTO:{}", JSON.toJSONString(adminMsgSendMonitoringDTO));
        if (StrUtil.isEmpty(adminMsgSendMonitoringDTO.getGroupId())) {
            throw new BusinessException("未指定群ID");
        }
        ImGroup imGroup = imGroupMongoService.getGroupByGroupId(adminMsgSendMonitoringDTO.getGroupId());
        if (Objects.isNull(imGroup)) {
            log.warn("未找到发送系统消息的群聊ID,sendDelayMsgByAdminDTO:{}", JSONObject.toJSONString(adminMsgSendMonitoringDTO));
            return null;
        }
        BatchQueryGroupDTO queryGroupDTO = new BatchQueryGroupDTO();
        queryGroupDTO.setUcDoctorId(adminMsgSendMonitoringDTO.getUcDoctorId());
        queryGroupDTO.setUcPatientId(adminMsgSendMonitoringDTO.getUcPatientId());
        if (Objects.isNull(adminMsgSendMonitoringDTO.getUcPatientId())) {
            //患者信息为空 -> 只查询医生私聊群
            queryGroupDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
        } else if (Objects.isNull(adminMsgSendMonitoringDTO.getUcDoctorId())) {
            //医生信息为空 -> 只查询患者导诊群
            queryGroupDTO.setGroupType(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        }
        List<ImGroup> imGroupList = imGroupMongoService.getGroupInfoByUcUserIds(queryGroupDTO);
        if (CollectionUtils.isEmpty(imGroupList)) {
            log.warn("该医患下不存在任何群聊,sendDelayMsgByAdminDTO:{}", JSONObject.toJSONString(adminMsgSendMonitoringDTO));
            return null;
        }
        List<String> groupIdList = imGroupList.stream().filter(s -> adminMsgSendMonitoringDTO.getCheckGroupTypeList().contains(s.getGroupType())).map(ImGroup::getGroupId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(groupIdList)) {
            log.warn("需要监控聊天的群聊不存在,sendDelayMsgByAdminDTO:{}", JSONObject.toJSONString(adminMsgSendMonitoringDTO));
            return null;
        }
        // 监视群聊天
        LocalDateTime nowTime = LocalDateTime.now();
        monitoringGroupMsg(adminMsgSendMonitoringDTO, nowTime, groupIdList);
        return CommonResponse.success();
    }

    /**
     * 监控群消息
     *
     * @param groupIdList
     */
    @Override
    public void monitoringGroupMsg(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO, LocalDateTime nowTime, List<String> groupIdList) {
        long startTime = nowTime.minusSeconds(adminMsgSendMonitoringDTO.getMonitoringSeconds()).atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli();
        ChatRecordVO chatRecordVO = null;
        List<String> adminRoleList = Arrays.asList(ImAdminEnum.values()).stream().map(ImAdminEnum::getValue).collect(Collectors.toList());
        for (String imGroupId : groupIdList) {
            List<ChatRecordVO> chatRecordVOList = chatRecordMongoService.getNonAdminMsgAndTime(adminRoleList, startTime, System.currentTimeMillis(), imGroupId);
            if (CollectionUtil.isNotEmpty(chatRecordVOList)) {
                chatRecordVO = Objects.isNull(chatRecordVO) || chatRecordVOList.iterator().next().getTimestamp() > chatRecordVO.getTimestamp() ? chatRecordVOList.iterator().next() : chatRecordVO;
            }
        }
        Long recentlyMsgTimestamp = Optional.ofNullable(chatRecordVO).map(ChatRecordVO::getTimestamp).orElse(null);
        if (Objects.isNull(recentlyMsgTimestamp)) {
            // 指定群聊内监控到无人说话 -> 免打扰检测
            LocalDateTime time = checkDisturb(adminMsgSendMonitoringDTO, nowTime);
            if (Objects.nonNull(time)) {
                // 在免到扰时间内 - > 发送延迟MQ
                long delaySeconds = (time.atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli() - nowTime.atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli()) / 1000;
                MonitoringGroupMqMsg monitoringGroupMqMsg = MonitoringGroupMqMsg.builder()
                        .groupIdList(groupIdList)
                        .adminMsgSendMonitoringDTO(adminMsgSendMonitoringDTO)
                        .build();
                mqMessageHandler.sendSelfDefineDelayMsg(monitoringGroupMsgTopic, monitoringGroupMsgTag, delaySeconds, monitoringGroupMqMsg);
                log.info("在免到扰时间内,继续发送延迟MQ监控,monitoringGroupMqMsg:{}", JSON.toJSONString(monitoringGroupMqMsg));
            } else {
                // 不再免到扰时间内 -> 群聊内发送系统消息
                CommonResponse<MsgVO> msgVOCommonResponse = messageManager.sendTextMessageToGroup(CommonConstant.EM_ADMIN, adminMsgSendMonitoringDTO.getGroupId(), adminMsgSendMonitoringDTO.getContent());
                //自定义回调逻辑
                sendCallBack(adminMsgSendMonitoringDTO, msgVOCommonResponse.getData().getMsgId());
                log.info("不在免到扰时间内,直接在群聊内发送系统消息,adminMsgSendMonitoringDTO:{},msgVOCommonResponse:{}", JSON.toJSONString(adminMsgSendMonitoringDTO), JSON.toJSONString(msgVOCommonResponse));
            }
        } else {
            //指定群聊内监控到有人说话 -> 发送延迟消息继续监控
            long delaySeconds = (recentlyMsgTimestamp + adminMsgSendMonitoringDTO.getMonitoringSeconds() * 1000 - System.currentTimeMillis()) / 1000;
            MonitoringGroupMqMsg monitoringGroupMqMsg = MonitoringGroupMqMsg.builder()
                    .groupIdList(groupIdList)
                    .adminMsgSendMonitoringDTO(adminMsgSendMonitoringDTO)
                    .build();
            mqMessageHandler.sendSelfDefineDelayMsg(monitoringGroupMsgTopic, monitoringGroupMsgTag, delaySeconds, monitoringGroupMqMsg);
            log.info("监控到最近群聊发送过非系统消息,chatRecordVO:{},recentlyMsgTimestamp:{},monitoringGroupMqMsg:{}", JSON.toJSONString(chatRecordVO), recentlyMsgTimestamp, JSON.toJSONString(monitoringGroupMqMsg));
        }
    }

    /**
     * 免打扰检查
     *
     * @param adminMsgSendMonitoringDTO
     * @param nowTime
     * @return
     */
    @Override
    public LocalDateTime checkDisturb(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO, LocalDateTime nowTime) {
        LocalDateTime notdisturbStartTime = nowTime.withHour(adminMsgSendMonitoringDTO.getNotdisturbStartHour()).withMinute(adminMsgSendMonitoringDTO.getNotdisturbStartMinutes()).withSecond(0);
        LocalDateTime notdisturbEndTime = nowTime.plusDays(adminMsgSendMonitoringDTO.getIntervalDays()).withHour(adminMsgSendMonitoringDTO.getNotdisturbEndHour()).withMinute(adminMsgSendMonitoringDTO.getNotdisturbEndMinutes()).withSecond(0);
        long between = ChronoUnit.SECONDS.between(nowTime, notdisturbEndTime);
        if (adminMsgSendMonitoringDTO.getIntervalDays() > 0) {
            if (between > adminMsgSendMonitoringDTO.getIntervalDays() * 24 * 60 * 60) {
                notdisturbStartTime = notdisturbStartTime.minusDays(1);
                notdisturbEndTime = notdisturbEndTime.minusDays(1);
            }
        }
        if (notdisturbEndTime.isBefore(notdisturbStartTime)) {
            log.warn("免打扰开始时间不能晚于开始时间");
            return null;
        }
        if (nowTime.isAfter(notdisturbStartTime) && nowTime.isBefore(notdisturbEndTime)) {
            return notdisturbEndTime;
        }
        return null;
    }

    /**
     * 自定义回调逻辑
     *
     * @param adminMsgSendMonitoringDTO
     * @param msgId
     */
    private void sendCallBack(AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO, String msgId) {
        if (StringUtil.isBlank(adminMsgSendMonitoringDTO.getCallBackUrl())) {
            return;
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> payload = new HashMap<>();
            payload.put("businessJSON", adminMsgSendMonitoringDTO.getBusinessJSON());
            payload.put("msgId", msgId);
            String url = adminMsgSendMonitoringDTO.getCallBackUrl();
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
            restTemplate.postForEntity(url, requestEntity, Void.class);
            log.info("invoke sendCallBack success,sendDelayMsgByAdminDTO:{},msgId:{}", JSON.toJSONString(adminMsgSendMonitoringDTO), msgId);
        } catch (Exception e) {
            log.error("invoke sendCallBack error,sendDelayMsgByAdminDTO:{},msgId:{}", JSON.toJSONString(adminMsgSendMonitoringDTO), msgId, e);
        }
    }

    /**
     * 通过群聊ID和用户ucUserId获取所有消息记录
     * @param request
     * @return
     */
    @Override
    public List<ImMsgRecordVO> getChatRecordByGroupIdAndUcUserId(ImMsgInspectionRequest request) {
        List<ImMsgRecordVO> list = new ArrayList<>();
        log.info("通过群聊ID和用户ucUserId获取所有消息记录, request:{}", request);
        if (Objects.isNull(request) || (StringUtils.isBlank(request.getGroupId()) || Objects.isNull(request.getUcUserId())
                || Objects.isNull(request.getUserRole()) || Objects.isNull(request.getStartTime()) || Objects.isNull(request.getEndTime()))) {
            return list;
        }
        list = chatRecordMongoService.getChatRecordsByGroupIdAndTime(request);
        //标记群聊已读未读
        chatReadRecordService.fillMsgAllReaderInfo(list, request);
        return list;
    }

    @Override
    public ChatRecordDTO getMsgRecordById(Long msgId, String groupId, Long ucUserId, Integer userType) {
        if (Objects.isNull(msgId)) {
            return null;
        }
        ChatRecord chatRecord = chatRecordMongoService.getChatByGroupIdAndUserIdAndMsgId(msgId, groupId, ucUserId, userType);
        if (Objects.isNull(chatRecord)) {
            return null;
        }
        ChatRecordDTO chatRecordDTO = BeanMapper.map(chatRecord, ChatRecordDTO.class);
        if (Objects.nonNull(chatRecord.getPayload()) && CollectionUtil.isNotEmpty(chatRecord.getPayload().getExt())) {
            chatRecordDTO.setExt(chatRecord.getPayload().getExt());
        }
        if (Objects.nonNull(chatRecord.getPayload()) && CollectionUtil.isNotEmpty(chatRecord.getPayload().getBodies())) {
            chatRecordDTO.setBodies(chatRecord.getPayload().getBodies().iterator().next());
        }
        return chatRecordDTO;
    }

    @Override
    public void updatePreAuditMsgByMsgId(ImPreAuditMsgDTO imPreAuditMsgDTO) {
        log.info("修改处方im审核消息,{}", JSONUtil.toJsonStr(imPreAuditMsgDTO));
        if (ObjectUtil.isNull(imPreAuditMsgDTO)) {
            log.error("参数不能为空");
            return;
        }
        Long msgId = imPreAuditMsgDTO.getMsgId();
        if (ObjectUtil.isNull(msgId)) {
            log.error("消息id不能为空");
            return;
        }
        chatRecordMongoService.updatePreAuditMsgByMsgId(imPreAuditMsgDTO);
    }

    @Override
    public Boolean getMsgHasItBeenRead(ImMsgReadRequest imMsgReadRequest) {
        List<ChatRecordVO> chatRecordVOS = new ArrayList<>();
        if (ObjectUtil.isNotNull(imMsgReadRequest.getMsgId())) {
            chatRecordVOS = chatRecordMongoService.listVOByMsgIds(Collections.singletonList(imMsgReadRequest.getMsgId()));
        } else {
            chatRecordVOS = chatRecordMongoService.listGroupMessagesWithTimeV2(imMsgReadRequest.getGroupId(), imMsgReadRequest.getFrom(),
                    imMsgReadRequest.getStartTime(), imMsgReadRequest.getEndTime(), Collections.singletonList(imMsgReadRequest.getMsgType()));
        }
        if (CollUtil.isEmpty(chatRecordVOS)) {
            return Boolean.FALSE;
        }
        if (MapUtil.isNotEmpty(imMsgReadRequest.getMsgBody())) {
            Map<String, Object> msgBody = imMsgReadRequest.getMsgBody();
            chatRecordVOS = chatRecordVOS.stream()
                    .filter(vo -> {
                        Map<String, Object> bodies = vo.getBodies();
                        // bodies 不为空并且包含 msgBody 的所有键值对
                        return MapUtil.isNotEmpty(bodies) &&
                                msgBody.entrySet().stream()
                                        .allMatch(e -> Objects.equals(bodies.get(e.getKey()), e.getValue()));
                    })
                    .collect(Collectors.toList());
        }
        if (CollUtil.isEmpty(chatRecordVOS)) {
            return Boolean.FALSE;
        }
        chatReadRecordService.fillMsgAllReaderInfo(chatRecordVOS);
        return chatRecordVOS.stream()
                .flatMap(vo -> CollUtil.emptyIfNull(vo.getReaders()).stream())
                .anyMatch(r -> StrUtil.equals(r.getEmUserId(), imMsgReadRequest.getReadPerson()));
    }

    @Override
    public void updateRecallByMsgIds(List<Long> msgIds) {
        if (CollUtil.isEmpty(msgIds)) {
            log.warn("消息批量撤回消息id不能为空");
            return;
        }
        chatRecordMongoService.updateRecallByMsgIds(msgIds);
    }

    @Override
    public PageResult<ChatRecordVO> conditionQueryImMsg(QueryImMsgRequest request) {
        if (StrUtil.isEmpty(request.getGroupId()) && ObjectUtil.isNull(request.getMsgId())) {
            Integer groupType = request.getGroupType();
            if (ObjectUtil.isNull(groupType)) {
                throw new BusinessException(ResultStatus.PARAM_ERROR.getCode(), "群聊类型不能为空");
            }
            String groupId = StrUtil.EMPTY;
            GroupBaseInfoVO groupBaseInfoVO = null;
            if (ObjectUtil.equals(groupType, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()) && ObjectUtil.isNotNull(request.getUcDoctorId())) {
                CommonResponse<String> doctorDaGroupId = groupService.getDoctorDaGroupId(request.getUcDoctorId());
                groupId = doctorDaGroupId.getData();
            } else if (ObjectUtil.equals(groupType, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()) && ObjectUtil.isNotNull(request.getUcDoctorId()) && ObjectUtil.isNotNull(request.getUcPatientId())) {
                groupBaseInfoVO = groupService.getGroupBaseInfoByBusinessInfo(request.getUcDoctorId(), String.valueOf(request.getUcPatientId()), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            } else if (ObjectUtil.equals(groupType, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()) && ObjectUtil.isNotNull(request.getUcDoctorId()) && ObjectUtil.isNotNull(request.getUcPatientId())) {
                groupBaseInfoVO = groupService.getGroupBaseInfoByBusinessInfo(request.getUcPatientId(), String.valueOf(request.getUcDoctorId()), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            } else if (ObjectUtil.equals(groupType, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue()) && ObjectUtil.isNotNull(request.getUcPatientId())) {
                groupBaseInfoVO = groupService.getGroupBaseInfoByBusinessInfo(request.getUcPatientId(), String.valueOf(-1), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
            }
            groupId = StrUtil.isNotEmpty(groupId) ? groupId : ObjectUtil.isNotNull(groupBaseInfoVO) ? groupBaseInfoVO.getGroupId() : StrUtil.EMPTY;
            request.setGroupId(groupId);
        }
        if (StrUtil.isEmpty(request.getGroupId()) && ObjectUtil.isNull(request.getMsgId())) {
            throw new BusinessException(ResultStatus.BUSINESS_ERROR.getCode(), "未查询到群聊id");
        }
        return chatRecordMongoService.conditionQueryImMsg(request);
    }

    /**
     * 为了客户端展示
     */
    public Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                org.apache.commons.lang3.tuple.Pair.of(ImMsgConstant.BODY_VISIBLE_SETTING, imMsgSettingConfig.getPushChatSummaryMsgVisibleSetting()),
                org.apache.commons.lang3.tuple.Pair.of(ImMsgConstant.BODY_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getAiAgentMsgRedDotReminderSetting())
        );
    }

    /**
     * 构建额外配置（为了入库）
     */
    public Map<String, Object> buildSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put(ImMsgConstant.EXT_VISIBLE_SETTING, imMsgSettingConfig.getPushChatSummaryMsgVisibleSetting());
        extMap.put(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getAiAgentMsgRedDotReminderSetting());
        extMap.put("em_ignore_notification", Boolean.TRUE);
        return extMap;
    }
}
