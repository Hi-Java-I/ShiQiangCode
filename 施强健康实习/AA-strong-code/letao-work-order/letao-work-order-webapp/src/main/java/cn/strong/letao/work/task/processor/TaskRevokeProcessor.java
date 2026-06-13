package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskRevokeEventReq;
import cn.strong.letao.work.task.component.TaskRelationDeleteComponent;
import cn.strong.letao.work.task.component.TaskRevokeComponent;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务撤回 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.REVOKE)
@Slf4j
public class TaskRevokeProcessor extends TaskBaseProcessor<TaskRevokeEventReq, Boolean> {

    @Resource
    private TaskRelationDeleteComponent taskRelationDeleteComponent;

    @Resource
    private TaskRevokeComponent taskRevokeComponent;

    @Override
    protected void buildBusinessChain() {
        this.setTransactionChain(taskRelationDeleteComponent, taskRevokeComponent);
    }

}