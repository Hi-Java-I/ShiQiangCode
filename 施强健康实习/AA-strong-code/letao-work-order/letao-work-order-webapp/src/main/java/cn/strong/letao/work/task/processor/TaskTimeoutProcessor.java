package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.model.request.task.TaskTimeoutEventReq;
import cn.strong.letao.work.task.component.TaskTimeoutComponent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 超时流程
 * @author szz
 * @date 2023/4/12 9:59
 */
@Component
public class TaskTimeoutProcessor extends TaskBaseProcessor<TaskTimeoutEventReq,Boolean> {
    @Resource
    private TaskTimeoutComponent taskTimeoutComponent;
    @Override
    void buildBusinessChain() {
        this.setChain(taskTimeoutComponent);
    }
}
