package cn.strong.letao.work.order.core.observer.manager;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import cn.strong.letao.work.order.core.observer.subscriber.Subscriber;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 事件管理
 *
 * @author Mars
 * @date 2023/4/6 11:26
 */
@Slf4j
@Service
public class EventManager {

    /**
     * 事件映射
     */
    @Getter
    private final Map<Integer, Event> eventMap = Maps.newConcurrentMap();

    @Autowired
    public EventManager(List<Event<TaskEvent>> events) {
        if (CollectionUtils.isNotEmpty(events)) {
            events.forEach(a -> eventMap.put(a.eventType().getCode(), a));
        }
    }

    /**
     * 订阅
     *
     * @param subscriber
     * @param types
     * @param <T>
     */
    public <T extends TaskEvent> void subscribe(Subscriber<T> subscriber, TaskEventEnum... types) {
        for (TaskEventEnum eventType : types) {
            Event event = eventMapGet(eventType);
            if (Objects.nonNull(event)) {
                event.subscribe(subscriber);
            }
        }
    }

    /**
     * 通知
     * 对内部订阅的进行通知
     *
     * @param taskEvent
     * @param <T>
     */
    public <T extends TaskEvent> void push(T taskEvent) {
        if (taskEvent == null || taskEvent.getTaskEventEnum() == null || taskEvent.getTaskId() == null) {
            log.error("TaskEvent eventType or userId is null, args:{}", taskEvent);
            return;
        }
        TaskEventEnum eventType = taskEvent.getTaskEventEnum();
        Event event = eventMapGet(eventType);
        if (event != null) {
            event.publish(taskEvent);
        }
    }

    /**
     * 事件类型是否有映射事件
     *
     * @return
     */
    private Event eventMapGet(TaskEventEnum eventType) {
        Event event = eventMap.get(eventType.getCode());
        if (event == null) {
            log.error("未匹配到对应监听事件");
            return null;
        }
        return event;
    }
}