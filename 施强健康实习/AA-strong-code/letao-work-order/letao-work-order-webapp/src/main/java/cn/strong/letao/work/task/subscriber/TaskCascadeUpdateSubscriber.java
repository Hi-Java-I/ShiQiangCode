package cn.strong.letao.work.task.subscriber;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.manager.EventManager;
import cn.strong.letao.work.order.core.observer.subscriber.Subscriber;
import cn.strong.letao.work.task.cascade.factory.TaskCascadeStrategyFactory;
import cn.strong.letao.work.task.dto.TaskCascadeParamDTO;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * 任务级联更新 订阅
 *
 * @author Mars
 * @date 2023/4/6 10:10
 */
@Slf4j
@Component
public class TaskCascadeUpdateSubscriber implements Subscriber<TaskEventMessage> {

    @Resource
    private EventManager eventManager;

    @Resource
    private TaskCascadeStrategyFactory taskCascadeStrategyFactory;

    private static final TaskEventEnum[] TASK_EVENT_ENUMS = {
            TaskEventEnum.CREATE, TaskEventEnum.UPDATE, TaskEventEnum.CLAIM, TaskEventEnum.DENY, TaskEventEnum.REVOKE,
            TaskEventEnum.COMPLETE, TaskEventEnum.DELETE, TaskEventEnum.INVALID
    };

    @PostConstruct
    public void subscribe() {
        eventManager.subscribe(this, TASK_EVENT_ENUMS);
    }

    @Override
    public void execute(Event<TaskEventMessage> event, TaskEventMessage arg) {
        if (StringUtils.isNotBlank(arg.getDownCascadeUpdateStrategy())) {
            TaskCascadeParamDTO taskCascadeParamDTO = BeanUtil.copyProperties(arg, TaskCascadeParamDTO.class);
            taskCascadeParamDTO.setEventType(arg.getTaskEventEnum().getCode());
            taskCascadeParamDTO.setCascadeStrategy(arg.getDownCascadeUpdateStrategy());
            taskCascadeParamDTO.setCascadeUpdateState(arg.getDownCascadeUpdateState());
            taskCascadeParamDTO.setIgnoreUpdateStates(arg.getDownIgnoreUpdateStates());
            taskCascadeParamDTO.setHasNoProcess(arg.getHasNoProcess());
            log.info("开始处理向下任务级联更新, taskCascadeParamDTO={}", taskCascadeParamDTO);
            taskCascadeStrategyFactory.process(taskCascadeParamDTO);
        }

        if (StringUtils.isNotBlank(arg.getBrotherCascadeUpdateStrategy())) {
            TaskCascadeParamDTO taskCascadeParamDTO = BeanUtil.copyProperties(arg, TaskCascadeParamDTO.class);
            taskCascadeParamDTO.setEventType(arg.getTaskEventEnum().getCode());
            taskCascadeParamDTO.setCascadeStrategy(arg.getBrotherCascadeUpdateStrategy());
            taskCascadeParamDTO.setCascadeUpdateState(arg.getBrotherCascadeUpdateState());
            taskCascadeParamDTO.setHasNoProcess(arg.getHasNoProcess());
            log.info("开始处理兄弟任务级联更新, taskCascadeParamDTO={}", taskCascadeParamDTO);
            taskCascadeStrategyFactory.process(taskCascadeParamDTO);
        }

        if (StringUtils.isNotBlank(arg.getUpCascadeUpdateStrategy())) {
            TaskCascadeParamDTO taskCascadeParamDTO = BeanUtil.copyProperties(arg, TaskCascadeParamDTO.class);
            taskCascadeParamDTO.setEventType(arg.getTaskEventEnum().getCode());
            taskCascadeParamDTO.setCascadeStrategy(arg.getUpCascadeUpdateStrategy());
            taskCascadeParamDTO.setCascadeUpdateState(arg.getUpCascadeUpdateState());
            taskCascadeParamDTO.setHasNoProcess(arg.getHasNoProcess());
            log.info("开始处理向上任务级联更新, taskCascadeParamDTO={}", taskCascadeParamDTO);
            taskCascadeStrategyFactory.process(taskCascadeParamDTO);
        }
    }

}
