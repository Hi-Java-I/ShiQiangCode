package com.naiterui.ehp.bs.patient.service.impl;

import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.biz.ScheduleUtils;
import com.naiterui.ehp.bs.patient.prodocl.task.Task;
import com.naiterui.ehp.bs.patient.service.ITaskService;

@Service
public class TaskServiceImpl implements ITaskService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskServiceImpl.class);

    /**
     * 添加调度任务
     * IAsyTaskService.add()
     * @Author YongYang
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param task
     */
    @Override
    public void add(Task task) {
        try {
            LOGGER.info("------------ AsyTaskServiceImpl Method Add Params:{}", JacksonMapper.toJson(task));
            ScheduleUtils.addCustomerTask(task.getHosts(), task.getInvokeTime(), task.getTaskType(), task.getUnionId(), task.getCallBack(),
                                          task.getParamMap());
            LOGGER.info("------------ AsyTaskServiceImpl Method Add Success");
        } catch (Exception e) {
            LOGGER.error("------------ AsyTaskServiceImpl Method Add ERR UnionId:{}", task.getUnionId(), e);
        }

    }

    /**
     * 移除调度任务
     * IAsyTaskService.add()
     * @Author YongYang
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param task
     */
    @Override
    public void remove(Task task) {
        try {
            LOGGER.info("------------ AsyTaskServiceImpl Method Remove Params:{}", JacksonMapper.toJson(task));
            ScheduleUtils.removeCustomerTask(task.getHosts(), task.getTaskType(), task.getUnionId());
            LOGGER.info("------------ AsyTaskServiceImpl Method Remove Success");
        } catch (Exception e) {
            LOGGER.error("------------ AsyTaskServiceImpl Method Remove ERR UnionId:{}", task.getUnionId(), e);
        }

    }
}
