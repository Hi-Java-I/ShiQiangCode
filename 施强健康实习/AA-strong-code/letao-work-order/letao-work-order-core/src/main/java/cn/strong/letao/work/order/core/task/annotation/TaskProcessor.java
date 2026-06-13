package cn.strong.letao.work.order.core.task.annotation;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 状态机引擎的处理器注解标识
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Component
public @interface TaskProcessor {

    /**
     * 任务操作事件
     */
    TaskEventEnum event();

    /**
     * 业务
     */
    String[] bizCode() default {};

    /**
     * 场景
     */
    String[] sceneId() default {};

}