package com.drstrong.health.im.manager.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.im.domain.dto.MessageOperationDTO;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.domain.mongo.MessageOperationUserInfo;
import com.drstrong.health.im.entity.MessageOperationLog;
import com.drstrong.health.im.entity.MessageOperationStats;
import com.drstrong.health.im.handler.CommonHandler;
import com.drstrong.health.im.manager.MessageOperationManager;
import com.drstrong.health.im.remote.UserRemoteApiPlus;
import com.drstrong.health.im.service.IMessageOperationLogService;
import com.drstrong.health.im.service.IMessageOperationStatsService;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MessageOperationManagerImpl implements MessageOperationManager {

    @Resource
    private IMessageOperationLogService messageOperationLogService;

    @Resource
    private IMessageOperationStatsService messageOperationStatsService;

    @Autowired
    private ImGroupMongoService imGroupMongoService;

    @Autowired
    private IChatRecordMongoService chatRecordMongoService;

    @Autowired
    private CommonHandler commonHandler;

    @Value("#{'${im.messageOperation.permission.role:3,4}'.split(',')}")
    private List<Integer> permissionRoles = new ArrayList<>();

    @Value("#{'${im.messageOperation.msgType:20001,50800,50801}'.split(',')}")
    private List<Integer> permissionMsgTypeList = new ArrayList<>();

    @Value("#{'${im.message.operationType:1,2,3}'.split(',')}")
    private List<Integer> permissionOperationTypeList = new ArrayList<>();

    @Autowired
    private UserRemoteApiPlus userRemoteApiPlus;

    @Override
    @Transactional
    public void commonMessageOperate(MessageOperationDTO dto) {

        // 校验：权限校验 、参数校验
        checkAndFillMessageOperationDTO(dto);

        // 处理操作逻辑
        this.doHandleSaveOrUpdateMessageOperation(dto);

        // 处理统计信息 重新计算统计信息
        this.doHandleMessageOperationStats(dto);
    }

    @Override
    public void doHandleSaveOrUpdateMessageOperation(MessageOperationDTO dto) {
        MessageOperationLog operationLog = messageOperationLogService.getUniqMessageOperationLog(dto.getMsgId(), dto.getUcUserId(), dto.getRole());

        if (operationLog == null) {
            doHandleSaveMessageOperation(dto);
            return;
        }

        // 处理更新同一个用户的多次操作
        doHandleUpdateMessageOperation(dto, operationLog);
    }

    @Override
    public void doHandleMessageOperationStats(MessageOperationDTO dto) {
        // 获取基本信息
        MessageOperationStats messageOperationStats = fillMessageBaseInfo(dto);

        // 每次直接查询统计  不要累加
        List<MessageOperationLog> msgOperationLogs = messageOperationLogService.listByMsgId(dto.getMsgId());
        AssertUtils.notTrue(CollectionUtil.isEmpty(msgOperationLogs), "统计信息异常");

        long likeCount = msgOperationLogs.stream().filter(msgOperationLog ->
                msgOperationLog.getFeedbackStatus() == MessageOperationLog.FEEDBACK_STATUS_LIKE).count();

        long dislikeCount = msgOperationLogs.stream().filter(msgOperationLog ->
                msgOperationLog.getFeedbackStatus() == MessageOperationLog.FEEDBACK_STATUS_DISLIKE).count();

        long recallCount = msgOperationLogs.stream().filter(msgOperationLog ->
                msgOperationLog.getRecallStatus() == MessageOperationLog.RECALL_STATUS_YES).count();

        messageOperationStats.setTotalLikeCount((int) likeCount).setTotalDislikeCount((int) dislikeCount).setTotalRecallCount((int) recallCount);

        // 保存更新统计信息
        messageOperationStatsService.saveOrUpdate(messageOperationStats);

        // 处理实际业务逻辑   如聊天记录的赞、点踩、撤回  等信息
        doHandleBusinessLogic(dto, msgOperationLogs);

    }

    private MessageOperationStats fillMessageBaseInfo(MessageOperationDTO dto) {
        Date now = new Date();
        MessageOperationStats messageOperationStats = messageOperationStatsService.getByMsgId(dto.getMsgId());

        // 没有记录 第一次统计时  先把基本信息补全  如果有记录则不需要再次补全基本信息
        if (messageOperationStats == null) {
            ChatRecord chatRecord = dto.getChatRecord();
            String messageSummary = commonHandler.getMessageSummary(chatRecord);
            Long ucDoctorId = commonHandler.getUcDoctorIdByGroupInfo(dto.getImGroup());
            Long ucPatientId = commonHandler.getUcPatientIdByGroupInfo(dto.getImGroup());

            messageOperationStats = new MessageOperationStats().setCreatedBy(dto.getUcUserId()).setCreatedAt(now)
                    .setMsgId(dto.getMsgId()).setMsgType(chatRecord.getMsgType())
                    .setMessageTime(new Date(chatRecord.getTimestamp())).setMessageSummary(messageSummary)
                    .setGroupId(dto.getImGroup().getGroupId()).setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId);
        }

        messageOperationStats.setLastOperationTime(now).setLastOperationType(dto.getOperationType())
                .setChangedAt(now).setChangedBy(dto.getUcUserId());
        return messageOperationStats;
    }

    private void doHandleBusinessLogic(MessageOperationDTO dto, List<MessageOperationLog> msgOperationLogs) {

        ChatRecord updateRecord = new ChatRecord();
        updateRecord.setMsgId(dto.getChatRecord().getMsgId());

        // 统一记录所有用户行为  根据 ucUserIds 批量查询用户信息
        List<Long> ucUserIds = msgOperationLogs.stream().map(MessageOperationLog::getOperatorId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<SimpleUcUserVO> ucUserInfos = userRemoteApiPlus.getUcUserInfoByIdsPost(ucUserIds);
        Map<Long, SimpleUcUserVO> ucUserInfoMap = ucUserInfos.stream().collect(Collectors.toMap(SimpleUcUserVO::getId, i -> i));

        List<MessageOperationUserInfo> operationUsers = new ArrayList<>();
        msgOperationLogs.forEach(operationLog -> {
            if (operationLog.getFeedbackStatus() == MessageOperationLog.FEEDBACK_STATUS_LIKE) {
                MessageOperationUserInfo operationUserInfo = buildOperationUserInfo(MessageOperationStats.OPERATION_TYPE_LIKE, operationLog, ucUserInfoMap);
                operationUsers.add(operationUserInfo);
            }
            if (operationLog.getFeedbackStatus() == MessageOperationLog.FEEDBACK_STATUS_DISLIKE) {
                MessageOperationUserInfo operationUserInfo = buildOperationUserInfo(MessageOperationStats.OPERATION_TYPE_DISLIKE, operationLog, ucUserInfoMap);
                operationUsers.add(operationUserInfo);
            }
            if (operationLog.getRecallStatus() == MessageOperationLog.RECALL_STATUS_YES) {
                MessageOperationUserInfo operationUserInfo = buildOperationUserInfo(MessageOperationStats.OPERATION_TYPE_RECALL, operationLog, ucUserInfoMap);
                operationUsers.add(operationUserInfo);
            }
        });

        updateRecord.setOperationUsers(operationUsers);

        // 处理撤回业务逻辑
        if (dto.getOperationType() == MessageOperationStats.OPERATION_TYPE_RECALL) {
            updateRecord.setMsgStatus(-1).setRecallTimestamp(System.currentTimeMillis());
        }
        Query query = Query.query(Criteria.where("_id").is(dto.getChatRecord().get_id()));
        chatRecordMongoService.commonUpdate(updateRecord, query);
    }

    private MessageOperationUserInfo buildOperationUserInfo(Integer operationType, MessageOperationLog operationLog, Map<Long, SimpleUcUserVO> ucUserInfoMap) {
        SimpleUcUserVO simpleUcUserVO = new SimpleUcUserVO();
        if (CollectionUtil.isNotEmpty(ucUserInfoMap) && ucUserInfoMap.get(operationLog.getOperatorId()) != null) {
            simpleUcUserVO = ucUserInfoMap.get(operationLog.getOperatorId());
        }
        return new MessageOperationUserInfo()
                .setUcUserId(operationLog.getOperatorId())
                .setRole(operationLog.getOperatorRole())
                .setOperationType(operationType)
                .setOperationTimestamp(operationLog.getLastOperationTime().getTime())
                .setName(StrUtil.isNotEmpty(simpleUcUserVO.getRealName()) ? simpleUcUserVO.getRealName() : simpleUcUserVO.getNickname());
    }


    private void checkAndFillMessageOperationDTO(MessageOperationDTO dto) {
        // 校验权限
        AssertUtils.notTrue(!permissionRoles.contains(dto.getRole()), "无权限操作");

        // 校验操作类型
        AssertUtils.notTrue(!permissionOperationTypeList.contains(dto.getOperationType()), "暂不支持该操作类型");

        // 校验参数  填充参数
        ChatRecord chatRecord = chatRecordMongoService.getByMsgId(dto.getMsgId());
        AssertUtils.notTrue(chatRecord == null, "消息不存在");
        AssertUtils.notTrue(!Objects.equals(chatRecord.getChat_type(), "groupchat"), "只支持群聊消息的操作");

        // 校验消息操作类型  暂时放开限制  todo  后续需要打开
//        AssertUtils.notTrue(!permissionMsgTypeList.contains(chatRecord.getMsgType()), "不支持的消息操作类型");

        // 如果是撤回  校验该消息是否已被撤回
        if (dto.getOperationType() == MessageOperationStats.OPERATION_TYPE_RECALL) {
            AssertUtils.notTrue(chatRecord.getMsgStatus() == -1, "该消息已被撤回");
        }

        ImGroup imGroup = imGroupMongoService.getGroupInfo(chatRecord.getTo());
        AssertUtils.notTrue(imGroup == null, "群组不存在");

        dto.setImGroup(imGroup).setChatRecord(chatRecord);
    }

    private void doHandleUpdateMessageOperation(MessageOperationDTO dto, MessageOperationLog operationLog) {
        // 更新现有操作记录
        Date now = new Date();
        operationLog.setChangedBy(dto.getUcUserId());
        operationLog.setChangedAt(now);
        operationLog.setLastOperationTime(now);
        operationLog.setLastOperationType(dto.getOperationType());
        updateOperationCounts(operationLog, dto.getOperationType());
        messageOperationLogService.updateById(operationLog);
    }

    private void doHandleSaveMessageOperation(MessageOperationDTO dto) {
        // 创建新的操作记录
        Date now = new Date();
        MessageOperationLog operationLog = new MessageOperationLog().setMsgId(dto.getMsgId())
                .setOperatorId(dto.getUcUserId())
                .setOperatorRole(dto.getRole())
                .setCreatedBy(dto.getUcUserId())
                .setCreatedAt(now)
                .setLastOperationTime(now)
                .setLastOperationType(dto.getOperationType());
        initOperationCounts(operationLog, dto.getOperationType());
        messageOperationLogService.save(operationLog);
    }

    private void initOperationCounts(MessageOperationLog operationLog, Integer operationType) {

        switch (operationType) {
            case MessageOperationStats.OPERATION_TYPE_LIKE:
                operationLog.setFeedbackStatus(MessageOperationLog.FEEDBACK_STATUS_LIKE);
                break;
            case MessageOperationStats.OPERATION_TYPE_DISLIKE:
                operationLog.setFeedbackStatus(MessageOperationLog.FEEDBACK_STATUS_DISLIKE);
                break;
            case MessageOperationStats.OPERATION_TYPE_RECALL:
                operationLog.setRecallStatus(MessageOperationLog.RECALL_STATUS_YES);
                break;
            default:
                AssertUtils.notTrue(true, "Invalid operation type: " + operationType);
        }
    }

    private void updateOperationCounts(MessageOperationLog operationLog, Integer operationType) {
        if (operationType == MessageOperationStats.OPERATION_TYPE_RECALL) {
            // 撤回操作
            operationLog.setRecallStatus(MessageOperationLog.RECALL_STATUS_YES);
        }

        // 处理互斥逻辑
        if (operationType == MessageOperationStats.OPERATION_TYPE_LIKE ||
                operationType == MessageOperationStats.OPERATION_TYPE_DISLIKE) {

            // 点赞和点踩互斥
            if (operationType == MessageOperationStats.OPERATION_TYPE_LIKE) {
                if (operationLog.getFeedbackStatus() == MessageOperationLog.FEEDBACK_STATUS_LIKE) {
                    // 取消点赞
                    operationLog.setFeedbackStatus(MessageOperationLog.FEEDBACK_STATUS_NONE);
                } else {
                    // 点赞
                    operationLog.setFeedbackStatus(MessageOperationLog.FEEDBACK_STATUS_LIKE);
                }
            } else {
                if (operationLog.getFeedbackStatus() == MessageOperationLog.FEEDBACK_STATUS_DISLIKE) {
                    // 取消点踩
                    operationLog.setFeedbackStatus(MessageOperationLog.FEEDBACK_STATUS_NONE);
                } else {
                    // 点踩
                    operationLog.setFeedbackStatus(MessageOperationLog.FEEDBACK_STATUS_DISLIKE);
                }
            }
        }
    }
}
