package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.context.TaskEventContext;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import cn.strong.letao.work.task.pojo.TaskCreateAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 子任务更新 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskChildrenUpdateComponent extends TaskBaseBusinessComponent<TaskUpdateEventReq, Boolean> {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Resource
    private TaskFacade taskFacade;

    @Override
    public void execute(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();
        if (CollectionUtils.isEmpty(req.getChildTaskList())) {
            return;
        }

        Long taskId = req.getTaskId();

        deleteAllChildrenTasks(taskId);

        addNewChildrenTasks(request, taskId);
    }

    private void addNewChildrenTasks(TaskBaseAO<TaskUpdateEventReq, Boolean> request, Long taskId) {
        TaskUpdateEventReq req = request.getReq();
        List<TaskCreateEventReq> childTaskList = req.getChildTaskList();
        if (CollectionUtils.isEmpty(childTaskList)) {
            return;
        }
        childTaskList.forEach(childTask -> childTask.setParentId(taskId));

        HeaderMessage headerMessage = request.getHeaderMessage();
        for (TaskCreateEventReq createEventReq : childTaskList) {
            TaskBaseAO<TaskCreateEventReq, Long> taskBaseAO = new TaskCreateAO(createEventReq, headerMessage);
            TaskEventContext.<TaskCreateEventReq, Long>getTaskProcessor(TaskEventEnum.CREATE).doProcess(taskBaseAO);
        }
    }

    private void deleteAllChildrenTasks(Long mainTaskId) {
        TaskInfo taskInfo = taskQueryFacade.getTaskInfo(mainTaskId);

        String parentPath = taskInfo.getParentPath();

        String parentPathPrefix = parentPath + mainTaskId + "-";

        List<TaskInfo> taskList = taskQueryFacade.getTaskListByParentPathPrefix(parentPathPrefix);
        if (CollectionUtils.isEmpty(taskList)) {
            return;
        }

        // 批量删除任务
        List<Long> taskIdList = CollectionUtils.convertToList(taskList, TaskInfo::getId);
        taskFacade.batchDeleteTaskByIds(taskIdList, taskInfo.getModifiedBy());
    }

}