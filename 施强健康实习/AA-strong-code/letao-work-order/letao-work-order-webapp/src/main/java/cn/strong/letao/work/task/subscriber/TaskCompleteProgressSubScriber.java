//package cn.strong.letao.work.task.subscriber;
//
//import cn.strong.letao.work.order.config.MqProperties;
//import cn.strong.letao.work.order.constants.task.TaskEventEnum;
//import cn.strong.letao.work.order.core.observer.event.Event;
//import cn.strong.letao.work.order.core.observer.manager.EventManager;
//import cn.strong.letao.work.order.core.observer.subscriber.Subscriber;
//import cn.strong.letao.work.task.pojo.TaskEventMessage;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.rocketmq.spring.core.RocketMQTemplate;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.PostConstruct;
//import javax.annotation.Resource;
//
///**
// * 任务完成进度关联更新 订阅
// *
// * @author Mars
// * @date 2023/4/6 10:10
// */
//@Slf4j
//@Component
//public class TaskCompleteProgressSubScriber implements Subscriber<TaskEventMessage> {
//
//    private static final String MSG_DESTINATION = MqProperties.taskTopic + MqProperties.SEPARATOR + MqProperties.TASK_COMPLETE_PROGRESS_TAG;
//
//    @Resource
//    private EventManager eventManager;
//
//    @Resource
//    private RocketMQTemplate rocketMQTemplate;
//
//    @PostConstruct
//    public void subscribe() {
//        eventManager.subscribe(this, TaskEventEnum.CREATE, TaskEventEnum.UPDATE, TaskEventEnum.REVOKE, TaskEventEnum.DELETE, TaskEventEnum.COMPLETE);
//    }
//
//    @Override
//    public void execute(Event<TaskEventMessage> event, TaskEventMessage arg) {
//        log.info("开始发送任务完成进度关联更新消息, arg={}", arg);
//
//        rocketMQTemplate.syncSend(MSG_DESTINATION, arg);
//    }
//
//}
