package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import cn.strong.letao.work.task.component.TaskAddProcessComponent;
import lombok.extern.slf4j.Slf4j;
import javax.annotation.Resource;

/**
 * 任务处理过程添加处理器
 * @author szz
 * @date 2023/4/27 17:48
 */
@TaskProcessor(event = TaskEventEnum.ADD_PROCESS)
@Slf4j
public class TaskAddProcessProcessor extends TaskBaseProcessor<TaskAddProcessComponent, Boolean> {

    @Resource
    private TaskAddProcessComponent taskAddProcessComponent;

    @Override
    protected void buildBusinessChain() {
        this.setChain(taskAddProcessComponent);
    }
}
