package com.drstrong.health.third.party.esign.asign.remote.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.esign.asign.remote.UserRemoteApi;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/17 17:19
 */
@Service
@Slf4j
public class UserRemotePlusService {
    @Resource
    private UserRemoteApi userRemoteApi;

    public Result<String> asignContractReceive(AsignContractReceiveRequest asignContractReceiveRequest) {
        log.info("invoke UserRemotePlusService.asignContractReceive() request:{}", asignContractReceiveRequest);
        Result<String> result;
        try {
            RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
            routeCallbackRequest.setRequest(asignContractReceiveRequest);
            routeCallbackRequest.setCallbackType(RouteConstant.ASIGN_CONTRACT_RECEIVE);
            result = userRemoteApi.asignContractReceive(routeCallbackRequest);
        } catch (Exception e){
            log.error("invoke UserRemotePlusService.asignContractReceive() an error occurred!", e);
            throw new BusinessException("系统异常");
        }
        return result;
    }
}
