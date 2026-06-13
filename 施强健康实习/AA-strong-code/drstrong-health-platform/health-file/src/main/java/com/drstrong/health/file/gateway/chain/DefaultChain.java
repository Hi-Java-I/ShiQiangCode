package com.drstrong.health.file.gateway.chain;

import com.drstrong.health.file.gateway.handler.FileValidationHandler;
import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;

import java.util.Collections;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 21:03
 */
public class DefaultChain implements Chain {
    private final List<FileValidationHandler> handlers;
    private int index;

    public DefaultChain(List<FileValidationHandler> handlers) {
        this(handlers, 0);
    }

    private DefaultChain(List<FileValidationHandler> handlers, int index) {
        this.handlers = Collections.unmodifiableList(handlers);
        this.index = index;
    }

    @Override
    public FileResult proceed(FileRequest fileRequest) {
        if (index >= handlers.size()) {
            return FileResult.ok();
        }

        FileValidationHandler current = handlers.get(index);
        Chain next = new DefaultChain(handlers, index + 1);
        return current.handle(fileRequest, next);
    }
}