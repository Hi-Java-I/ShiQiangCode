package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.dto.DelayTaskDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.task.service.IDelayTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 延时任务创建 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class DelayTaskCreateComponent extends TaskBaseBusinessComponent<TaskCreateEventReq, Long> {

    @Resource
    private IDelayTaskService delayTaskService;

    @Override
    public void execute(TaskBaseAO<TaskCreateEventReq, Long> request) {
        TaskCreateEventReq req = request.getReq();
        List<DelayTaskDTO> delayTaskList = req.getDelayTaskList();
        if (CollectionUtils.isEmpty(delayTaskList)) {
            return;
        }

        Long mainTaskId = request.getResult();
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();
        delayTaskService.saveDelayTasks(mainTaskId, taskAuthInfo, delayTaskList);
    }

}