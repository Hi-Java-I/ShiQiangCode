package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskClaimEventReq;
import cn.strong.letao.work.task.component.TaskClaimComponent;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务认领 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.CLAIM)
@Slf4j
public class TaskClaimProcessor extends TaskBaseProcessor<TaskClaimEventReq, Boolean> {

    @Resource
    private TaskClaimComponent taskClaimComponent;

    @Override
    protected void buildBusinessChain() {
        this.setTransactionChain(taskClaimComponent);
    }

}