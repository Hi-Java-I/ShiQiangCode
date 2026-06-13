package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskTransferEventReq;
import cn.strong.letao.work.task.component.TaskTransferComponent;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务转派 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.TRANSFER)
@Slf4j
public class TaskTransferProcessor extends TaskBaseProcessor<TaskTransferEventReq, Boolean> {

    @Resource
    private TaskTransferComponent taskTransferComponent;

    @Override
    protected void buildBusinessChain() {
        this.setTransactionChain(taskTransferComponent);
    }

}