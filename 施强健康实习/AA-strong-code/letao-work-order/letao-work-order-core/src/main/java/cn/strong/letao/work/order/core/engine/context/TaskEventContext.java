package cn.strong.letao.work.order.core.engine.context;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.processor.EmptyTaskProcessor;
import cn.strong.letao.work.order.core.engine.processor.AbstractTaskProcessor;
import cn.strong.letao.work.order.core.task.annotation.TaskProcessor;
import com.google.common.collect.Maps;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TaskEventContext implements ApplicationContextAware {

    public static final Map<TaskEventEnum, AbstractTaskProcessor> taskStrategyMap = Maps.newHashMap();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        applicationContext.getBeansWithAnnotation(TaskProcessor.class)
                .entrySet()
                .iterator()
                .forEachRemaining(entrySet -> {
                    TaskEventEnum event = entrySet.getValue().getClass().getAnnotation(TaskProcessor.class).event();
                    taskStrategyMap.put(event, (AbstractTaskProcessor) entrySet.getValue());
                });
    }

    public static <R, T> AbstractTaskProcessor<R, T> getTaskProcessor(TaskEventEnum taskEventEnum) {
        return taskStrategyMap.getOrDefault(taskEventEnum, new EmptyTaskProcessor<>());
    }

}
