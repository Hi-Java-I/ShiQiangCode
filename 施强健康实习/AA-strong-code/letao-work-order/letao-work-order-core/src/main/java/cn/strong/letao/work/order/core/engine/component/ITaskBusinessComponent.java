package cn.strong.letao.work.order.core.engine.component;

import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;

/**
 * @author Mars
 * @date 2023/4/11 23:01
 */
public interface ITaskBusinessComponent<R, T> extends IBusinessComponent<TaskBaseAO<R, T>> {
}
