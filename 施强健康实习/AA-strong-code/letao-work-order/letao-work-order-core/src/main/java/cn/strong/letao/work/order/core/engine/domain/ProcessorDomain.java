package cn.strong.letao.work.order.core.engine.domain;

import java.util.Set;

/**
 * 处理器实体接口
 *
 * @author Mars
 * @date 2023/4/2 23:36
 */
public interface ProcessorDomain<T> {

    /**
     * 获取结果
     * @return
     */
    T getResult();

    void setResult(T t);

    /**
     * 忽略错误码
     * @return
     */
    default Set<String> getIgnoreException(){
        return null;
    }
}