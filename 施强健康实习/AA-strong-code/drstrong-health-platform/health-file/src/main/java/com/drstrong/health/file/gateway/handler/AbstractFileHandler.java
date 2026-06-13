package com.drstrong.health.file.gateway.handler;

import com.drstrong.health.file.gateway.chain.Chain;
import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 20:44
 */
@Component
public abstract class AbstractFileHandler implements OrderedHandler {
    private int order = Ordered.LOWEST_PRECEDENCE;

    @Override
    public void setOrder(int order) {
        this.order = order;
    }

    @Override
    public int getOrder() {
        Order orderAnno = AnnotationUtils.findAnnotation(getClass(), Order.class);
        return orderAnno != null ? orderAnno.value() : this.order;
    }

    @Override
    public FileResult handle(FileRequest request, Chain chain) {
        FileResult preCheck = preHandle(request);
        return !preCheck.isSuccess() ? preCheck :
                doHandle(request).isSuccess() ? chain.proceed(request) : doHandle(request);
    }

    protected FileResult preHandle(FileRequest request) {
        return FileResult.ok();
    }

    protected abstract FileResult doHandle(FileRequest request);
}