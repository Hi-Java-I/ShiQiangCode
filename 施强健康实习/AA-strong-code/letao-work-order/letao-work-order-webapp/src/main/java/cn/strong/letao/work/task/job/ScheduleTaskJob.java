package cn.strong.letao.work.task.job;

import cn.strong.letao.work.order.constants.task.MqConstant;
import cn.strong.letao.work.order.constants.task.ScheduleTaskSourceTypeEnum;
import cn.strong.letao.work.order.constants.task.ScheduleTaskStatusEnum;
import cn.strong.letao.work.task.dao.ScheduleTaskDao;
import cn.strong.letao.work.task.entity.ScheduleTask;
import cn.strong.letao.work.task.service.IScheduleTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 计划任务 定时任务
 * 
 * @author Mars
 * @date 2023/7/3 11:10
 */
@Component
@Slf4j
public class ScheduleTaskJob {

    @Resource
    private ScheduleTaskDao scheduleTaskDao;

    @Resource
    private IScheduleTaskService scheduleTaskService;

    @Value("${mq.prefix:}" + MqConstant.SCHEDULE_REMIND_TOPIC)
    private String scheduleRemindTopic;

    @Value("${mq.prefix:}" + MqConstant.DELAY_TASK_TOPIC)
    private String delayTaskTopic;

    @XxlJob("scheduleTaskJob")
    public ReturnT<String> executeInternal(String param) {
        log.info("scheduleTaskJob starting, swTraceId={}, param={}", TraceContext.traceId(), param);
        LocalDateTime now = LocalDateTime.now();

        List<ScheduleTask> pendingScheduleTasks = scheduleTaskDao.getByTaskStatusAndActionTimeBetween(ScheduleTaskStatusEnum.PENDING.getCode(), now, now.plusMinutes(70));
        pendingScheduleTasks.forEach(scheduleTask -> {
            if (scheduleTask.getSourceType().equals(ScheduleTaskSourceTypeEnum.SCHEDULE_REMIND.getCode())) {
                scheduleTaskService.prepareScheduleTaskAndToMq(scheduleTask, scheduleRemindTopic);
            } else if (scheduleTask.getSourceType().equals(ScheduleTaskSourceTypeEnum.DELAY_TASK.getCode())) {
                scheduleTaskService.prepareScheduleTaskAndToMq(scheduleTask, delayTaskTopic);
            }
        });
        return ReturnT.SUCCESS;
    }

}
