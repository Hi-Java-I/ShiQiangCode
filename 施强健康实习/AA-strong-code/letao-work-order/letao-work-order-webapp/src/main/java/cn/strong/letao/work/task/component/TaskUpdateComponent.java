package cn.strong.letao.work.task.component;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.org.center.model.response.OrgUserResponse;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.TaskErrorMsg;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.bo.UserInfoBO;
import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.facade.OrgUserFacade;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.facade.TaskTypeConfigFacade;
import cn.strong.letao.work.task.message.MessageManger;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import cn.strong.letao.work.task.utils.TaskUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.strong.letao.work.order.constants.task.TaskConstants.*;
import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.ORG_ROOT_ID_NOT_MATCH;
import static cn.strong.letao.work.order.constants.task.TaskErrorMsg.SYSTEM_ID_NOT_MATCH;
import static cn.strong.letao.work.task.utils.WorkOrderUtils.NULL_JSON;

/**
 * 任务修改 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskUpdateComponent extends TaskBaseBusinessComponent<TaskUpdateEventReq, Boolean> {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private OrgUserFacade orgUserFacade;

    @Resource
    private Event<TaskEvent> updateTaskEvent;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private TaskTypeConfigFacade taskTypeConfigFacade;

    @Resource
    private MessageManger messageManger;

    @Override
    public void execute(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();

        TaskInfo dbTaskInfo = taskInfoDao.getById(req.getTaskId());
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();

        // 1、前置校验
        preCheck(taskAuthInfo, dbTaskInfo);

        // 2、如果存在任务树，则需要加锁处理
        doTask(() -> run(request, req, dbTaskInfo, taskAuthInfo), dbTaskInfo);
    }

    private void run(TaskBaseAO<TaskUpdateEventReq, Boolean> request, TaskUpdateEventReq req, TaskInfo dbTaskInfo, TaskAuthInfo taskAuthInfo) {
        // 任务状态设置为初始状态，根据请求参数修改任务
        TaskInfo updateTask = getUpdateTask(req, taskAuthInfo.getOperatorId(), dbTaskInfo);
        if (noNeedSaveProcess(req)) {
            taskFacade.updateTask(updateTask);
        } else {
            String processTitle = getProcessTitle(request);
            String processContent = TaskUtil.getProcessContent(req.getExtra(), req.getRemark());
            // 2、保存任务和任务流程
            taskFacade.updateTaskAndSaveProcess(dbTaskInfo, updateTask, processTitle, processContent, TaskEventEnum.UPDATE.getCode());
        }

        // 3、发布任务修改事件
        TaskEventMessage taskEventMessage = BeanUtil.copyProperties(dbTaskInfo, TaskEventMessage.class);
        taskEventMessage.setTaskEventEnum(TaskEventEnum.UPDATE);
        // 任务上下文对象中的消息体对象需要根据最新定义的消息体对象进行设置
        if(Objects.nonNull(req.getMessageInfoDTO())) {
            TaskInfo newDbTaskInfo = taskInfoDao.getById(dbTaskInfo.getId());
            messageManger.buildMessageInfo(req.getMessageInfoDTO(), taskAuthInfo.getOperatorId(), taskAuthInfo.getOrgRootId(), newDbTaskInfo);
            taskEventMessage.setMessageInfoDTO(req.getMessageInfoDTO());
        }
        taskEventMessage.setAlignInfoStrategy(req.getAlignInfoStrategy());
        taskEventMessage.setAlignInfoFields(req.getAlignInfoFields());
        taskEventMessage.setHasNoProcess(req.getHasNoProcess());

        taskEventMessage.setUpCascadeUpdateStrategy(req.getUpCascadeUpdateStrategy());
        taskEventMessage.setUpCascadeUpdateState(req.getUpCascadeUpdateState());
        taskEventMessage.setBrotherCascadeUpdateStrategy(req.getBrotherCascadeUpdateStrategy());
        taskEventMessage.setBrotherCascadeUpdateState(req.getBrotherCascadeUpdateState());
        taskEventMessage.setDownCascadeUpdateStrategy(req.getDownCascadeUpdateStrategy());
        taskEventMessage.setDownCascadeUpdateState(req.getDownCascadeUpdateState());
        taskEventMessage.setDownIgnoreUpdateStates(req.getDownIgnoreUpdateStates());

        taskEventMessage.setTaskId(dbTaskInfo.getId());
        updateTaskEvent.publish(taskEventMessage);
        request.setResult(Boolean.TRUE);
    }

    private TaskInfo getUpdateTask(TaskUpdateEventReq req, Long userId, TaskInfo dbTaskInfo) {
        TaskInfo updateTask = new TaskInfo();
        boolean hasOnlyUpdate = BooleanUtil.isTrue(req.getHasOnlyUpdate());
        updateTask.setId(req.getTaskId());
        updateTask.setState(ObjectUtils.defaultIfNull(req.getState(), hasOnlyUpdate ? null :  WorkOrderState.TO_BE_CONFIRM.getCode()));
        updateTask.setTitle(req.getTitle());
        updateTask.setPriority(ObjectUtils.defaultIfNull(req.getPriority(), hasOnlyUpdate ? null : 0));
        updateTask.setBelongUserId(req.getBelongUserId());
        updateTask.setType(req.getType());
        updateTask.setBusinessType(req.getSubType());

        updateTask.setStartTime(ObjectUtils.defaultIfNull(req.getStartTime(), hasOnlyUpdate ? null : MIN_LOCAL_DATE_TIME));
        updateTask.setTimeoutTime(ObjectUtils.defaultIfNull(req.getTimeoutTime(), hasOnlyUpdate ? null : MAX_LOCAL_DATE_TIME));
        if (Objects.nonNull(req.getTimeoutTime()) && req.getTimeoutTime().compareTo(LocalDateTime.now()) > 0) {
            updateTaskToUnExpired(dbTaskInfo, updateTask);
        }

        updateTask.setRemark(ObjectUtils.defaultIfNull(req.getRemark(), hasOnlyUpdate ? null : StringUtils.EMPTY));
        if (StringUtils.isNotBlank(req.getExtra())) {
            updateTask.setExtraInfo(req.getExtra());
        } else {
            updateTask.setExtraInfo(NULL_JSON);
        }

        if (Objects.nonNull(req.getParentId())) {
            updateTask.setParentId(req.getParentId());
            updateTask.setParentPath(taskFacade.getParentPathByParentId(req.getParentId()));
        }
        updateTask.setOtherRoleMap(req.getOtherRoleMap());
        updateTask.setModifiedBy(userId);

        if (Objects.nonNull(req.getTaskTypeId())) {
            updateTask.setTaskTypeId(req.getTaskTypeId());
            String taskExtraInfo = taskTypeConfigFacade.getTaskExtraInfo(dbTaskInfo, req);
            updateTask.setTaskExtraInfo(taskExtraInfo);
        } else if (dbTaskInfo.getTaskTypeId() > 0 && ObjectUtils.anyNotNull(req.getUrlParams(), req.getTargetUrl(), req.getTargetUrls(), req.getMsgText())) {
            String taskExtraInfo = getUpdateTaskExtraInfo(req, dbTaskInfo);
            updateTask.setTaskExtraInfo(taskExtraInfo);
        }

        return updateTask;
    }

    private String getUpdateTaskExtraInfo(TaskUpdateEventReq req, TaskInfo dbTaskInfo) {
        TaskExtraInfoDTO taskExtraInfoDTO = JsonUtils.parseObject(dbTaskInfo.getTaskExtraInfo(), TaskExtraInfoDTO.class);
        if (Objects.isNull(taskExtraInfoDTO)) {
            taskExtraInfoDTO = new TaskExtraInfoDTO();
        }
        if (StringUtils.isNotBlank(req.getTargetUrl())) {
            taskExtraInfoDTO.setTargetUrl(req.getTargetUrl());
        }
        if (CollectionUtils.isNotEmpty(req.getTargetUrls())) {
            taskExtraInfoDTO.setTargetUrls(req.getTargetUrls());
        }
        if (StringUtils.isNotBlank(req.getMsgText())) {
            taskExtraInfoDTO.setMsgText(req.getMsgText());
        }

        List<UrlContentDTO> urlParams = req.getUrlParams();
        if (CollectionUtils.isNotEmpty(urlParams)) {
            List<String> urlKeys = CollectionUtils.convertList(urlParams, UrlContentDTO::getKey);
            if (!urlKeys.contains(TASK_ID)) {
                UrlContentDTO urlContentDTO = new UrlContentDTO();
                urlContentDTO.setKey(TASK_ID);
                urlContentDTO.setValue(req.getTaskId() + "");
                urlParams.add(urlContentDTO);
            }
            taskExtraInfoDTO.setUrlContentDTOList(urlParams);
        }
        return JSON.toJSONString(taskExtraInfoDTO);
    }

    private void updateTaskToUnExpired(TaskInfo dbTaskInfo, TaskInfo updateTask) {
        Integer subStateSecondState = dbTaskInfo.getSubStateSecondState();
        if (Objects.equals(subStateSecondState, SecondStateEnum.EXPIRED.getCode())) {
            // 修改为未过期
            String subState = dbTaskInfo.getSubState();
            SubStateBo subStateBo = JsonUtils.parseObject(subState, SubStateBo.class);
            subStateBo.setSecondState(null);
            subState = JsonUtils.toJSONString(subStateBo);
            updateTask.setSubState(subState);
        }
    }

    private void preCheck(TaskAuthInfo taskAuthInfo, TaskInfo dbTaskInfo) {
        Asserts.notNull(dbTaskInfo, TaskErrorMsg.TASK_NOT_EXIST);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getSystemId(), dbTaskInfo.getSystemId()), SYSTEM_ID_NOT_MATCH);
        Asserts.isTrue(Objects.equals(taskAuthInfo.getOrgRootId(), dbTaskInfo.getTenantId()), ORG_ROOT_ID_NOT_MATCH);
    }

    private String getProcessTitle(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskBaseEventReq req = request.getReq();
        if (Objects.nonNull(req.getProcessTitle())) {
            return req.getProcessTitle();
        }
        if (BooleanUtil.isTrue(req.getHasDefaultUserProcessTitle())) {
            TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
            // 任务创建人
            Long createUserId = taskAuthInfo.getOperatorId();
            // 任务执行人
            Long belongUserId = request.getReq().getBelongUserId();
            Map<Long, OrgUserResponse> orgUserMap = orgUserFacade.getOrgUserMap(taskAuthInfo.getOrgRootId(), createUserId, belongUserId);
            UserInfoBO createUserBO = orgUserFacade.getUserInfo(orgUserMap.get(createUserId));
            UserInfoBO belongUserBO = orgUserFacade.getUserInfo(orgUserMap.get(belongUserId));
            return getProcessTitle(createUserBO, belongUserBO);
        }
        return ProcessTitleConstant.DEFAULT_TASK_UPDATE;
    }

    private String getProcessTitle(UserInfoBO createUserBO, UserInfoBO belongUserBO) {
        String createUserName = createUserBO.getUserName();
        String createJobName = createUserBO.getJobName();

        String belongUserName = belongUserBO.getUserName();
        String belongJobName = belongUserBO.getJobName();

        return String.format(ProcessTitleConstant.TASK_CREATE, createUserName, createJobName, belongUserName, belongJobName);
    }

}