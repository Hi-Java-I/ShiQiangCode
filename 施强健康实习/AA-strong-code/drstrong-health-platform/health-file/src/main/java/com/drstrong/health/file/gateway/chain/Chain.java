package com.drstrong.health.file.gateway.chain;

import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/15 9:18
 */
public interface Chain {
    FileResult proceed(FileRequest fileRequest);
}
