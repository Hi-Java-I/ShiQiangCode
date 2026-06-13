package cn.strong.letao.work.task.job;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.TaskTimeoutEventReq;
import cn.strong.letao.work.task.component.TaskTimeoutComponent;
import cn.strong.letao.work.task.pojo.TaskCommonAO;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 任务超时失效定时任务 1分钟定时任务
 *
 * @author szz
 * @date 2023/4/12 9:52
 */
@Component
@Slf4j
@RefreshScope
public class TaskOvertimeJob {
    @Resource
    private TaskTimeoutComponent taskTimeoutComponent;

    @XxlJob("taskOvertimeJob")
    public ReturnT<String> taskOvertimeJob(String param) {
        log.info("start taskOvertimeJob, swTraceId={}, param={}", TraceContext.traceId(), param);
        TaskTimeoutEventReq taskTimeoutEventReq = new TaskTimeoutEventReq();
        TaskBaseAO<TaskTimeoutEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskTimeoutEventReq, null, TaskEventEnum.TIMEOUT);
        taskTimeoutComponent.execute(taskBaseAO);
        return ReturnT.SUCCESS;
    }
}
