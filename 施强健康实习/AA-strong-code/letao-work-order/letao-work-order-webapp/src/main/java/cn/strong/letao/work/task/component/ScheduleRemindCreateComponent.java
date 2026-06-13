package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.dto.ReminderDTO;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.task.service.IScheduleRemindService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 日程提醒创建 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class ScheduleRemindCreateComponent extends TaskBaseBusinessComponent<TaskCreateEventReq, Long> {

    @Resource
    private IScheduleRemindService scheduleRemindService;

    @Override
    public void execute(TaskBaseAO<TaskCreateEventReq, Long> request) {
        TaskCreateEventReq req = request.getReq();
        List<ReminderDTO> reminders = req.getReminders();
        if (CollectionUtils.isEmpty(reminders)) {
            return;
        }

        Long mainTaskId = request.getResult();
        Long operatorId = request.getTaskAuthInfo().getOperatorId();
        scheduleRemindService.saveScheduleReminds(mainTaskId, operatorId, reminders);
    }

}