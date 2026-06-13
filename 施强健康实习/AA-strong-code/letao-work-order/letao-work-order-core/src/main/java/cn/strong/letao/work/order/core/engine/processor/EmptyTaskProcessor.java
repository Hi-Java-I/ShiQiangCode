package cn.strong.letao.work.order.core.engine.processor;

import cn.strong.common.exception.ParamValiateException;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;

/**
 * 空任务处理器
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
public class EmptyTaskProcessor<R, T> extends AbstractTaskProcessor<R, T> {

    @Override
    public T doProcess(TaskBaseAO<R, T> request) {
        throw new ParamValiateException("不支持此操作");
    }

    @Override
    protected void initChain() {
        // do nothing
    }
}