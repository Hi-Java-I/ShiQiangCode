package cn.strong.letao.work.task.component;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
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
import cn.strong.letao.work.order.model.request.task.TaskClaimEventReq;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.facade.OrgUserFacade;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.ORG_ROOT_ID_NOT_MATCH;
import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.SYSTEM_ID_NOT_MATCH;

/**
 * 任务认领 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskClaimComponent extends TaskBaseBusinessComponent<TaskClaimEventReq, Boolean> {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private OrgUserFacade orgUserFacade;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private Event<TaskEvent> claimTaskEvent;

    @Override
    public void checkParams(TaskBaseAO<TaskClaimEventReq, Boolean> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTaskId(), "任务id不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskClaimEventReq, Boolean> request) {
        TaskClaimEventReq req = request.getReq();
        TaskInfo dbTaskInfo = taskInfoDao.getById(req.getTaskId());
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();

        // 1、前置校验
        preCheck(taskAuthInfo, dbTaskInfo);
        if (WorkOrderState.DOING.getCode().equals(dbTaskInfo.getState())) {
            log.warn("该任务已经待处理, taskId={}", req.getTaskId());
            request.setResult(Boolean.TRUE);
            return;
        }

        // 2、如果存在任务树，则需要加锁处理
        run(request, req, dbTaskInfo, taskAuthInfo);
    }

    private void run(TaskBaseAO<TaskClaimEventReq, Boolean> request, TaskClaimEventReq req, TaskInfo dbTaskInfo, TaskAuthInfo taskAuthInfo) {
        // 设置任务状态为“待处理”
        TaskInfo updateTask = getUpdateTask(req, taskAuthInfo.getOperatorId());

        if (noNeedSaveProcess(req)) {
            taskFacade.updateTask(updateTask);
        } else {
            // 获取任务流程标题
            String processTitle = getProcessTitle(request);

            // 2、更新任务和保存任务流程
            taskFacade.updateTaskAndSaveProcess(dbTaskInfo, updateTask, processTitle, null, TaskEventEnum.CLAIM.getCode());
        }

        TaskEventMessage taskEventMessage = BeanUtil.copyProperties(dbTaskInfo, TaskEventMessage.class);
        taskEventMessage.setTaskId(dbTaskInfo.getId());
        taskEventMessage.setTaskEventEnum(TaskEventEnum.CLAIM);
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
        claimTaskEvent.publish(taskEventMessage);

        request.setResult(Boolean.TRUE);
    }

    private TaskInfo getUpdateTask(TaskClaimEventReq req, Long userId) {
        TaskInfo updateTask = new TaskInfo();
        updateTask.setId(req.getTaskId());
        updateTask.setState(WorkOrderState.PENDING.getCode());
        updateTask.setModifiedBy(userId);
        return updateTask;
    }

    private void preCheck(TaskAuthInfo taskAuthInfo, TaskInfo dbTaskInfo) {
        Asserts.notNull(dbTaskInfo, TaskErrorMsg.TASK_NOT_EXIST);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getSystemId(), dbTaskInfo.getSystemId()), SYSTEM_ID_NOT_MATCH);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getOrgRootId(), dbTaskInfo.getTenantId()), ORG_ROOT_ID_NOT_MATCH);
    }

    private String getProcessTitle(TaskBaseAO<TaskClaimEventReq, Boolean> request) {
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
        return ProcessTitleConstant.DEFAULT_TASK_CLAIM;
    }

    private String getProcessTitle(UserInfoBO belongUserBO) {
        String belongUserName = belongUserBO.getUserName();
        String belongJobName = belongUserBO.getJobName();

        return String.format(ProcessTitleConstant.TASK_CLAIM, belongUserName, belongJobName);
    }

}