package cn.strong.letao.work.task.component;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.TaskErrorMsg;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.order.model.request.task.TaskTransferEventReq;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.message.MessageManger;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.ORG_ROOT_ID_NOT_MATCH;
import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.SYSTEM_ID_NOT_MATCH;

/**
 * 任务转派 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskTransferComponent extends TaskBaseBusinessComponent<TaskTransferEventReq, Boolean> {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private Event<TaskEvent> transferTaskEvent;

    @Resource
    private MessageManger messageManger;

    @Override
    public void checkParams(TaskBaseAO<TaskTransferEventReq, Boolean> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTaskId(), "任务id不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskTransferEventReq, Boolean> request) {
        TaskTransferEventReq req = request.getReq();
        TaskInfo dbTaskInfo = taskInfoDao.getById(req.getTaskId());
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();

        // 1、前置校验
        preCheck(taskAuthInfo, dbTaskInfo);

        Asserts.isFalse(Objects.equals(dbTaskInfo.getBelongUserId(), req.getBelongUserId()), "转派人不能为原归属人");

        // 2、如果存在任务树，则需要加锁处理
        run(request, req, dbTaskInfo, taskAuthInfo);
    }

    private void run(TaskBaseAO<TaskTransferEventReq, Boolean> request, TaskTransferEventReq req, TaskInfo dbTaskInfo, TaskAuthInfo taskAuthInfo) {
        // 任务状态设置为“待确认”
        TaskInfo updateTask = getUpdateTask(req, taskAuthInfo.getOperatorId(), dbTaskInfo);

        if (noNeedSaveProcess(req)) {
            taskFacade.updateTask(updateTask);
        } else {
            // 获取任务流程标题
            String processTitle = getProcessTitle(request);

            // 获取任务流程内容
            String processContent = req.getContent();

            // 2、更新任务和保存任务流程
            taskFacade.updateTaskAndSaveProcess(dbTaskInfo, updateTask, processTitle, processContent, TaskEventEnum.TRANSFER.getCode());
        }

        // 3、发布任务事件
        TaskEventMessage taskEventMessage = BeanUtil.copyProperties(dbTaskInfo, TaskEventMessage.class);
        //  任务上下文对象中的消息体对象需要根据最新定义的消息体对象进行设置
        if(Objects.nonNull(req.getMessageInfoDTO())) {
            messageManger.buildMessageInfo(req.getMessageInfoDTO(), taskAuthInfo.getOperatorId(), taskAuthInfo.getOrgRootId(), dbTaskInfo);
            taskEventMessage.setMessageInfoDTO(req.getMessageInfoDTO());
        }
        taskEventMessage.setTaskEventEnum(TaskEventEnum.TRANSFER);
        taskEventMessage.setTaskId(dbTaskInfo.getId());
        taskEventMessage.setTransferUserId(req.getBelongUserId());
        taskEventMessage.setUpCascadeUpdateStrategy(req.getUpCascadeUpdateStrategy());
        taskEventMessage.setUpCascadeUpdateState(req.getUpCascadeUpdateState());
        taskEventMessage.setBrotherCascadeUpdateStrategy(req.getBrotherCascadeUpdateStrategy());
        taskEventMessage.setBrotherCascadeUpdateState(req.getBrotherCascadeUpdateState());
        taskEventMessage.setDownCascadeUpdateStrategy(req.getDownCascadeUpdateStrategy());
        taskEventMessage.setDownCascadeUpdateState(req.getDownCascadeUpdateState());
        taskEventMessage.setDownIgnoreUpdateStates(req.getDownIgnoreUpdateStates());
        taskEventMessage.setHasNoProcess(req.getHasNoProcess());

        transferTaskEvent.publish(taskEventMessage);

        request.setResult(Boolean.TRUE);
    }

    private TaskInfo getUpdateTask(TaskTransferEventReq req, Long userId, TaskInfo dbTaskInfo) {
        TaskInfo updateTask = new TaskInfo();
        updateTask.setId(req.getTaskId());
        updateTask.setBelongUserId(req.getBelongUserId());
        updateTask.setState(ObjectUtils.defaultIfNull(req.getState(), WorkOrderState.TO_BE_CONFIRM.getCode()));
        updateTask.setModifiedBy(userId);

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
        return updateTask;
    }

    private void preCheck(TaskAuthInfo taskAuthInfo, TaskInfo dbTaskInfo) {
        Asserts.notNull(dbTaskInfo, TaskErrorMsg.TASK_NOT_EXIST);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getSystemId(), dbTaskInfo.getSystemId()), SYSTEM_ID_NOT_MATCH);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getOrgRootId(), dbTaskInfo.getTenantId()), ORG_ROOT_ID_NOT_MATCH);
    }

    private String getProcessTitle(TaskBaseAO<TaskTransferEventReq, Boolean> request) {
        TaskBaseEventReq req = request.getReq();
        if (Objects.nonNull(req.getProcessTitle())) {
            return req.getProcessTitle();
        }
        return ProcessTitleConstant.DEFAULT_TASK_TRANSFER;
    }

}