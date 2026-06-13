package cn.strong.letao.work.task.cascade.strategy;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.TaskCascadeStrategyEnum;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.task.component.TaskCreateComponent;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dto.TaskCascadeParamDTO;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import cn.strong.letao.work.task.facade.TaskTypeConfigFacade;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 所有子节点级联更新
 *
 * @author Mars
 * @date 2023/7/17 16:55
 */
@Service
public class AllChildrenCascadeStrategyServiceImpl implements ITaskCascadeStrategyService {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Resource
    private TaskCreateComponent taskCreateComponent;

    @Resource
    private TaskTypeConfigFacade taskTypeConfigFacade;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Override
    public String getCascadeStrategy() {
        return TaskCascadeStrategyEnum.ALL_CHILDREN.getCode();
    }

    @Override
    public void process(TaskCascadeParamDTO taskCascadeParamDTO) {
        String parentPath = taskCascadeParamDTO.getParentPath();

        String parentPathPrefix = parentPath + taskCascadeParamDTO.getTaskId() + "-";

        List<TaskInfo> taskList = taskQueryFacade.getTaskListByParentPathPrefix(parentPathPrefix);
        if (CollectionUtils.isEmpty(taskList)) {
            return;
        }

        List<Integer> ignoreUpdateStates = taskCascadeParamDTO.getIgnoreUpdateStates();
        if (CollectionUtils.isNotEmpty(ignoreUpdateStates)) {
            taskList = taskList.stream()
                    .filter(task -> !ignoreUpdateStates.contains(task.getState()))
                    .collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(taskList)) {
            return;
        }

        List<Long> taskIdList = null;
        Integer cascadeUpdateState = taskCascadeParamDTO.getCascadeUpdateState();
        Integer updateState = Objects.nonNull(cascadeUpdateState) ? cascadeUpdateState : taskCascadeParamDTO.getState();

        if (TaskEventEnum.DELETE.getCode().equals(taskCascadeParamDTO.getEventType())) {
            // 批量删除任务
            taskIdList = CollectionUtils.convertToList(taskList, TaskInfo::getId);
            taskFacade.batchDeleteTaskByIds(taskIdList, taskCascadeParamDTO.getModifiedBy());
        } else {
            if (Objects.isNull(updateState)) {
                return;
            }
            Asserts.notNull(BaseCode.getByCode(WorkOrderState.class, updateState), "非法的级联更新状态");

            taskIdList = taskList.stream()
                    .filter(task -> !Objects.equals(task.getState(), updateState))
                    .map(TaskInfo::getId)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(taskIdList)) {
                return;
            }

            List<TaskInfo> taskInfoList = taskInfoDao.listByIds(taskIdList);

            // 批量更新子任务状态
            taskFacade.batchUpdateTaskState(taskIdList, updateState, taskCascadeParamDTO.getModifiedBy());

            //发送
            batchSendAddTaskMq(taskInfoList, updateState);
        }

        if (!BooleanUtil.isTrue(taskCascadeParamDTO.getHasNoProcess())) {
            String processTitle = TaskEventEnum.DELETE.getCode().equals(taskCascadeParamDTO.getEventType())
                    ? ProcessTitleConstant.DEFAULT_TASK_CASCADE_DELETE
                    : ProcessTitleConstant.DEFAULT_TASK_CASCADE_UPDATE;
            taskFacade.batchAddProcess(taskIdList, taskCascadeParamDTO, updateState, processTitle);
        }
    }

    private void batchSendAddTaskMq(List<TaskInfo> taskInfoList, Integer updateState) {
        if (!WorkOrderState.TO_BE_CONFIRM.getCode().equals(updateState) || !WorkOrderState.PENDING.getCode().equals(updateState)) {
            return;
        }

        if (CollectionUtils.isEmpty(taskInfoList)) {
            return;
        }

        List<TaskInfo> approveWorkInfo = taskInfoList.stream()
                .filter(taskInfo -> WorkOrderState.TO_BE_APPROVE.getCode().equals(taskInfo.getState()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(approveWorkInfo)) {
            return;
        }

        Set<Long> taskTypeIds = approveWorkInfo.stream().map(TaskInfo::getTaskTypeId).collect(Collectors.toSet());
        Map<Long, TaskTypeConfig> configMap = taskTypeConfigFacade.getTaskTypeConfigMapByIds(taskTypeIds);
        if (CollectionUtils.isEmpty(configMap)) {
            return;
        }

        for (TaskInfo taskInfo : taskInfoList) {
            TaskTypeConfig taskTypeConfig = configMap.get(taskInfo.getTaskTypeId());
            if (Objects.isNull(taskTypeConfig)) {
                continue;
            }

            taskCreateComponent.sendAddTaskMq(taskInfo, taskTypeConfig, taskTypeConfig.getTagType(), taskInfo.getTenantId());
        }

    }
}
