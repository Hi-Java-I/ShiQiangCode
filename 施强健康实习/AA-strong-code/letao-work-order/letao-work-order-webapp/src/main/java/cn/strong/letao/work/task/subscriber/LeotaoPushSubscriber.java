package cn.strong.letao.work.task.subscriber;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.manager.EventManager;
import cn.strong.letao.work.order.core.observer.subscriber.Subscriber;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import cn.strong.letao.work.task.redis.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

/**
 * @author 张敏
 * @date 2024-05-07 19:43
 */
@Slf4j
@Component
public class LeotaoPushSubscriber implements Subscriber<TaskEventMessage> {

    @Resource
    private EventManager eventManager;

    @Resource
    private CacheService cacheService;


    private static final TaskEventEnum[] TASK_EVENT_ENUMS = {
            TaskEventEnum.CREATE, TaskEventEnum.UPDATE, TaskEventEnum.CLAIM, TaskEventEnum.DENY,
            TaskEventEnum.COMPLETE, TaskEventEnum.REVOKE, TaskEventEnum.DELETE, TaskEventEnum.INVALID, TaskEventEnum.TRANSFER
    };

    @PostConstruct
    public void subscribe() {
        eventManager.subscribe(this, TASK_EVENT_ENUMS);
    }

    @Override
    public void execute(Event<TaskEventMessage> event, TaskEventMessage arg) {
        //删除缓存
        log.info("删除缓存 type:{} , userId :{} ", event.eventType(), arg.getBelongUserId());
        cacheService.deleteCacheNum(arg.getBelongUserId());
        if (arg.getTaskEventEnum() == TaskEventEnum.TRANSFER) {
            cacheService.deleteCacheNum(arg.getTransferUserId());
        }
    }
}
