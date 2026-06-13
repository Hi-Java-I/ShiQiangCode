package cn.strong.letao.work.task.subscriber;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.manager.EventManager;
import cn.strong.letao.work.order.core.observer.subscriber.Subscriber;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Objects;

/**
 * 任务事件消息处理订阅
 *
 * @author Mars
 * @date 2023/4/6 10:10
 */
@Slf4j
@Component
public class HeatlthSubscriber implements Subscriber<TaskEventMessage> {

    @Resource
    private EventManager eventManager;

    @Resource
    private TaskFacade taskFacade;

    private static final TaskEventEnum[] TASK_EVENT_ENUMS = {
            TaskEventEnum.CREATE
    };

    @PostConstruct
    public void subscribe() {
        eventManager.subscribe(this, TASK_EVENT_ENUMS);
    }

    @Override
    public void execute(Event<TaskEventMessage> event, TaskEventMessage arg) {
        if (!BooleanUtils.isTrue(arg.getHasCreateHealthTodo())) {
            return;
        }
        Long healthTodoId = taskFacade.createHealthTodo(arg);
        if (Objects.isNull(healthTodoId)) {
            return;
        }

        // 关联健康待办ID
        String taskExtraInfo = arg.getTaskExtraInfo();
        TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
        if (Objects.isNull(taskExtraInfoDTO)) {
            taskExtraInfoDTO = new TaskExtraInfoDTO();
        }
        taskExtraInfoDTO.setHealthTodoId(healthTodoId);
        taskFacade.updateTaskExtraInfoById(arg.getTaskId(), JSON.toJSONString(taskExtraInfoDTO));
    }
}
