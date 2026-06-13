package com.naiterui.ehp.bs.patient.handler;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bs.patient.prodocl.task.Task;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

public class TaskHandler {
    private static final String HOSTS = ConfigKeyUtil.getString(PatientConstant.TASK_SCHEDULE_HOST);
    private static Logger logger = LoggerFactory.getLogger(TaskHandler.class);

    /**
     * 创建tasks任务
     * TaskHandler.buildTask()
     *
     * @return
     *
     * @Author YongYang
     * @Date 2016年7月29日
     * @since 1.0.0
     */
    public static Task buildTask(String invokeTime, Integer taskType, String unionId, String callBack, Map<String, String> paramMap) {
        Task task = new Task();
        task.setHosts(HOSTS);
        task.setInvokeTime(invokeTime);
        task.setTaskType(taskType);
        task.setUnionId(unionId);
        task.setParamMap(paramMap);
        task.setCallBack(callBack);
        logger.info("---------TaskHandler buildTask Task：{}", task.toString());
        return task;
    }

}
