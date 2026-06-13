package cn.strong.letao.work.order.core.engine.processor;

import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;

import javax.annotation.PostConstruct;

/**
 * 任务处理器基类
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
public abstract class AbstractTaskProcessor<R, T> extends Processor<TaskBaseAO<R, T>, T> {

    @PostConstruct
    protected abstract void initChain();

}