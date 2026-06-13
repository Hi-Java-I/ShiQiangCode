package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskCompleteEventReq;
import cn.strong.letao.work.task.component.TaskCompleteComponent;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务完成 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.COMPLETE)
@Slf4j
public class TaskCompleteProcessor extends TaskBaseProcessor<TaskCompleteEventReq, Boolean> {

    @Resource
    private TaskCompleteComponent taskCompleteComponent;

    @Override
    protected void buildBusinessChain() {
        this.setTransactionChain(taskCompleteComponent);
    }

}