package com.drstrong.health.file.gateway.service;

import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 21:18
 */
public interface AuthCheckChainService {
    FileResult proceed(FileRequest fileRequest);
}
