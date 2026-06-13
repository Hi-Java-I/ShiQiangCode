package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.check.TaskEditParamCheck;
import cn.strong.letao.work.task.component.*;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务修改 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.UPDATE)
@Slf4j
public class TaskUpdateProcessor extends TaskBaseProcessor<TaskUpdateEventReq, Boolean> {

    @Resource
    private TaskEditParamCheck taskEditParamCheck;

    @Resource
    private TaskUpdateComponent taskUpdateComponent;

    @Resource
    private TaskChildrenUpdateComponent taskChildrenUpdateComponent;

    @Resource
    private TaskRelationAddComponent taskRelationAddComponent;

    @Resource
    private TaskRelationTypeDeleteComponent taskRelationTypeDeleteComponent;

    @Resource
    private TaskRelationUpdateComponent taskRelationUpdateComponent;

    @Resource
    private ScheduleRemindUpdateComponent scheduleRemindUpdateComponent;

    @Resource
    private DelayTaskUpdateComponent delayTaskUpdateComponent;

    @Resource
    private TaskAlignInfoComponent taskAlignInfoComponent;

    @Override
    protected void buildParamCheckChain() {
        this.setChain(taskEditParamCheck);
    }

    @Override
    protected void buildBusinessChain() {
        this.setTransactionChain(taskUpdateComponent, taskAlignInfoComponent, taskChildrenUpdateComponent, taskRelationAddComponent,
                taskRelationTypeDeleteComponent, taskRelationUpdateComponent, scheduleRemindUpdateComponent, delayTaskUpdateComponent);
    }

}