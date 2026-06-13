package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.dto.DelayTaskDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.service.IDelayTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 日程提醒更新 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class DelayTaskUpdateComponent extends TaskBaseBusinessComponent<TaskUpdateEventReq, Boolean> {

    @Resource
    private IDelayTaskService delayTaskService;

    @Override
    public void execute(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();
        List<DelayTaskDTO> delayTaskList = req.getDelayTaskList();
        if (Objects.isNull(req.getHasUpdateDelayTask()) && CollectionUtils.isEmpty(delayTaskList)) {
            return;
        }

        Long taskId = req.getTaskId();
        // 先删除对应的延时任务及计划任务记录
        delayTaskService.deleteDelayTasksByTaskId(taskId);

        // 先新增对应的延时任务及计划任务记录
        if (CollectionUtils.isEmpty(delayTaskList)) {
            return;
        }
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
        delayTaskService.saveDelayTasks(taskId, taskAuthInfo, req.getDelayTaskList());
    }

}