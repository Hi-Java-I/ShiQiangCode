package com.drstrong.health.im.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.AITrackEnum;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.AiSceneCodeWorkOrderTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.MsgReadNotifyDelayMqMsg;
import com.drstrong.health.common.mq.MsgReadNotifyMqMsg;
import com.drstrong.health.common.request.im.ImMsgInspectionRequest;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.im.domain.mongo.*;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.feign.plus.AIAssistantFeignPlus;
import com.drstrong.health.im.mq.utils.MqMessageHandler;
import com.drstrong.health.im.service.ChatReadRecordRecommendServer;
import com.drstrong.health.im.service.IChatReadRecordService;
import com.drstrong.health.im.service.IGroupMemberSnapshotService;
import com.drstrong.health.im.service.eventtrace.aiTrack.AiTrackEvent;
import com.drstrong.health.im.service.eventtrace.aiTrack.AiTrackEventRecordFactory;
import com.drstrong.health.im.service.mongo.IChatReadRecordMongoService;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.IGroupMemberSnapshotMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.drstrong.health.common.enums.AccountTypeEnum.getUserTypeByAccountType;


@Service
@Slf4j
public class ChatReadRecordServiceImpl implements IChatReadRecordService {

    @Resource
    private IChatReadRecordMongoService chatReadRecordMongoService;

    @Resource
    private IGroupMemberSnapshotMongoService groupMemberSnapshotMongoService;

    @Resource
    private IGroupMemberSnapshotService groupMemberSnapshotService;

    @Resource
    private IChatRecordMongoService chatRecordMongoService;

    @Resource
    private ImGroupMongoService groupMongoService;

    @Resource
    ChatReadRecordRecommendServer chatReadRecordRecommendServer;

    @Value("#{${im.readUnread.off.role}}")
    private List<Integer> imReadUnreadOffRoleList;

    @Resource
    private Redisson redisson;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${msgReadKey.expire:3600}")
    private Integer msgReadKeyExpire;

    @Value("${create.underConsultationWaitForReply.backlog.delay.seconds:30}")
    private Integer createUnderConsultationWaitForReplyBacklogDelaySeconds;

    @Value("${im.msg.read.notify.topic}")
    private String megReadNotifyTopic;

    @Value("${im.msg.read.delay.notify.topic}")
    private String megReadDelayNotifyTopic;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private RedisTemplate<String, String> stringRedisTemplate;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Override
    public Boolean getImReadUnreadSwitch() {
        Integer userType = UserUtil.getIdentityType();
        return CollectionUtils.isEmpty(imReadUnreadOffRoleList) || !imReadUnreadOffRoleList.contains(userType);
    }

    /**
     * 更新消息已读
     *
     * @param msgId    环信消息ID
     * @param emUserId 环信ID
     */
    @Override
    public void updateMsgReader(Long msgId, String emUserId) {
        log.info("修改IM消息已读人,msgId:{},from:{}", msgId, emUserId);
        if (ObjectUtil.isNull(msgId) || StrUtil.isEmpty(emUserId)) {
            return;
        }
        Long ucUserId = UserUtil.getUcUserIdByEmUserId(emUserId);
        UserTypeEnum userType = UserUtil.getUcUserTypeByEmUserId(emUserId);
        addLockUpdateMsgReader(msgId, ucUserId, emUserId, userType.getValue());
    }

    /**
     * 批量更新消息已读
     *
     * @param msgIdList
     */
    @Override
    public void batchUpdateMsgReader(List<Long> msgIdList) {
        if (CollectionUtils.isEmpty(msgIdList)) {
            return;
        }
        log.info("invoke ChatReadRecordServiceImpl.banchUpdateMsgReader msgIdList:{}", JSON.toJSON(msgIdList));
        Long ucUserId = UserUtil.getUserId();
        Integer identityType = UserUtil.getIdentityType();
        String emUserId = UserUtil.getEmUserId(ucUserId, UserUtil.getRole());
        msgIdList.forEach(msgId -> addLockUpdateMsgReader(msgId, ucUserId, emUserId, identityType));

        //ai轨迹埋点- 患者已读
        patientHasReadAiTrace(msgIdList, ucUserId);
    }

    private void patientHasReadAiTrace(List<Long> msgIdList, Long ucUserId) {
        if (AccountTypeEnum.isPatient(UserUtil.getRole())) {
            String info = processMsgIds(msgIdList, ucUserId);
            if (StrUtil.isNotEmpty(info)) {
                String[] split = info.split(":");
                Long ucDoctorId = Long.valueOf(split[0]);
                Long ucPatientId = Long.valueOf(split[1]);
                String sceneCode = split[2];
                try {
                    if (StrUtil.isNotBlank(sceneCode)) {
                        //ai轨迹埋点
                        eventTraceSDK.preSaveBusinessEventRecord(new AiTrackEvent(sceneCode), new AiTrackEventRecordFactory(ucDoctorId, ucPatientId, sceneCode, aiAssistantFeignPlus, AITrackEnum.PATIENT_READ_MESSAGE.getDesc()));
                    }
                } catch (Exception e) {
                    log.error("ai处理轨迹埋点异常", e);
                }
            }
        }
    }

    /**
     * 患者已读，获取ai触发信息
     *
     * @param msgIdList
     * @param ucUserId
     * @return
     */
    private String processMsgIds(List<Long> msgIdList, Long ucUserId) {
        for (Long msgId : msgIdList) {
            for (AiSceneCodeWorkOrderTypeEnum value : AiSceneCodeWorkOrderTypeEnum.values()) {
                String key = RedisKeyGenerator.genMsgToAiScene(ucUserId,String.valueOf(msgId),value.getName());
                Object o = redisTemplate.opsForValue().get(key);
                if (o != null) {
                    redisTemplate.delete(key);
                    return o.toString();
                }
            }
        }
        return null;
    }


    /**
     * 加锁修改消息已读
     */
    public void addLockUpdateMsgReader(Long msgId, Long ucUserId, String emUserId, Integer identityType) {
        log.info("invoke ChatReadRecordServiceImpl.addLockUpdateMsgReader,msgId:{},emUserId:{}", msgId, emUserId);
        String lockKey = "updateMsgReader#" + msgId;
        RLock lock = redisson.getLock(lockKey);
        try {
            //加分布式锁:等待1s、有续命、可重入
            if (lock.tryLock(3, TimeUnit.SECONDS)) {
                ChatRecord chatRecord = chatRecordMongoService.getEmUserIdAndGroupIdByMsgId(msgId);
                if (ObjectUtil.isNull(chatRecord)) {
                    log.warn("通过msgId未查询到groupId, msgId:{},", msgId);
                    cacheMsgRead(msgId, emUserId);
                    //双重校验
                    ChatRecord retryChatRecord = chatRecordMongoService.getEmUserIdAndGroupIdByMsgId(msgId);
                    if (ObjectUtil.isNotNull(retryChatRecord)) {
                        log.info("环信回调保存ChatRecord成功，处理缓存数据,msgId:{},emUserId:{}", msgId, emUserId);
                        cacheUpdateMsgChatRead(msgId);
                    }
                    return;
                }
                if (StrUtil.equals(emUserId, chatRecord.getFrom())) {
                    //自己发送的消息不标记自己已读
                    return;
                }
                String groupId = chatRecord.getTo();
                List<GroupMember> groupMembersInfo = groupMongoService.getGroupMembersInfo(groupId);
                ChatReadRecord chatReadRecord = chatReadRecordMongoService.getChatReadRecordByMsgId(msgId);
                if (Objects.isNull(chatReadRecord)) {
                    log.info("消息已读记录不存在,msgId:{}", msgId);
                    chatReadRecord = initChatReadRecord(msgId, groupId);
                }
                boolean isSnapshotUser = isSnapshotUser(chatReadRecord, ucUserId, identityType);
                List<ReadMsgMember> readMsgMemberList = getReadMsgMemberList(chatReadRecord, isSnapshotUser);
                if (isAlreadyRead(readMsgMemberList, emUserId)) {
                    log.warn("该条消息已被用户读取, msgId:{}, from:{}", msgId, ucUserId);
                    return;
                }
                ReadMsgMember readMsg = createReadMsgMember(identityType, ucUserId, emUserId, groupMembersInfo);
                readMsgMemberList.add(readMsg);
                chatReadRecordMongoService.updateMsgReaderByMsgId(msgId, readMsgMemberList, isSnapshotUser);
                //消息已读后的MQ
                MsgReadNotifyMqMsg msgReadNotifyMqMsg = MsgReadNotifyMqMsg.builder()
                        .msgId(msgId)
                        .ucUserId(ucUserId)
                        .identityType(identityType)
                        .build();
                mqMessageHandler.sendMsg(megReadNotifyTopic, null, msgReadNotifyMqMsg);
                //消息已读后的延迟MQ
                MsgReadNotifyDelayMqMsg msgReadNotifyDelayMqMsg = MsgReadNotifyDelayMqMsg.builder()
                        .msgRead(Boolean.TRUE)
                        .msgId(msgId)
                        .ucUserId(ucUserId)
                        .identityType(identityType)
                        .build();
                mqMessageHandler.sendSelfDefineDelayMsg(megReadDelayNotifyTopic, null, createUnderConsultationWaitForReplyBacklogDelaySeconds, msgReadNotifyDelayMqMsg);
            } else {
                log.error("加锁失败更新已读记录异常,msgId:{}, emUserId:{}", msgId, emUserId);
            }
        } catch (Exception e) {
            log.error("invoke addLockUpdateMsgReader error", e);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 批量处理群聊的im消息已读未读列表
     *
     * @param chatRecordVOList
     */
    @Override
    public void fillMsgReaderInfo(List<ChatRecordVO> chatRecordVOList) {
        try {
            UserTypeEnum userTypeEnum = UserTypeEnum.getByValue(UserUtil.getIdentityType());
            String emUserId = UserUtil.getEmUserId(UserUtil.getUserId(), userTypeEnum);
            List<Long> msgIdList = chatRecordVOList.stream().map(ChatRecordVO::getMsgId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(msgIdList)) {
                return;
            }
            log.info("start invoke ChatReadRecordServiceImpl.fillMsgReaderInfo chatRecordVOList:{}", JSONObject.toJSON(chatRecordVOList));
            Map<Long, ChatReadRecord> readRecordMap = Optional.ofNullable(chatReadRecordMongoService.getChatReadRecordByMsgIdList(msgIdList)).orElse(Lists.newArrayList())
                    .stream().collect(Collectors.toMap(ChatReadRecord::getMsgId, Function.identity()));
            List<String> groupMemberSnapshotIdList = chatRecordVOList.stream().map(ChatRecordVO::getGroupMemberSnapshotId).collect(Collectors.toList());
            Map<String, GroupMemberSnapshot> groupMemberSnapshotMap = Optional.ofNullable(groupMemberSnapshotMongoService.getGroupMemberSnapshotByIdList(groupMemberSnapshotIdList)).orElse(Lists.newArrayList())
                    .stream().collect(Collectors.toMap(GroupMemberSnapshot::getId, Function.identity()));
            for (ChatRecordVO chatRecordVO : chatRecordVOList) {
                GroupMemberSnapshot groupMemberSnapshot = groupMemberSnapshotMap.get(chatRecordVO.getGroupMemberSnapshotId());
                if (Objects.isNull(groupMemberSnapshot) || CollectionUtils.isEmpty(groupMemberSnapshot.getGroupMembers())) {
                    log.warn("该消息的群快照记录为空,msgId:{}, groupId:{}", chatRecordVO.getMsgId(), chatRecordVO.getTo());
                    continue;
                }
                List<GroupMember> groupMembers = groupMemberSnapshot.getGroupMembers();

                chatRecordVO.setMsgRecipients(groupMembers.stream().map(g -> UserUtil.getEmUserId(g.getUserId(), UserTypeEnum.getByValue(g.getIdentityType()))).collect(Collectors.toList()));
                ChatReadRecord chatReadRecord = readRecordMap.get(chatRecordVO.getMsgId());

                if (Objects.isNull(chatReadRecord)) {
                    continue;
                }

                List<ReadMsgMember> reader = Optional.ofNullable(chatReadRecord.getReader()).orElse(Lists.newArrayList());
                List<ReadMsgMember> extraReaders = Optional.ofNullable(chatReadRecord.getExtraReaders()).orElse(Lists.newArrayList());

                // 自己的消息展示所有已读人，别人的消息只返回当前用户是否已读，减少数据量
                List<ChatRecordVO.MsgReaderInfoVo> readers = Lists.newArrayList();
                List<ChatRecordVO.MsgReaderInfoVo> extraReadersVO = Lists.newArrayList();
                String fromUser = chatRecordVO.getFrom();
                boolean isSelfMsg = StrUtil.equals(fromUser, emUserId);

                // bd和健管可以看别人的消息已读人员(全病程优化1.6)
                if (isSelfMsg || ObjectUtil.equal(userTypeEnum, UserTypeEnum.ASSISTANT) || ObjectUtil.equal(userTypeEnum, UserTypeEnum.DOCTOR_ASSISTANT)) {
                    reader.forEach(readMsgMember -> readers.add(buildMsgReaderInfoVo(readMsgMember)));
                    extraReaders.forEach(readMsgMember -> extraReadersVO.add(buildMsgReaderInfoVo(readMsgMember)));
                } else {
                    reader.stream().filter(r -> r != null && StrUtil.equals(emUserId, r.getEmUserId())).findFirst()
                            .ifPresent(readMsgMember -> readers.add(buildMsgReaderInfoVo(readMsgMember)));
                    extraReaders.stream().filter(r -> r != null && StrUtil.equals(emUserId, r.getEmUserId())).findFirst()
                            .ifPresent(readMsgMember -> readers.add(buildMsgReaderInfoVo(readMsgMember)));
                }
                chatRecordVO.setReaders(readers);
                chatRecordVO.setExtraReaders(extraReadersVO);

                // 处理指定消息体中的过期状态
                chatReadRecordRecommendServer.buildMsgExpireStatusByMsgType(chatRecordVOList);
            }
        } catch (Exception e) {
            log.error("查询历史消息已读记录异常", e);
        }
        log.info("end invoke ChatReadRecordServiceImpl.fillMsgReaderInfo chatRecordVOList:{}", JSONObject.toJSON(chatRecordVOList));
    }

    @Override
    public void fillMsgAllReaderInfo(List<ChatRecordVO> chatRecordVOList) {
        try {
            List<Long> msgIdList = chatRecordVOList.stream().map(ChatRecordVO::getMsgId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(msgIdList)) {
                return;
            }
            log.info("start invoke ChatReadRecordServiceImpl.fillMsgReaderInfo chatRecordVOList:{}", JSONObject.toJSON(chatRecordVOList));
            Map<Long, ChatReadRecord> readRecordMap = Optional.ofNullable(chatReadRecordMongoService.getChatReadRecordByMsgIdList(msgIdList)).orElse(Lists.newArrayList())
                    .stream().collect(Collectors.toMap(ChatReadRecord::getMsgId, Function.identity()));
            List<String> groupMemberSnapshotIdList = chatRecordVOList.stream().map(ChatRecordVO::getGroupMemberSnapshotId).collect(Collectors.toList());
            Map<String, GroupMemberSnapshot> groupMemberSnapshotMap = Optional.ofNullable(groupMemberSnapshotMongoService.getGroupMemberSnapshotByIdList(groupMemberSnapshotIdList)).orElse(Lists.newArrayList())
                    .stream().collect(Collectors.toMap(GroupMemberSnapshot::getId, Function.identity()));
            for (ChatRecordVO chatRecordVO : chatRecordVOList) {
                GroupMemberSnapshot groupMemberSnapshot = groupMemberSnapshotMap.get(chatRecordVO.getGroupMemberSnapshotId());
                if (Objects.isNull(groupMemberSnapshot) || CollectionUtils.isEmpty(groupMemberSnapshot.getGroupMembers())) {
                    log.warn("该消息的群快照记录为空,msgId:{}, groupId:{}", chatRecordVO.getMsgId(), chatRecordVO.getTo());
                    continue;
                }
                List<GroupMember> groupMembers = groupMemberSnapshot.getGroupMembers();

                chatRecordVO.setMsgRecipients(groupMembers.stream().map(g -> UserUtil.getEmUserId(g.getUserId(), UserTypeEnum.getByValue(g.getIdentityType()))).collect(Collectors.toList()));
                ChatReadRecord chatReadRecord = readRecordMap.get(chatRecordVO.getMsgId());

                if (Objects.isNull(chatReadRecord)) {
                    continue;
                }

                List<ReadMsgMember> reader = Optional.ofNullable(chatReadRecord.getReader()).orElse(Lists.newArrayList());
                List<ReadMsgMember> extraReaders = Optional.ofNullable(chatReadRecord.getExtraReaders()).orElse(Lists.newArrayList());

                List<ChatRecordVO.MsgReaderInfoVo> readers = Lists.newArrayList();
                List<ChatRecordVO.MsgReaderInfoVo> extraReadersVO = Lists.newArrayList();
                reader.forEach(readMsgMember -> readers.add(buildMsgReaderInfoVo(readMsgMember)));
                extraReaders.forEach(readMsgMember -> extraReadersVO.add(buildMsgReaderInfoVo(readMsgMember)));
                chatRecordVO.setReaders(readers);
                chatRecordVO.setExtraReaders(extraReadersVO);
            }
        } catch (Exception e) {
            log.error("查询历史消息已读记录异常", e);
        }
        log.info("end invoke ChatReadRecordServiceImpl.fillMsgReaderInfo chatRecordVOList:{}", JSONObject.toJSON(chatRecordVOList));
    }

    @Override
    public ChatReadRecord initChatReadRecord(Long msgId, String groupId) {
        log.info("start invoke ChatReadRecordServiceImpl.initChatReadRecord msgId:{},groupId:{}", msgId, groupId);
        if (ObjectUtil.isNull(msgId) || StrUtil.isEmpty(groupId)) {
            log.error("初始化IM消息已读记录参数为空，msgId:{}, groupId:{}", msgId, groupId);
            return null;
        }
        ChatReadRecord chatReadRecord = chatReadRecordMongoService.getChatReadRecordByMsgId(msgId);
        if (ObjectUtil.isNotNull(chatReadRecord)) {
            log.warn("已存在消息已读记录,msgId:{}", msgId);
            return chatReadRecord;
        }
        String groupMemberSnapshotId = groupMemberSnapshotService.getOrInitLastGroupMemberSnapshotIdByGroupId(groupId);
        chatReadRecord = new ChatReadRecord();
        chatReadRecord.setMsgId(msgId);
        chatReadRecord.setReader(Lists.newArrayList());
        chatReadRecord.setExtraReaders(Lists.newArrayList());
        chatReadRecord.setGroupMemberSnapshotId(groupMemberSnapshotId);
        chatReadRecord.setCreatedAt(DateUtil.getCurrentDate());
        chatReadRecordMongoService.insertChatReadRecord(chatReadRecord);
        log.info("end invoke ChatReadRecordServiceImpl.initChatReadRecord msgId:{},groupId:{},groupMemberSnapshotId:{}", msgId, groupId, groupMemberSnapshotId);
        return chatReadRecord;
    }

    /**
     * 判断该用户是否已读该消息
     *
     * @param msgId
     * @param ucUserId
     * @return
     */
    @Override
    public Boolean checkMsgRead(Long msgId, Long ucUserId, Integer identityType) {
        if (Objects.isNull(msgId) || Objects.isNull(ucUserId)) {
            return Boolean.FALSE;
        }
        ChatReadRecord chatReadRecord = chatReadRecordMongoService.getChatReadRecordByMsgId(msgId);
        if (Objects.isNull(chatReadRecord) || CollectionUtils.isEmpty(chatReadRecord.getReader())) {
            log.warn("invoke checkMsgRead chatReadRecord is null");
            return Boolean.FALSE;
        }
        ReadMsgMember readMsgMember = Optional.ofNullable(chatReadRecord.getReader()).orElse(Lists.newArrayList()).stream().filter(s -> s.getUcUserId().equals(ucUserId) && s.getIdentityType().equals(identityType)).findFirst().orElse(null);
        return Objects.nonNull(readMsgMember);
    }
    @Override
    public Boolean checkMsgReadUcUser(Long msgId) {
        if (Objects.isNull(msgId) || Objects.isNull(UserUtil.getUserId())) {
            return Boolean.FALSE;
        }
        ChatReadRecord chatReadRecord = chatReadRecordMongoService.getChatReadRecordByMsgId(msgId);
        if (Objects.isNull(chatReadRecord) || CollectionUtils.isEmpty(chatReadRecord.getReader())) {
            log.warn("invoke checkMsgRead chatReadRecord is null");
            return Boolean.FALSE;
        }

        ReadMsgMember readMsgMember = Optional.ofNullable(chatReadRecord.getReader()).orElse(Lists.newArrayList()).stream().filter(s -> s.getUcUserId().equals(UserUtil.getUserId()) && s.getIdentityType().equals(getUserTypeByAccountType(UserUtil.getRole()))).findFirst().orElse(null);
        return Objects.nonNull(readMsgMember);
    }
    @Override
    public void handleCacheMsgReadRecord(Long msgId) {
        cacheUpdateMsgChatRead(msgId);
    }

    private ChatRecordVO.MsgReaderInfoVo buildMsgReaderInfoVo(ReadMsgMember readMsgMember) {
        return ChatRecordVO.MsgReaderInfoVo.builder()
                .ucUserId(readMsgMember.getUcUserId())
                .userName(readMsgMember.getUserName())
                .emUserId(readMsgMember.getEmUserId())
                .identityType(readMsgMember.getIdentityType())
                .headUrl(readMsgMember.getHeadUrl())
                .build();
    }

    private boolean isSnapshotUser(ChatReadRecord chatReadRecord, Long ucUserId, Integer identityType) {
        return groupMemberSnapshotMongoService.getGroupMemberSnapshotById(chatReadRecord.getGroupMemberSnapshotId())
                .getGroupMembers().stream()
                .filter(Objects::nonNull)
                .anyMatch(s -> ObjectUtil.equals(s.getUserId(), ucUserId) && ObjectUtil.equals(s.getIdentityType(), identityType));
    }

    private List<ReadMsgMember> getReadMsgMemberList(ChatReadRecord chatReadRecord, boolean isSnapshotUser) {
        if (isSnapshotUser) {
            return Optional.ofNullable(chatReadRecord.getReader()).orElse(new ArrayList<>());
        } else {
            return Optional.ofNullable(chatReadRecord.getExtraReaders()).orElse(new ArrayList<>());
        }
    }

    private boolean isAlreadyRead(List<ReadMsgMember> readMsgMemberList, String emUserId) {
        return readMsgMemberList.stream().anyMatch(s -> StrUtil.equals(s.getEmUserId(), emUserId));
    }

    private ReadMsgMember createReadMsgMember(Integer identityType, Long ucUserId, String emUserId, List<GroupMember> groupMembersInfo) {
        ReadMsgMember readMsg = new ReadMsgMember();
        readMsg.setIdentityType(identityType);
        readMsg.setUcUserId(ucUserId);
        readMsg.setEmUserId(emUserId);
        readMsg.setReadTime(DateUtil.getCurrentDate());
        groupMembersInfo.stream()
                .filter(m -> m != null && ObjectUtil.equals(m.getUserId(), ucUserId) && ObjectUtil.equals(m.getIdentityType(), identityType))
                .findFirst()
                .ifPresent(m -> {
                    readMsg.setUserName(m.getUsername());
                    readMsg.setHeadUrl(m.getHeadUrl());
                });
        return readMsg;
    }

    private void cacheMsgRead(Long msgId, String emUserId) {
        //环信消息回调未过来导致，先把已读记录放入内存
        log.info("缓存消息已读状态,msgId:{},emUserId:{}", msgId, emUserId);
        String key = RedisKeyGenerator.genImMsgReadKey(StrUtil.toString(msgId));
        redisTemplate.opsForList().leftPush(key, emUserId);
        redisTemplate.expire(key, msgReadKeyExpire, TimeUnit.SECONDS);
    }

    private void cacheUpdateMsgChatRead(Long msgId) {
        if (ObjectUtil.isNull(msgId)) {
            log.error("cacheUpdateMsgChatRead msgId is null");
            return;
        }
        String key = RedisKeyGenerator.genImMsgReadKey(StrUtil.toString(msgId));
        if (redisTemplate.hasKey(key)) {
            List<Object> range = redisTemplate.opsForList().range(key, 0, -1);
            if (CollUtil.isEmpty(range)) {
                return;
            }
            redisTemplate.delete(key);
            Set<String> emUserIdSet = range.stream().map(Object::toString).collect(Collectors.toSet());
            for (String emUserId : emUserIdSet) {
                log.info("处理缓存消息已读记录,msgId:{}, emUserId:{}", msgId, emUserId);
                try {
                    Long ucUserId = UserUtil.getUcUserIdByEmUserId(emUserId);
                    Integer identityType = UserUtil.getUcUserTypeByEmUserId(emUserId).getValue();
                    addLockUpdateMsgReader(msgId, ucUserId, emUserId, identityType);
                } catch (Exception e) {
                    log.error("缓存消息已读记录更新失败", e);
                }
            }
        }
    }

    /**
     * 根据群组ID判断该消息是否被群主已读
     * @param groupId
     * @return
     */
    @Override
    public Boolean checkMsgReadByGroupId(Long groupId) {
        ImGroup group = groupMongoService.getGroupByGroupId(String.valueOf(groupId));
        if(Objects.isNull(group)){
            log.info("该群组不存在");
            return false;
        }
        GroupMember ownerInfo = group.getOwnerInfo();
        ChatRecord chatRecord=chatReadRecordMongoService.getFirstChatReadRecordByTo(groupId);
        if(Objects.isNull(chatRecord)){
            log.info("该群组不存在记录");
            return false;
        }
        return checkMsgRead(chatRecord.getMsgId(),ownerInfo.getUserId(),ownerInfo.getIdentityType());
    }
    @Override
    public Boolean checkMsgReadByGroupIdUcUser(Long groupId) {
        ChatRecord chatRecord=chatReadRecordMongoService.getLatestChatReadRecordByTo(groupId);
        if(Objects.isNull(chatRecord)){
            log.info("该群组不存在记录");
            return false;
        }
        return checkMsgReadUcUser(chatRecord.getMsgId());
    }


    @Override
    public void fillMsgAllReaderInfo(List<ImMsgRecordVO> imMsgRecordVOList, ImMsgInspectionRequest request) {
        try {
            // 找出所有的消息ID
            List<Long> msgIdList = imMsgRecordVOList.stream().map(ImMsgRecordVO::getMsgId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(msgIdList)) {
                return;
            }
            log.info("start invoke ChatReadRecordServiceImpl.fillMsgAllReaderInfo imMsgRecordVOList:{}", JSONObject.toJSON(imMsgRecordVOList));
            // 根据消息ID去查找对应的已读消息记录，并转换成Map
            Map<Long, ChatReadRecord> readRecordMap = Optional.ofNullable(chatReadRecordMongoService.getChatReadRecordByMsgIdList(msgIdList)).orElse(Lists.newArrayList())
                    .stream().collect(Collectors.toMap(ChatReadRecord::getMsgId, Function.identity()));
            // 获取群成员ID
            List<String> groupMemberSnapshotIdList = imMsgRecordVOList.stream().map(ImMsgRecordVO::getGroupMemberSnapshotId).collect(Collectors.toList());
            Map<String, GroupMemberSnapshot> groupMemberSnapshotMap = Optional.ofNullable(groupMemberSnapshotMongoService.getGroupMemberSnapshotByIdList(groupMemberSnapshotIdList)).orElse(Lists.newArrayList())
                    .stream().collect(Collectors.toMap(GroupMemberSnapshot::getId, Function.identity()));
            for (ImMsgRecordVO imMsgRecordVO : imMsgRecordVOList) {
                GroupMemberSnapshot groupMemberSnapshot = groupMemberSnapshotMap.get(imMsgRecordVO.getGroupMemberSnapshotId());
                if (Objects.isNull(groupMemberSnapshot) || CollectionUtils.isEmpty(groupMemberSnapshot.getGroupMembers())) {
                    log.warn("该消息的群快照记录为空,msgId:{}, groupId:{}", imMsgRecordVO.getMsgId(), imMsgRecordVO.getTo());
                    continue;
                }
                List<GroupMember> groupMembers = groupMemberSnapshot.getGroupMembers();
                imMsgRecordVO.setMsgRecipients(groupMembers.stream().map(g -> UserUtil.getEmUserId(g.getUserId(), UserTypeEnum.getByValue(g.getIdentityType()))).collect(Collectors.toList()));
                ChatReadRecord chatReadRecord = readRecordMap.get(imMsgRecordVO.getMsgId());
                if (Objects.isNull(chatReadRecord)) {
                    continue;
                }
                List<ReadMsgMember> reader = Optional.ofNullable(chatReadRecord.getReader()).orElse(Lists.newArrayList());
                List<ReadMsgMember> extraReaders = Optional.ofNullable(chatReadRecord.getExtraReaders()).orElse(Lists.newArrayList());
                List<ImMsgRecordVO.MsgReaderInfoVo> readers = Lists.newArrayList();
                List<ImMsgRecordVO.MsgReaderInfoVo> extraReadersVO = Lists.newArrayList();
                reader.forEach(readMsgMember -> readers.add(buildAllMsgReaderInfoVo(readMsgMember)));
                extraReaders.forEach(readMsgMember -> extraReadersVO.add(buildAllMsgReaderInfoVo(readMsgMember)));
                imMsgRecordVO.setReaders(readers);
                imMsgRecordVO.setExtraReaders(extraReadersVO);
            }
        } catch (Exception e) {
            log.error("查询历史消息已读记录异常", e);
        }
        log.info("end invoke ChatReadRecordServiceImpl.fillMsgReaderInfo chatRecordVOList:{}", JSONObject.toJSON(imMsgRecordVOList));
    }

    private ImMsgRecordVO.MsgReaderInfoVo buildAllMsgReaderInfoVo(ReadMsgMember readMsgMember) {
        return ImMsgRecordVO.MsgReaderInfoVo.builder()
                .ucUserId(readMsgMember.getUcUserId())
                .userName(readMsgMember.getUserName())
                .emUserId(readMsgMember.getEmUserId())
                .identityType(readMsgMember.getIdentityType())
                .headUrl(readMsgMember.getHeadUrl())
                .build();
    }
}

