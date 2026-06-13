package cn.strong.letao.work.order.core.engine.handler;

import org.springframework.beans.factory.InitializingBean;

/**
 * @author ppeng
 * @date 2020/9/21 10:49
 * @description
 */
public interface TaskHandler extends InitializingBean {

    <R> void handler(R r);
}
