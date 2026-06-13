package cn.strong.letao.work.task.service;

import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.pojo.Task;

public interface ITaskService {
    void saveTask(TaskInfo taskInfo, String processTitle, String processContent, Integer eventType);

    Task getTaskInfoById(Long taskId);

    Task getTaskInfoDTOById(Long taskId);
}
