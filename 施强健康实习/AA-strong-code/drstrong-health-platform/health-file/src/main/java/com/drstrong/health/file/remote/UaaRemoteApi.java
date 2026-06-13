package com.drstrong.health.file.remote;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.api.SessionFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/5/14 16:56
 */
@Service
@Slf4j
public class UaaRemoteApi {
    @Resource
    private SessionFacade sessionFacade;

    public boolean checkLogin(String token) {
        Result<Void> result = sessionFacade.checkLogin(token);
        return null != result && result.isSuccess();
    }
}
