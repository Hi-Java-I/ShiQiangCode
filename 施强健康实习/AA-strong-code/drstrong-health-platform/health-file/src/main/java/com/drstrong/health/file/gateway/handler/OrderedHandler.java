package com.drstrong.health.file.gateway.handler;

import org.springframework.core.Ordered;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 20:56
 */
public interface OrderedHandler extends FileValidationHandler, Ordered {
    void setOrder(int order);
}