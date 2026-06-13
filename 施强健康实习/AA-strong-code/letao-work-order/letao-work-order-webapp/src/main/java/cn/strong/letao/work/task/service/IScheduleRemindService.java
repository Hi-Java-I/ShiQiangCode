package cn.strong.letao.work.task.service;

import cn.strong.letao.work.order.model.dto.ReminderDTO;

import java.util.List;

/**
 * 日程提醒 功能服务
 *
 * @author Mars
 * @date 2023/9/20 18:24
 */
public interface IScheduleRemindService {

    void deleteScheduleRemindsByTaskId(Long taskId);

    void saveScheduleReminds(Long mainTaskId, Long operatorId, List<ReminderDTO> reminders);

}
