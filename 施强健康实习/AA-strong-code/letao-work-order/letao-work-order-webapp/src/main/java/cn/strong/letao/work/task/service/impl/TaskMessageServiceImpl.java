package cn.strong.letao.work.task.service.impl;

import cn.strong.common.base.Result;
import cn.strong.leke.common.utils.BeanUtils;
import cn.strong.letao.msg.center.remote.api.MsgProducerRemoteApi;
import cn.strong.letao.msg.center.remote.api.model.producer.ProducerSendBatchDirectRequest;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.constants.task.TaskMsgTypeEnum;
import cn.strong.letao.work.order.constants.task.TaskRoleEnum;
import cn.strong.letao.work.order.model.dto.MessageDTO;
import cn.strong.letao.work.order.model.dto.MessageInfoDTO;
import cn.strong.letao.work.task.dao.TaskMsgRelationDao;
import cn.strong.letao.work.task.entity.TaskMsgRelation;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import cn.strong.letao.work.task.service.ITaskMessageService;
import cn.strong.letao.work.task.service.ITaskRoleService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * 消息发送工具类
 *
 * @author szz
 * @date 2023/4/4 16:29
 */
@Service
@Slf4j
public class TaskMessageServiceImpl implements ITaskMessageService {

    @Resource
    private ITaskRoleService taskRoleService;
    @Resource
    private TaskMsgRelationDao taskMsgRelationDao;

    @Resource
    private MsgProducerRemoteApi msgProducerRemoteApi;


    /**
     * 可以根据传入角色枚举，为不同的角色发送消息
     *
     * @param eventEnum
     * @param taskBody
     */
    public void sendMessageByRole(TaskEventEnum eventEnum, TaskEventMessage taskBody, MessageInfoDTO messageInfoDTO) {
        if (Objects.isNull(messageInfoDTO) || Objects.isNull(messageInfoDTO.getMessageDTOList())) {
            return;
        }
        // 本系统保存消息记录
        List<TaskMsgRelation> taskMsgRelations = Lists.newArrayList();
        messageInfoDTO.getMessageDTOList().forEach((key, messageDTO) -> {
            Set<Long> receiverUserIds = messageDTO.getReceiverUserIds();
            if (!CollectionUtils.isEmpty(receiverUserIds)) {
                receiverUserIds.forEach(userId -> {
                    TaskMsgRelation taskMsgRelation = new TaskMsgRelation();
                    taskMsgRelation.setTaskId(taskBody.getTaskId());
                    taskMsgRelation.setMsgType(key);
                    taskMsgRelation.setUserId(userId);
                    taskMsgRelation.setMsgKey(taskBody.getTaskId() + "_" + userId + "_" + key + "_" + System.currentTimeMillis());
                    taskMsgRelations.add(taskMsgRelation);
                });
            }
        });
        taskMsgRelationDao.saveBatch(taskMsgRelations);
        // 消息发送
        sendMessage(messageInfoDTO);
    }

    public void deleteMessageByRole(TaskEventEnum eventEnum, TaskEventMessage taskBody) {
        List<Integer> deleteRole = taskRoleService.getMessageDeleterRole(eventEnum, taskBody.getTaskId());
        Map<Integer, List<Long>> roleBelongUserIds = taskRoleService.getRoleBelongUserIds(deleteRole, taskBody.getTaskId());
        deleteMsgRoleRelation(roleBelongUserIds, taskBody);
    }

    /**
     * 更新操作，映射表无需处理
     *
     * @param eventEnum
     * @param taskBody
     */
    public void updateMessageByRole(TaskEventEnum eventEnum, TaskEventMessage taskBody) {
//        List<Integer> updaterRole = taskRoleService.getMessageUpdaterRole(eventEnum, taskBody.getTaskId());
//        Map<Integer, List<Long>> roleBelongUserIds = taskRoleService.getRoleBelongUserIds(updaterRole, taskBody.getTaskId());
    }


    private List<TaskMsgRelation> deleteMsgRoleRelation(Map<Integer, List<Long>> roleBelongUserIds, TaskEventMessage taskBody) {
        TaskEventEnum eventEnum = taskBody.getTaskEventEnum();
        List<TaskMsgRelation> taskMsgRelations = new ArrayList<>();
        for (Integer key : roleBelongUserIds.keySet()) {
            if (Objects.equals(key, TaskRoleEnum.BELONG_USER.getCode())) {
                List<Long> userIds = roleBelongUserIds.get(key);
                addTMRelations(userIds, taskMsgRelations, TaskMsgTypeEnum.DEAL);
            }
            if (Objects.equals(key, TaskRoleEnum.CREATOR.getCode())) {
                if (Objects.equals(eventEnum, TaskEventEnum.COMPLETE)) {
                    List<Long> userIds = roleBelongUserIds.get(key);
                    addTMRelations(userIds, taskMsgRelations, TaskMsgTypeEnum.TIMEOUT);
                }
                if (Objects.equals(eventEnum, TaskEventEnum.REVOKE)) {
                    List<Long> userIds = roleBelongUserIds.get(key);
                    addTMRelations(userIds, taskMsgRelations, TaskMsgTypeEnum.TIMEOUT);
                    addTMRelations(userIds, taskMsgRelations, TaskMsgTypeEnum.DENY);
                }
            }
        }
        taskMsgRelations.forEach(taskMsgRelation -> taskMsgRelation.setTaskId(taskBody.getTaskId()));
        taskMsgRelationDao.deleteByIds(taskMsgRelations);
        return taskMsgRelations;
    }


    private void addTMRelations(List<Long> userIds, List<TaskMsgRelation> taskMsgRelations, TaskMsgTypeEnum msgType) {
        userIds.forEach(id -> {
            TaskMsgRelation taskMsgRelation = new TaskMsgRelation();
            taskMsgRelation.setMsgType(TaskMsgTypeEnum.TIMEOUT.getCode());
            taskMsgRelation.setUserId(id);
            taskMsgRelations.add(taskMsgRelation);
        });
    }

    private void sendMessage(MessageInfoDTO messageInfoDTO) {
        Map<Integer, MessageDTO> messageDTOList = messageInfoDTO.getMessageDTOList();
        messageDTOList.forEach((key, value) -> {
            Set<Long> userIds = value.getReceiverUserIds();
            if (userIds.isEmpty()) {
                log.info("messageKey {} don't have a user to send", key);
            }
            ProducerSendBatchDirectRequest request = new ProducerSendBatchDirectRequest();
            BeanUtils.copyProperties(request, value);
            BeanUtils.copyProperties(request, messageInfoDTO.getMessageBaseInfoDTO());
            request.setReceiverUserIds(new HashSet<>(userIds));
            log.info("start send message,param:{}", JSON.toJSONString(request));
            Result<String> stringResult = msgProducerRemoteApi.sendBatch(request);
            log.info("messageKey is {}", stringResult.getData());
        });
    }
}
