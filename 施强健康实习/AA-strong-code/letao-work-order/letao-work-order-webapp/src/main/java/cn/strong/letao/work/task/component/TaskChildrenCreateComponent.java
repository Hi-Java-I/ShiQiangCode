package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.context.TaskEventContext;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.task.pojo.TaskCreateAO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 子任务创建 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskChildrenCreateComponent extends TaskBaseBusinessComponent<TaskCreateEventReq, Long> {

    @Override
    public void execute(TaskBaseAO<TaskCreateEventReq, Long> request) {
        Long mainTaskId = request.getResult();

        TaskCreateEventReq req = request.getReq();
        List<TaskCreateEventReq> childTaskList = req.getChildTaskList();
        if (CollectionUtils.isEmpty(childTaskList)) {
            return;
        }
        childTaskList.forEach(childTask -> childTask.setParentId(mainTaskId));

        HeaderMessage headerMessage = request.getHeaderMessage();
        for (TaskCreateEventReq createEventReq : childTaskList) {
            TaskBaseAO<TaskCreateEventReq, Long> taskBaseAO = new TaskCreateAO(createEventReq, headerMessage);
            TaskEventContext.<TaskCreateEventReq, Long>getTaskProcessor(TaskEventEnum.CREATE).doProcess(taskBaseAO);
        }
    }

}