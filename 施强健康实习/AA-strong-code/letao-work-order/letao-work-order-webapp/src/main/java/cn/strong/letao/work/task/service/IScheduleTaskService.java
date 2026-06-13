package cn.strong.letao.work.task.service;

import cn.strong.letao.work.task.entity.ScheduleTask;

import java.util.List;

/**
 * <p>
 * 计划任务表 服务类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
public interface IScheduleTaskService {

    void batchSave(List<ScheduleTask> scheduleTasks, String topic);

    void prepareScheduleTaskAndToMq(ScheduleTask scheduleTask, String topic);
}
