package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.dto.ReminderDTO;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.service.IScheduleRemindService;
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
public class ScheduleRemindUpdateComponent extends TaskBaseBusinessComponent<TaskUpdateEventReq, Boolean> {

    @Resource
    private IScheduleRemindService scheduleRemindService;

    @Override
    public void execute(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();
        List<ReminderDTO> reminders = req.getReminders();
        if (Objects.isNull(req.getHasUpdateRemind()) && CollectionUtils.isEmpty(reminders)) {
            return;
        }

        Long taskId = req.getTaskId();
        // 先删除对应的日程提醒及计划任务记录
        scheduleRemindService.deleteScheduleRemindsByTaskId(taskId);

        // 先新增对应的日程提醒及计划任务记录
        if (CollectionUtils.isEmpty(reminders)) {
            return;
        }
        Long operatorId = request.getTaskAuthInfo().getOperatorId();
        scheduleRemindService.saveScheduleReminds(taskId, operatorId, reminders);
    }

}