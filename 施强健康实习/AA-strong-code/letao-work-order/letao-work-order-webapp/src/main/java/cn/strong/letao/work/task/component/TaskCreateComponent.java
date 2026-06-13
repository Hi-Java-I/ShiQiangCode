package cn.strong.letao.work.task.component;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.AppLockKeys;
import cn.strong.letao.work.order.constants.task.TagTypeEnum;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.task.config.LetaoPushConfig;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.facade.*;
import cn.strong.letao.work.task.message.MessageManger;
import cn.strong.letao.work.task.message.product.LetaoPushMqProduct;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import cn.strong.letao.work.task.utils.TaskDistributedLockUtil;
import cn.strong.letao.work.task.utils.TaskUtil;
import cn.strong.user.account.common.model.CommonUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.strong.letao.work.order.constants.task.TaskConstants.*;
import static cn.strong.letao.work.task.utils.WorkOrderUtils.NULL_JSON;

/**
 * 任务创建 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskCreateComponent extends TaskBaseBusinessComponent<TaskCreateEventReq, Long> {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Resource
    private OrgUserFacade orgUserFacade;

    @Resource
    private Event<TaskEvent> createTaskEvent;

    @Resource
    private TaskTypeConfigFacade taskTypeConfigFacade;

    @Resource
    private MessageManger messageManger;

    @Resource
    private LetaoPushMqProduct letaoPushMqProduct;

    @Resource
    private LetaoPushConfig letaoPushConfig;

    @Resource
    private UserQueryFacade userQueryFacade;
    @Resource
    private TaskDistributedLockUtil taskDistributedLockUtil;

    @Override
    public void checkParams(TaskBaseAO<TaskCreateEventReq, Long> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTitle(), "任务名称不能为空");
//        Asserts.notNull(request.getReq().getType(), "任务类型不能为空");
        Asserts.notNull(request.getReq().getBelongUserId(), "任务执行人不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskCreateEventReq, Long> request) {
        // 如果存在任务树，则需要加锁处理
        doTaskForCreate(() -> run(request), request.getReq().getParentId());
    }

    private void run(TaskBaseAO<TaskCreateEventReq, Long> request) {
        TaskCreateEventReq req = request.getReq();
        String bizId = req.getBizId();
        if (BooleanUtil.isTrue(req.getHasUniqueCheck()) && StringUtils.isNotBlank(bizId)) {
            String lockKey = getLockKey(request.getTaskAuthInfo(), bizId);
            taskDistributedLockUtil.run(() -> doExecute(request, bizId), lockKey);
        } else {
            doHandle(request);
        }
    }

    private String getLockKey(TaskAuthInfo taskAuthInfo, String bizId) {
        return AppLockKeys.APPLICATION_NAME + ":" + taskAuthInfo.getSystemId() + "_" + taskAuthInfo.getOrgRootId() + "_" + bizId;
    }

    private void doExecute(TaskBaseAO<TaskCreateEventReq, Long> request, String bizId) {
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
        Long taskId = taskQueryFacade.getTaskIdByBizId(taskAuthInfo.getSystemId(), taskAuthInfo.getOrgRootId(), bizId);
        if (Objects.nonNull(taskId)) {
            request.setResult(taskId);
            return;
        }
        doHandle(request);
    }

    private void doHandle(TaskBaseAO<TaskCreateEventReq, Long> request) {
        TaskCreateEventReq req = request.getReq();
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
        Integer tagType = null;
        TaskTypeConfig config = null;
        if (Objects.nonNull(req.getTaskTypeId())) {
            config = taskTypeConfigFacade.getTaskExtraInfo(req.getTaskTypeId());
            Asserts.notNull(config, "任务类型配置不存在");
            tagType = config.getTagType();
            if (TagTypeEnum.SCHEDULE.getCode().equals(tagType)) {
                Asserts.notNull(req.getStartTime(), "日程开始时间不能为空");
                Asserts.notNull(req.getTimeoutTime(), "日程结束时间不能为空");
            }
        }
        TaskInfo taskInfo = getTaskInfo(request, tagType);

        // 用于乐桃待办状态变更，同步健康的待办状态
        if (BooleanUtils.isTrue(req.getHasCreateHealthTodo()) && StringUtils.isEmpty(req.getStateChangeCallbackUrl())) {
            req.setStateChangeCallbackUrl("http://letao.cnstrong.cn/letao-work-order/api/task/syncHealthStateCallback");
        }

        // 无任务执行人的情况，仅保存任务
        if (noNeedSaveProcess(req)) {
            taskFacade.saveTask(taskInfo);
        } else {
            String processTitle = getProcessTitle(request);
            String processContent = TaskUtil.getProcessContent(req.getExtra(), req.getRemark());

            // 1、保存任务和任务流程
            taskFacade.saveTaskAndSaveProcess(taskInfo, processTitle, processContent, TaskEventEnum.CREATE.getCode());
        }

        if (Objects.nonNull(req.getTaskTypeId())) {
            String taskExtraInfo = taskTypeConfigFacade.getTaskExtraInfo(taskInfo, req);
            String timeoutText = req.getTimeoutText();
            String labelText = req.getLabelText();
            Map<String, String> extraConfigs = req.getExtraConfigs();
            if (!StringUtils.isAllBlank(timeoutText, labelText) || Objects.nonNull(extraConfigs)) {
                TaskExtraInfoDTO taskExtraInfoDTO = JsonUtils.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
                if (StringUtils.isNotBlank(timeoutText)) {
                    taskExtraInfoDTO.setTimeoutText(timeoutText);
                }
                if (StringUtils.isNotBlank(labelText)) {
                    taskExtraInfoDTO.setLabelText(labelText);
                }
                if (Objects.nonNull(extraConfigs)) {
                    taskExtraInfoDTO.setExtraConfigs(extraConfigs);
                }
                taskExtraInfo = JsonUtils.toJSONString(taskExtraInfoDTO);
            }

            taskInfo.setTaskExtraInfo(taskExtraInfo);
            taskFacade.updateTaskExtraInfoById(taskInfo.getId(), taskExtraInfo);
        }

        // 2、发布任务创建事件
        TaskEventMessage taskEventMessage = BeanUtil.copyProperties(taskInfo, TaskEventMessage.class);
        taskEventMessage.setTaskId(taskInfo.getId());
        //  任务上下文对象中的消息体对象需要根据最新定义的消息体对象进行设置
        if (Objects.nonNull(req.getMessageInfoDTO())) {
            messageManger.buildMessageInfo(req.getMessageInfoDTO(), taskAuthInfo.getOperatorId(), taskAuthInfo.getOrgRootId(), taskInfo);
            taskEventMessage.setMessageInfoDTO(req.getMessageInfoDTO());
        }
        taskEventMessage.setTaskEventEnum(TaskEventEnum.CREATE);
        taskEventMessage.setUpCascadeUpdateStrategy(req.getUpCascadeUpdateStrategy());
        taskEventMessage.setUpCascadeUpdateState(req.getUpCascadeUpdateState());
        taskEventMessage.setBrotherCascadeUpdateStrategy(req.getBrotherCascadeUpdateStrategy());
        taskEventMessage.setBrotherCascadeUpdateState(req.getBrotherCascadeUpdateState());
        taskEventMessage.setDownCascadeUpdateStrategy(req.getDownCascadeUpdateStrategy());
        taskEventMessage.setDownCascadeUpdateState(req.getDownCascadeUpdateState());
        taskEventMessage.setDownIgnoreUpdateStates(req.getDownIgnoreUpdateStates());
        taskEventMessage.setHasNoProcess(req.getHasNoProcess());
        taskEventMessage.setHasCreateHealthTodo(req.getHasCreateHealthTodo());
        taskEventMessage.setHealthTodoUrl(req.getHealthTodoUrl());
        createTaskEvent.publish(taskEventMessage);
        req.setTaskId(taskInfo.getId());
        request.setResult(taskInfo.getId());

        //发送代办/日程mq
        sendAddTaskMq(taskInfo, config, tagType, taskAuthInfo.getOrgRootId());
    }

    public void sendAddTaskMq(TaskInfo taskInfo, TaskTypeConfig config, Integer tagType, Long orgRootId) {
        if (letaoPushConfig.getLeotaoPushMessageIsEnable() && TransactionSynchronizationManager.isActualTransactionActive()) {
            log.info("TaskCreateComponent#run mq 发送数据成功 state:{} tagType:{}, taskId:{}", taskInfo.getState(), tagType, taskInfo.getId());
            Integer state = taskInfo.getState();
            if (WorkOrderState.TO_BE_APPROVE.getCode().equals(state)) {
                return;
            }

            if (Objects.isNull(config)) {
                return;
            }

            String contentName = getMsgText(taskInfo);

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        //代办
                        if (Objects.equals(tagType, TagTypeEnum.TODO.getCode())) {
                            CommonUserInfo userInfo = null;
                            if (taskInfo.getCreatedBy() > 0) {
                                userInfo = userQueryFacade.selectUserInfoById(taskInfo.getCreatedBy());
                            }

                            List<UrlDTO> userDTOList = taskQueryFacade.getUrlDTOList(taskInfo);
                            letaoPushMqProduct.sendAddTaskMq(taskInfo.getBelongUserId(), userInfo, taskInfo.getId(), orgRootId, config.getName(), contentName, userDTOList);
                        }

                    } catch (Exception ex) {
                        log.error("TaskCreateComponent#run mq 发送数据失败", ex);
                    }
                }
            });
        }
    }


    private String getMsgText(TaskInfo taskInfo) {
        if (Objects.isNull(taskInfo)) {
            return null;
        }
        log.info("TaskCreateComponent#getMsgText taskInfo:{}", taskInfo);

        String msgTest = "";

        try {
            String extraInfo = taskInfo.getTaskExtraInfo();
            if (Strings.isNotBlank(extraInfo)) {
                Map<String, Object> map = JsonUtils.parse(extraInfo);
                Object msgTextObj = map.get("msgText");
                if (Objects.nonNull(msgTextObj)) {
                    msgTest = msgTextObj.toString();
                }
            }
        } catch (Exception ex) {
            log.error("TaskCreateComponent#getMsgText error", ex);
        }

        return msgTest;
    }

    private String getProcessTitle(TaskBaseAO<TaskCreateEventReq, Long> request) {
        TaskCreateEventReq req = request.getReq();
        if (Objects.nonNull(req.getProcessTitle())) {
            return req.getProcessTitle();
        }
        if (BooleanUtil.isTrue(req.getHasDefaultUserProcessTitle())) {
            TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
            // 任务创建人
            Long operatorId = taskAuthInfo.getOperatorId();
            // 任务执行人
            Long belongUserId = request.getReq().getBelongUserId();

            Map<Long, OrgUserResponse> orgUserMap = orgUserFacade.getOrgUserMap(taskAuthInfo.getOrgRootId(), operatorId, belongUserId);
            UserInfoBO createUserBO = orgUserFacade.getUserInfo(orgUserMap.get(operatorId));
            UserInfoBO belongUserBO = orgUserFacade.getUserInfo(orgUserMap.get(belongUserId));
            return getProcessTitle(createUserBO, belongUserBO);
        }
        return ProcessTitleConstant.DEFAULT_TASK_CREATE;
    }

    private String getProcessTitle(UserInfoBO createUserBO, UserInfoBO belongUserBO) {
        String createUserName = createUserBO.getUserName();
        String createJobName = createUserBO.getJobName();

        String belongUserName = belongUserBO.getUserName();
        String belongJobName = belongUserBO.getJobName();

        return String.format(ProcessTitleConstant.TASK_CREATE, createUserName, createJobName, belongUserName, belongJobName);
    }

    private TaskInfo getTaskInfo(TaskBaseAO<TaskCreateEventReq, Long> request, Integer tagType) {
        TaskCreateEventReq req = request.getReq();

        TaskInfo info = BeanUtil.copyProperties(req, TaskInfo.class);
        info.setState(ObjectUtils.defaultIfNull(info.getState(), WorkOrderState.TO_BE_CONFIRM.getCode()));

        info.setBusinessType(req.getSubType());

        if (Objects.isNull(info.getStartTime())) {
            info.setStartTime(MIN_LOCAL_DATE_TIME);
        }
        if (Objects.isNull(info.getCompleteTime())) {
            info.setCompleteTime(MIN_LOCAL_DATE_TIME);
        }
        if (Objects.isNull(info.getTimeoutTime())) {
            info.setTimeoutTime(MAX_LOCAL_DATE_TIME);
        }

        if (StringUtils.isNotBlank(req.getExtra())) {
            info.setExtraInfo(req.getExtra());
        } else {
            info.setExtraInfo(NULL_JSON);
        }
        if (Objects.nonNull(req.getSourceTaskId())) {
            String extraInfo = info.getExtraInfo();
            Map<String, Object> extraInfoMap = JsonUtils.parse(extraInfo);
            extraInfoMap.put("sourceTaskId", req.getSourceTaskId());
            info.setExtraInfo(JsonUtils.toJSONString(extraInfoMap));
        }

        info.setSubState(NULL_JSON);
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
        info.setCreatedBy(taskAuthInfo.getOperatorId());
        info.setModifiedBy(taskAuthInfo.getOperatorId());
        info.setTenantId(taskAuthInfo.getOrgRootId());
        if (Objects.isNull(info.getParentId())) {
            info.setParentPath(DEFAULT_PARENT_PATH);
        } else {
            info.setParentPath(taskFacade.getParentPathByParentId(info.getParentId()));
        }
        info.setSystemId(taskAuthInfo.getSystemId());
        info.setTagType(tagType);
        return info;
    }

}