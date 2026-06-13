package cn.strong.letao.work.task.processor;

import cn.strong.letao.work.order.core.engine.processor.AbstractTaskProcessor;
import cn.strong.letao.work.task.component.TaskBaseStateComponent;

import javax.annotation.Resource;

/**
 * 任务公共处理器基类
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
public abstract class TaskBaseProcessor<R, T> extends AbstractTaskProcessor<R, T> {

    @Resource
    private TaskBaseStateComponent taskBaseStateComponent;

    protected void initChain() {
        buildParamCheckChain();

        buildBaseChain();

        buildBusinessChain();
    }

    protected void buildParamCheckChain() {

    }

    protected void buildBaseChain() {
        this.setChain(taskBaseStateComponent);
    }

    abstract void buildBusinessChain();
}