package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.task.check.TaskEditParamCheck;
import cn.strong.letao.work.task.component.*;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务创建 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.CREATE)
@Slf4j
public class TaskCreateProcessor extends TaskBaseProcessor<TaskCreateEventReq, Long> {

    @Resource
    private TaskEditParamCheck taskEditParamCheck;

    @Resource
    private TaskCreateComponent taskCreateComponent;

    @Resource
    private TaskChildrenCreateComponent taskChildrenCreateComponent;

    @Resource
    private TaskRelationCreateComponent taskRelationCreateComponent;

    @Resource
    private ScheduleRemindCreateComponent scheduleRemindCreateComponent;

    @Resource
    private DelayTaskCreateComponent delayTaskCreateComponent;

    @Override
    protected void buildParamCheckChain() {
        this.setChain(taskEditParamCheck);
    }

    @Override
    public void buildBusinessChain() {
        this.setTransactionChain(taskCreateComponent, taskChildrenCreateComponent, taskRelationCreateComponent,
                scheduleRemindCreateComponent, delayTaskCreateComponent);
    }

}