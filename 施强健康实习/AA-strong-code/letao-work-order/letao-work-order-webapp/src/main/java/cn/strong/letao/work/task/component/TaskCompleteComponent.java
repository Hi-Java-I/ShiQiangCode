package cn.strong.letao.work.task.component;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.TaskErrorMsg;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.dto.MessageBaseInfoDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;
import cn.strong.letao.work.order.model.request.task.TaskCompleteEventReq;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.facade.OrgUserFacade;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.ORG_ROOT_ID_NOT_MATCH;
import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.SYSTEM_ID_NOT_MATCH;

/**
 * 任务完成 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskCompleteComponent extends TaskBaseBusinessComponent<TaskCompleteEventReq, Boolean> {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private OrgUserFacade orgUserFacade;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private Event<TaskEvent> completeTaskEvent;

    @Override
    public void checkParams(TaskBaseAO<TaskCompleteEventReq, Boolean> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTaskId(), "任务id不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskCompleteEventReq, Boolean> request) {
        TaskCompleteEventReq req = request.getReq();
        TaskInfo dbTaskInfo = taskInfoDao.getById(req.getTaskId());
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
        // 1、前置校验
        preCheck(taskAuthInfo, dbTaskInfo);
        if (WorkOrderState.FINISHED.getCode().equals(dbTaskInfo.getState())) {
            log.warn("该任务已经完成, taskId={}", req.getTaskId());
            request.setResult(Boolean.TRUE);
            return;
        }

        // 2、如果存在任务树，则需要加锁处理
        run(request, req, dbTaskInfo, taskAuthInfo);
    }

    private void run(TaskBaseAO<TaskCompleteEventReq, Boolean> request, TaskCompleteEventReq req, TaskInfo dbTaskInfo, TaskAuthInfo taskAuthInfo) {
        log.info("taskCompleteComponent run ...");
        // 任务状态设置为“已完成”
        TaskInfo updateTask = getUpdateTask(req, taskAuthInfo.getOperatorId(), dbTaskInfo);
        if (noNeedSaveProcess(req)) {
            taskFacade.updateTask(updateTask);
        } else {
            // 获取任务流程标题
            String processTitle = getProcessTitle(request);

            // 获取任务流程内容
            String processContent = req.getContent();

            // 2、更新任务和保存任务流程
            taskFacade.updateTaskAndSaveProcess(dbTaskInfo, updateTask, processTitle, processContent, TaskEventEnum.COMPLETE.getCode());
        }

        // 任务回调处理
        doCallbackIfStateChange(dbTaskInfo, updateTask.getState());

        // 3、发布任务完成事件
        TaskEventMessage taskEventMessage = BeanUtil.copyProperties(dbTaskInfo, TaskEventMessage.class);
        taskEventMessage.setTaskId(dbTaskInfo.getId());
        taskEventMessage.setTaskEventEnum(TaskEventEnum.COMPLETE);
        taskEventMessage.setUpCascadeUpdateStrategy(req.getUpCascadeUpdateStrategy());
        taskEventMessage.setUpCascadeUpdateState(req.getUpCascadeUpdateState());
        taskEventMessage.setBrotherCascadeUpdateStrategy(req.getBrotherCascadeUpdateStrategy());
        taskEventMessage.setBrotherCascadeUpdateState(req.getBrotherCascadeUpdateState());
        taskEventMessage.setDownCascadeUpdateStrategy(req.getDownCascadeUpdateStrategy());
        taskEventMessage.setDownCascadeUpdateState(req.getDownCascadeUpdateState());
        taskEventMessage.setDownIgnoreUpdateStates(req.getDownIgnoreUpdateStates());
        taskEventMessage.setHasNoProcess(req.getHasNoProcess());
        // 任务上下文对象中的消息体对象需要根据最新定义的消息体对象进行设置
        if(Objects.nonNull(req.getMessageInfoDTO())) {
            MessageBaseInfoDTO baseMessage = req.getMessageInfoDTO().getMessageBaseInfoDTO();
            baseMessage.setOperatorId(taskAuthInfo.getOperatorId());
            baseMessage.setOrgRootId(taskAuthInfo.getOrgRootId());
            taskEventMessage.setMessageInfoDTO(req.getMessageInfoDTO());
        }
        completeTaskEvent.publish(taskEventMessage);

        request.setResult(Boolean.TRUE);

    }

    private TaskInfo getUpdateTask(TaskCompleteEventReq req, Long userId, TaskInfo dbTaskInfo) {
        LocalDateTime dbStartTime = dbTaskInfo.getStartTime();
        TaskInfo updateTask = new TaskInfo();
        updateTask.setId(req.getTaskId());
        updateTask.setState(WorkOrderState.FINISHED.getCode());
        updateTask.setExtraInfo(req.getExtraInfo());
        updateTask.setCompleteTime(LocalDateTime.now());
        if (updateTask.getCompleteTime().isBefore(dbStartTime)) {
            updateTask.setDuration(0L);
        } else {
            updateTask.setDuration(Duration.between(dbStartTime, LocalDateTime.now()).getSeconds());
        }
        if (!StringUtils.isAllBlank(req.getTargetUrl(), req.getMsgText()) || CollectionUtils.isNotEmpty(req.getTargetUrls())) {
            String taskExtraInfo = dbTaskInfo.getTaskExtraInfo();
            TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
            if (taskExtraInfoDTO == null) {
                taskExtraInfoDTO = new TaskExtraInfoDTO();
            }
            if (StringUtils.isNotBlank(req.getTargetUrl())) {
                taskExtraInfoDTO.setTargetUrl(req.getTargetUrl());
            }
            if (StringUtils.isNotBlank(req.getMsgText())) {
                taskExtraInfoDTO.setMsgText(req.getMsgText());
            }
            if (CollectionUtils.isNotEmpty(req.getTargetUrls())) {
                taskExtraInfoDTO.setTargetUrls(req.getTargetUrls());
            }
            updateTask.setTaskExtraInfo(JsonUtils.toJSONString(taskExtraInfoDTO));
        }

        updateTask.setModifiedBy(userId);
        return updateTask;
    }

    private void preCheck(TaskAuthInfo taskAuthInfo, TaskInfo dbTaskInfo) {
        Asserts.notNull(dbTaskInfo, TaskErrorMsg.TASK_NOT_EXIST);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getSystemId(), dbTaskInfo.getSystemId()), SYSTEM_ID_NOT_MATCH);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getOrgRootId(), dbTaskInfo.getTenantId()), ORG_ROOT_ID_NOT_MATCH);
    }

    private String getProcessTitle(TaskBaseAO<TaskCompleteEventReq, Boolean> request) {
        TaskBaseEventReq req = request.getReq();
        if (Objects.nonNull(req.getProcessTitle())) {
            return req.getProcessTitle();
        }
        if (BooleanUtil.isTrue(req.getHasDefaultUserProcessTitle())) {
            TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
            Long operatorId = taskAuthInfo.getOperatorId(); // 任务执行人

            Map<Long, OrgUserResponse> orgUserMap = orgUserFacade.getOrgUserMap(taskAuthInfo.getOrgRootId(), operatorId);
            UserInfoBO belongUserBO = orgUserFacade.getUserInfo(orgUserMap.get(operatorId));
            return getProcessTitle(belongUserBO);
        }
        return ProcessTitleConstant.DEFAULT_TASK_COMPLETE;
    }

    private String getProcessTitle(UserInfoBO belongUserBO) {
        String belongUserName = belongUserBO.getUserName();
        String belongJobName = belongUserBO.getJobName();

        return String.format(ProcessTitleConstant.TASK_COMPLETE, belongUserName, belongJobName);
    }

}