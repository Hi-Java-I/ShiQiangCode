package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bs.patient.prodocl.task.Task;

/**
 * 任务功能
 * @author YongYang
 * @since 1.0.0
 */
public interface ITaskService {

    /**
     * 添加调度任务
     * IAsyTaskService.add()
     * @Author YongYang
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param task
     */
    void add(Task task);

    /**
     * 删除调度任务
     * IAsyTaskService.remove()
     * @Author YongYang
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param task
     */
    void remove(Task task);

}
