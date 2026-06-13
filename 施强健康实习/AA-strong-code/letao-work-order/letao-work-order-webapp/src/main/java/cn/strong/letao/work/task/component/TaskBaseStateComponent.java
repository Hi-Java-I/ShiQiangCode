package cn.strong.letao.work.task.component;

import cn.strong.letao.work.order.core.engine.component.ITaskBusinessComponent;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.TaskBaseStateReq;
import cn.strong.letao.work.order.model.request.task.TaskConfig;
import cn.strong.letao.work.task.utils.TaskUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 任务处理后的目标状态组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskBaseStateComponent implements ITaskBusinessComponent<TaskBaseStateReq, Boolean> {

    @Resource
    private TaskUtil taskUtil;

    @Override
    public void execute(TaskBaseAO<TaskBaseStateReq, Boolean> request) {
        TaskBaseStateReq req = request.getReq();

        // 1、先从请求参数中获取
        if (Objects.nonNull(req.getState())) {
            return;
        }

        // 2、再从请求头中获取
        TaskConfig taskConfig = request.getTaskConfig();
        if (Objects.nonNull(taskConfig)) {
            Integer taskTargetState = taskConfig.getTaskTargetState();
            if (Objects.nonNull(taskTargetState)) {
                req.setState(taskTargetState);
                return;
            }
        }

        // 3、最后从配置中获取，配置中没有，则取默认值
        Integer targetState = taskUtil.getTargetStateOrDefault(request.getTaskAuthInfo().getSystemId(), null);
        req.setState(targetState);
    }

}