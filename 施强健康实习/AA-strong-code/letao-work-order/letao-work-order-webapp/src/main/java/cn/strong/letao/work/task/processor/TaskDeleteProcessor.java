package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskDeleteEventReq;
import cn.strong.letao.work.task.component.DelayTaskDeleteComponent;
import cn.strong.letao.work.task.component.ScheduleRemindDeleteComponent;
import cn.strong.letao.work.task.component.TaskDeleteComponent;
import cn.strong.letao.work.task.component.TaskRelationDeleteComponent;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务删除 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.DELETE)
@Slf4j
public class TaskDeleteProcessor extends TaskBaseProcessor<TaskDeleteEventReq, Boolean> {

    @Resource
    private TaskDeleteComponent taskDeleteComponent;

    @Resource
    private TaskRelationDeleteComponent taskRelationDeleteComponent;

    @Resource
    private ScheduleRemindDeleteComponent scheduleRemindDeleteComponent;

    @Resource
    private DelayTaskDeleteComponent delayTaskDeleteComponent;

    @Override
    protected void buildBusinessChain() {
        this.setTransactionChain(taskRelationDeleteComponent, scheduleRemindDeleteComponent, delayTaskDeleteComponent, taskDeleteComponent);
    }

}