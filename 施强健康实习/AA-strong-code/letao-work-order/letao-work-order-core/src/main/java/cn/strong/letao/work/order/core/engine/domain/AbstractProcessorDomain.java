package cn.strong.letao.work.order.core.engine.domain;

/**
 * 处理器实体抽象类
 * 
 * @author Mars
 * @date 2023/4/2 23:38
 */
public abstract class AbstractProcessorDomain<R, T> implements ProcessorDomain<T> {

    protected final R req;

    private T result;

    protected AbstractProcessorDomain(R req) {
        this.req = req;
    }

    public R getReq() {
        return req;
    }

    @Override
    public T getResult() {
        return result;
    }

    @Override
    public void setResult(T result) {
        this.result = result;
    }

}