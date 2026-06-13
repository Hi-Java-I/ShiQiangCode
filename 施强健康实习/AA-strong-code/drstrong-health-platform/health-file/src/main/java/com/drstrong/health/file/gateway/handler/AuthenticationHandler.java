package com.drstrong.health.file.gateway.handler;

import com.drstrong.health.file.gateway.model.FileRequest;
import com.drstrong.health.file.gateway.model.FileResult;
import com.drstrong.health.file.remote.UaaRemoteApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/12 20:52
 */
@Component("authenticationHandler")
public class AuthenticationHandler extends AbstractFileHandler {

    @Autowired
    private UaaRemoteApi uaaRemoteApi;

    @Override
    protected FileResult doHandle(FileRequest request) {
        return uaaRemoteApi.checkLogin(request.getToken()) ?
                FileResult.ok() : FileResult.fail("认证失败");
    }
}
