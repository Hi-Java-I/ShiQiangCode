package cn.strong.letao.work.task.service;

import cn.strong.letao.work.order.model.dto.DelayTaskDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;

import java.util.List;

/**
 * 日程提醒 功能服务
 *
 * @author Mars
 * @date 2023/9/20 18:24
 */
public interface IDelayTaskService {

    void deleteDelayTasksByTaskId(Long taskId);

    void saveDelayTasks(Long mainTaskId, TaskAuthInfo taskAuthInfo, List<DelayTaskDTO> delayTaskList);

}
