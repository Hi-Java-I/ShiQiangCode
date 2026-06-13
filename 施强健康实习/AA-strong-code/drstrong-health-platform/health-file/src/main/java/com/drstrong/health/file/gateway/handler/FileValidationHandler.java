package com.drstrong.health.file.gateway.handler;

import com.drstrong.health.file.gateway.chain.Chain;
import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 20:43
 */
public interface FileValidationHandler {
    FileResult handle(FileRequest fileRequest, Chain chain);
}