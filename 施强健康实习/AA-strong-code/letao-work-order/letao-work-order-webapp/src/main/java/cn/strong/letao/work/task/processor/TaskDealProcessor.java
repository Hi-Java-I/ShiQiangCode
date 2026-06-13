package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.order.model.request.task.TaskDealEventReq;
import cn.strong.letao.work.task.component.TaskDealComponent;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 任务处理 处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@TaskProcessor(event = TaskEventEnum.DEAL)
@Slf4j
public class TaskDealProcessor extends TaskBaseProcessor<TaskDealEventReq, Boolean> {

    @Resource
    private TaskDealComponent taskDealComponent;

    @Override
    protected void buildBusinessChain() {
        this.setChain(taskDealComponent);
    }

}