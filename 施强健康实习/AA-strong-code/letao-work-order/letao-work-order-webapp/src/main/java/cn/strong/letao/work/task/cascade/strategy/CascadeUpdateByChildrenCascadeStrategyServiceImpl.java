package cn.strong.letao.work.task.cascade.strategy;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.task.constant.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.TaskCascadeStrategyEnum;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.dto.TaskCascadeParamDTO;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import cn.strong.letao.work.task.utils.TaskUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 通过子节点级联更新父节点
 *
 * @author Mars
 * @date 2023/7/17 16:55
 */
@Service
public class CascadeUpdateByChildrenCascadeStrategyServiceImpl implements ITaskCascadeStrategyService {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Override
    public String getCascadeStrategy() {
        return TaskCascadeStrategyEnum.CASCADE_UPDATE_BY_CHILDREN.getCode();
    }

    @Override
    public void process(TaskCascadeParamDTO taskCascadeParamDTO) {
        Integer cascadeUpdateState = taskCascadeParamDTO.getCascadeUpdateState();
        Integer updateState = Objects.nonNull(cascadeUpdateState) ? cascadeUpdateState : taskCascadeParamDTO.getState();
        if (Objects.isNull(updateState)) {
            return;
        }
        Asserts.notNull(BaseCode.getByCode(WorkOrderState.class, updateState), "非法的级联更新状态");

        String parentPath = taskCascadeParamDTO.getParentPath();

        // 已经是根节点，无需向上级联更新
        if (StringUtils.isEmpty(parentPath) || parentPath.length() <= 2) {
            return;
        }

        String parentPathPrefix = parentPath.substring(0, parentPath.indexOf("-", 2) + 1);
        if (StringUtils.isEmpty(parentPathPrefix)) {
            return;
        }
        List<TaskInfo> taskList = taskQueryFacade.getTaskListByParentPathPrefix(parentPathPrefix);
        if (CollectionUtils.isEmpty(taskList)) {
            return;
        }
        Long rootTaskId = TaskUtil.getParentTaskId(parentPathPrefix);
        TaskInfo rootTaskInfo = taskQueryFacade.getTaskInfo(rootTaskId);
        Asserts.notNullAndReturn(rootTaskInfo, "根任务不存在");
        taskList.add(rootTaskInfo);

        List<Long> taskIdList = Lists.newArrayList();
        while (parentPath.length() > 2) {
            final String finalParentPath = parentPath;
            boolean isCascadeParentTask = taskList.stream()
                    .filter(task -> finalParentPath.equals(task.getParentPath()))
                    .filter(task -> !WorkOrderState.REVOKE.getCode().equals(task.getState()))
                    .allMatch(task -> Objects.equals(updateState, task.getState()));
            if (!isCascadeParentTask) {
                break;
            }
            Long parentTaskId = TaskUtil.getParentTaskId(parentPath);
            if (parentTaskId <= 0) {
                break;
            }

            // 以下步骤很关键
            taskList.stream()
                    .filter(t -> Objects.equals(t.getId(), parentTaskId))
                    .filter(t -> !Objects.equals(t.getState(), updateState))
                    .findAny()
                    .ifPresent(t -> {
                        t.setState(updateState);
                        taskIdList.add(parentTaskId);
                    });

            parentPath = parentPath.substring(0, parentPath.lastIndexOf(parentTaskId + "-"));
        }

        if (CollectionUtils.isEmpty(taskIdList)) {
            return;
        }

        // 批量更新父任务状态
        taskFacade.batchUpdateTaskState(taskIdList, updateState, taskCascadeParamDTO.getModifiedBy());

        if (!BooleanUtil.isTrue(taskCascadeParamDTO.getHasNoProcess())) {
            // 批量保存任务处理过程
            taskFacade.batchAddProcess(taskIdList, taskCascadeParamDTO, updateState, ProcessTitleConstant.DEFAULT_TASK_CASCADE_UPDATE);
        }
    }

}
