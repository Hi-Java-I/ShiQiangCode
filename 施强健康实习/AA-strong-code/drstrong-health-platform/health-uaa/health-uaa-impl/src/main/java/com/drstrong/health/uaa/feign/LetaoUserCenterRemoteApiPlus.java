package com.drstrong.health.uaa.feign;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.response.LetaoUserInfoResponse;
import com.drstrong.health.third.party.remote.api.letao.LetaoUserCenterRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/20 11:29
 */
@Service
@Slf4j
public class LetaoUserCenterRemoteApiPlus {
    @Resource
    private LetaoUserCenterRemoteApi letaoUserCenterRemoteApi;

    public LetaoUserInfoResponse getUserIdByToken(String token) {
        try {
            Result<LetaoUserInfoResponse> result = letaoUserCenterRemoteApi.getUserIdByToken(token);
            if (!result.isSuccess()) {
                log.error("[三方服务调用异常:getUserIdByToken] token:{}, message:{}", token, result.getMsg());
                throw new BusinessException(ResultStatus.SESSION_INVALID);
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[三方服务调用异常:getUserIdByToken]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
