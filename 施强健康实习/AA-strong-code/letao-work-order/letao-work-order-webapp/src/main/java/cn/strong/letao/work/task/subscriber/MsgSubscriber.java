package cn.strong.letao.work.task.subscriber;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.manager.EventManager;
import cn.strong.letao.work.order.core.observer.subscriber.Subscriber;
import cn.strong.letao.work.task.message.MessageExecutor;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * 任务事件消息处理订阅
 *
 * @author Mars
 * @date 2023/4/6 10:10
 */
@Slf4j
@Component
public class MsgSubscriber implements Subscriber<TaskEventMessage> {

//    private static final String MSG_DESTINATION = MqProperties.taskMsgTopic;

    @Resource
    private EventManager eventManager;

    @Resource
    private MessageExecutor messageExecutor;

//    @Resource
//    private RocketMQTemplate rocketMQTemplate;
//
//    @Resource
//    private PostActionTransactionSynchronizationHandler postActionTransactionSynchronizationHandler;

    private static final TaskEventEnum[] TASK_EVENT_ENUMS = {
            TaskEventEnum.CREATE, TaskEventEnum.UPDATE, TaskEventEnum.DENY
    };

    @PostConstruct
    public void subscribe() {
        eventManager.subscribe(this, TASK_EVENT_ENUMS);
    }

    @Override
    public void execute(Event<TaskEventMessage> event, TaskEventMessage arg) {
        //  添加事务后置处理：发送消息到MQ，后续消费处理——对接消息中心的发送消息API
//        postActionTransactionSynchronizationHandler.addAction(
//                () -> rocketMQTemplate.syncSend(MSG_DESTINATION, arg),
//                ActionExecuteState.WHEN_COMMITTED);
        messageExecutor.execute(arg);
    }
}
