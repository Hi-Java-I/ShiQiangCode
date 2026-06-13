package cn.strong.letao.work.order.core.observer.config;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.observer.event.Event;
import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 任务行为事件
 *
 * @author Mars
 * @date 2023/4/6 11:25
 */
@Configuration
public class TaskEventConfig {

    /**
     * 创建任务事件
     */
    @Bean("createTaskEvent")
    public Event<TaskEvent> createTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.CREATE;
            }
        };
    }

    /**
     * 修改任务事件
     */
    @Bean("updateTaskEvent")
    public Event<TaskEvent> updateTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.UPDATE;
            }
        };
    }

    /**
     * 修改任务事件
     */
    @Bean("claimTaskEvent")
    public Event<TaskEvent> claimTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.CLAIM;
            }
        };
    }

    /**
     * 完成任务事件
     */
    @Bean("completeTaskEvent")
    public Event<TaskEvent> completeTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.COMPLETE;
            }
        };
    }

    /**
     * 拒绝任务事件
     */
    @Bean("denyTaskEvent")
    public Event<TaskEvent> denyTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.DENY;
            }
        };
    }

    /**
     * 转派任务事件
     */
    @Bean("transferTaskEvent")
    public Event<TaskEvent> transferTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.TRANSFER;
            }
        };
    }

    /**
     * 撤回任务事件
     */
    @Bean("revokeTaskEvent")
    public Event<TaskEvent> revokeTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.REVOKE;
            }
        };
    }

    /**
     * 删除任务事件
     */
    @Bean("deleteTaskEvent")
    public Event<TaskEvent> deleteTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.DELETE;
            }
        };
    }

    /**
     * 失效任务事件
     */
    @Bean("invalidTaskEvent")
    public Event<TaskEvent> invalidTaskEvent() {
        return new Event<TaskEvent>() {
            @Override
            public TaskEventEnum eventType() {
                return TaskEventEnum.INVALID;
            }
        };
    }

}