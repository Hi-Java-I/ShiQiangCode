package cn.strong.letao.work.order.core.observer.subscriber;

import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;

/**
 * 任务事件订阅者
 * 
 * @author Mars
 * @date 2023/4/6 11:26
 */
public interface Subscriber<T extends TaskEvent> {

    /**
     * 推送
     * @param event
     * @param arg
     */
    void execute(Event<T> event, T arg);
}