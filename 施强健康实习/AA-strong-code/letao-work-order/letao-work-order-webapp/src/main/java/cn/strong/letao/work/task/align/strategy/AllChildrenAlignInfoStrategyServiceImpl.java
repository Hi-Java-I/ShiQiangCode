package cn.strong.letao.work.task.align.strategy;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskCascadeStrategyEnum;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dto.TaskAlignInfoParamDTO;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 所有子节点信息对齐更新
 *
 * @author Mars
 * @date 2023/7/17 16:55
 */
@Service
public class AllChildrenAlignInfoStrategyServiceImpl implements ITaskAlignInfoStrategyService {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Override
    public String getAlignInfoStrategy() {
        return TaskCascadeStrategyEnum.ALL_CHILDREN.getCode();
    }

    @Override
    public void process(TaskAlignInfoParamDTO taskAlignInfoParamDTO) {
        TaskInfo mainTask = Asserts.notNullAndReturn(taskQueryFacade.getTaskInfo(taskAlignInfoParamDTO.getTaskId()), "任务不存在");
        String parentPath = mainTask.getParentPath();

        String parentPathPrefix =  parentPath + taskAlignInfoParamDTO.getTaskId() + "-";

        List<TaskInfo> taskList = taskQueryFacade.getTaskListByParentPathPrefix(parentPathPrefix);
        if (CollectionUtils.isEmpty(taskList)) {
            return;
        }

        List<String> alignInfoFields = taskAlignInfoParamDTO.getAlignInfoFields();
        List<TaskInfo> updateTaskList = Lists.newArrayList();

        Long modifiedBy = mainTask.getModifiedBy();
        for (TaskInfo taskInfo : taskList) {
            TaskInfo updateTask = new TaskInfo();
            updateTask.setId(taskInfo.getId());
            updateTask.setModifiedBy(modifiedBy);

            if (alignInfoFields.contains("title")) {
                updateTask.setTitle(mainTask.getTitle());
            }
            if (alignInfoFields.contains("startTime")) {
                updateTask.setStartTime(mainTask.getStartTime());
            }
            if (alignInfoFields.contains("timeoutTime")) {
                updateTask.setTimeoutTime(mainTask.getTimeoutTime());
            }
            updateTaskList.add(updateTask);
        }
        if (CollectionUtils.isNotEmpty(updateTaskList)) {
            taskInfoDao.updateBatchById(updateTaskList);
        }
    }
}
