package com.drstrong.health.file.gateway.handler;

import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/14 10:53
 */
@Component
public class FilePathHandler extends AbstractFileHandler {
    @Override
    public int getOrder() {
        return 10;
    }

    @Override
    protected FileResult doHandle(FileRequest request) {
        return FileResult.ok();
    }
}
