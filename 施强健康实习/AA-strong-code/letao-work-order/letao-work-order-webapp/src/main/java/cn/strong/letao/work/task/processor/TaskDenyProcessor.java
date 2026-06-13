package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskDenyEventReq;
import cn.strong.letao.work.task.component.TaskDenyComponent;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务拒绝 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.DENY)
@Slf4j
public class TaskDenyProcessor extends TaskBaseProcessor<TaskDenyEventReq, Boolean> {

    @Resource
    private TaskDenyComponent taskDenyComponent;

    @Override
    protected void buildBusinessChain() {
        this.setTransactionChain(taskDenyComponent);
    }

}