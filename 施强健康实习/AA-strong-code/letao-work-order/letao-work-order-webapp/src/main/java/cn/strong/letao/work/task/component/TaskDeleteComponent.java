package cn.strong.letao.work.task.component;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.TaskCascadeStrategyEnum;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.dto.MessageBaseInfoDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;
import cn.strong.letao.work.order.model.request.task.TaskDeleteEventReq;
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
 * 任务删除 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskDeleteComponent extends TaskBaseBusinessComponent<TaskDeleteEventReq, Boolean> {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private OrgUserFacade orgUserFacade;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private Event<TaskEvent> deleteTaskEvent;

    @Override
    public void checkParams(TaskBaseAO<TaskDeleteEventReq, Boolean> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTaskId(), "任务id不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskDeleteEventReq, Boolean> request) {
        TaskDeleteEventReq req = request.getReq();
        TaskInfo dbTaskInfo = taskInfoDao.getById(req.getTaskId());
        if (Objects.isNull(dbTaskInfo)) {
            log.warn("该任务已经删除, taskId={}", req.getTaskId());
            request.setResult(Boolean.TRUE);
            return;
        }
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();

        // 1、前置校验
        preCheck(taskAuthInfo, dbTaskInfo);

        // 2、如果存在任务树，则需要加锁处理
        doTask(() -> run(request, dbTaskInfo, taskAuthInfo), dbTaskInfo);
    }

    private void run(TaskBaseAO<TaskDeleteEventReq, Boolean> request, TaskInfo dbTaskInfo, TaskAuthInfo taskAuthInfo) {
        String processTitle = null;

        TaskDeleteEventReq req = request.getReq();
        if (noNeedSaveProcess(req)) {
            taskFacade.deleteTask(dbTaskInfo);
        } else {
            // 获取任务流程标题
            processTitle = getProcessTitle(request);

            // 2、删除任务和保存任务流程
            taskFacade.deleteTaskAndSaveProcess(dbTaskInfo, taskAuthInfo.getOperatorId(), processTitle, null, TaskEventEnum.DELETE.getCode());
        }

        // 任务回调处理
        doCallbackIfStateChange(dbTaskInfo, WorkOrderState.DELETED.getCode());

        // 3、批量发布任务删除事件
        TaskEventMessage taskEventMessage = BeanUtil.copyProperties(dbTaskInfo, TaskEventMessage.class);
        taskEventMessage.setTaskId(dbTaskInfo.getId());
        taskEventMessage.setTaskEventEnum(TaskEventEnum.DELETE);
        taskEventMessage.setUpCascadeUpdateStrategy(req.getUpCascadeUpdateStrategy());
        taskEventMessage.setUpCascadeUpdateState(req.getUpCascadeUpdateState());
        taskEventMessage.setBrotherCascadeUpdateStrategy(req.getBrotherCascadeUpdateStrategy());
        taskEventMessage.setBrotherCascadeUpdateState(req.getBrotherCascadeUpdateState());
        taskEventMessage.setDownCascadeUpdateStrategy(req.getDownCascadeUpdateStrategy());
        taskEventMessage.setHasNoProcess(req.getHasNoProcess());
        if (Objects.isNull(taskEventMessage.getDownCascadeUpdateStrategy())) {
            taskEventMessage.setDownCascadeUpdateStrategy(TaskCascadeStrategyEnum.ALL_CHILDREN.getCode());
        }

        taskEventMessage.setDownCascadeUpdateState(req.getDownCascadeUpdateState());
        taskEventMessage.setDownIgnoreUpdateStates(req.getDownIgnoreUpdateStates());
        // 任务上下文对象中的消息体对象需要根据最新定义的消息体对象进行设置
        if (Objects.nonNull(req.getMessageInfoDTO())) {
            MessageBaseInfoDTO baseMessage = req.getMessageInfoDTO().getMessageBaseInfoDTO();
            baseMessage.setOperatorId(taskAuthInfo.getOperatorId());
            baseMessage.setOrgRootId(taskAuthInfo.getOrgRootId());
            taskEventMessage.setMessageInfoDTO(req.getMessageInfoDTO());
        }
        deleteTaskEvent.publish(taskEventMessage);

        request.setResult(Boolean.TRUE);
    }

    private boolean noNeedSaveProcess(TaskDeleteEventReq req) {
        return BooleanUtil.isTrue(req.getHasNoProcess());
    }

    private void preCheck(TaskAuthInfo taskAuthInfo, TaskInfo dbTaskInfo) {
        Asserts.isTrue(Objects.equals(taskAuthInfo.getSystemId(), dbTaskInfo.getSystemId()), SYSTEM_ID_NOT_MATCH);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getOrgRootId(), dbTaskInfo.getTenantId()), ORG_ROOT_ID_NOT_MATCH);
    }

    private String getProcessTitle(TaskBaseAO<TaskDeleteEventReq, Boolean> request) {
        TaskBaseEventReq req = request.getReq();
        if (Objects.nonNull(req.getProcessTitle())) {
            return req.getProcessTitle();
        }
        if (BooleanUtil.isTrue(req.getHasDefaultUserProcessTitle())) {
            TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
            Long createUserId = taskAuthInfo.getOperatorId(); // 任务执行人

            Map<Long, OrgUserResponse> orgUserMap = orgUserFacade.getOrgUserMap(taskAuthInfo.getOrgRootId(), createUserId);
            UserInfoBO createUserBO = orgUserFacade.getUserInfo(orgUserMap.get(createUserId));
            return getProcessTitle(createUserBO);
        }
        return ProcessTitleConstant.DEFAULT_TASK_DELETE;
    }

    private String getProcessTitle(UserInfoBO createUserBO) {
        String createUserName = createUserBO.getUserName();
        String createJobName = createUserBO.getJobName();

        return String.format(ProcessTitleConstant.TASK_DELETE, createUserName, createJobName);
    }

}