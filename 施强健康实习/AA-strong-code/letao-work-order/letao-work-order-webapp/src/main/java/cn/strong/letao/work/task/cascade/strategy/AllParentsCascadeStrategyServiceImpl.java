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
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 所有父节点级联更新
 *
 * @author Mars
 * @date 2023/7/17 16:55
 */
@Service
public class AllParentsCascadeStrategyServiceImpl implements ITaskCascadeStrategyService {

    @Resource
    private TaskFacade taskFacade;

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Override
    public String getCascadeStrategy() {
        return TaskCascadeStrategyEnum.ALL_PARENTS.getCode();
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

        String[] taskIdArr = StringUtils.split(parentPath, "-");
        if (CollectionUtils.isEmpty(taskIdArr)) {
            return;
        }
        List<Long> taskIdList = Arrays.stream(taskIdArr).map(Long::valueOf).collect(Collectors.toList());

        List<TaskInfo> taskStates = taskQueryFacade.getTaskStatesByIds(taskIdList);
        taskIdList = taskStates.stream()
                .filter(task -> !Objects.equals(task.getState(), updateState))
                .map(TaskInfo::getId)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(taskIdList)) {
            return;
        }

        // 批量更新父任务状态
        taskFacade.batchUpdateTaskState(taskIdList, updateState, taskCascadeParamDTO.getModifiedBy());

        if (!BooleanUtil.isTrue(taskCascadeParamDTO.getHasNoProcess())) {
            taskFacade.batchAddProcess(taskIdList, taskCascadeParamDTO, updateState, ProcessTitleConstant.DEFAULT_TASK_CASCADE_UPDATE);
        }
    }
}
