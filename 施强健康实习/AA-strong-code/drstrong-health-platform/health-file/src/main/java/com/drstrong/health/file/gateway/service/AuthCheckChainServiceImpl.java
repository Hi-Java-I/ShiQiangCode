package com.drstrong.health.file.gateway.service;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.file.gateway.chain.Chain;
import com.drstrong.health.file.gateway.chain.DynamicChainRouter;
import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 21:18
 */
@Service
public class AuthCheckChainServiceImpl implements AuthCheckChainService {

    @Autowired
    private DynamicChainRouter dynamicChainRouter;

    @Override
    public FileResult proceed(FileRequest fileRequest) {
        try {
            Chain chain = dynamicChainRouter.getMatchedChain(fileRequest.getFilePath());
            if (null != chain) {
                return chain.proceed(fileRequest);
            } else {
                return FileResult.ok();
            }
        } catch (BusinessException e) {
            return FileResult.fail(e.getMessage());
        }
    }
}
