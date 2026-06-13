package cn.strong.letao.work.order.core.observer.event;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.observer.subscriber.Subscriber;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 事件
 * 
 * @author Mars
 * @date 2023/4/6 11:26
 */
@Slf4j
public abstract class Event<T extends TaskEvent> {

    /**
     * 订阅者集合
     */
    private final List<Subscriber<T>> subscribers = Collections.synchronizedList(new ArrayList<>());

    /**
     * 发布
     *
     * @param arg
     */
    public void publish(T arg) {
        log.info("taskEventPush arg:{}", JSON.toJSONString(arg));
        if (arg.getTaskEventEnum() == null || arg.getTaskEventEnum() != eventType()) {
            log.error("taskEventPush 任务事件类型不匹配arg={}", JSON.toJSONString(arg));
            return;
        }
        for (Subscriber<T> item : subscribers) {
            item.execute(this, arg);
        }
    }

    /**
     * 订阅
     *
     * @param subscriber
     */
    public void subscribe(Subscriber<T> subscriber) {
        subscribers.add(subscriber);
    }

    /**
     * 事件类型
     *
     * @return
     */
    public abstract TaskEventEnum eventType();
}