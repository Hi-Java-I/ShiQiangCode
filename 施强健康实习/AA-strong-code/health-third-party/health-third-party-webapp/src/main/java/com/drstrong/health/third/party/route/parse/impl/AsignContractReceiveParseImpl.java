package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import com.drstrong.health.user.dto.request.contract.AsignContractReceiveRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 爱签回调解析器
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/17 16:42
 */
@Slf4j
@Component("AsignContractReceiveParse")
public class AsignContractReceiveParseImpl implements IParseStrategy {
    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if(!Objects.equals(RouteConstant.ASIGN_CONTRACT_RECEIVE, request.getCallbackType())){
            log.error("回调类型错误！AsignContractReceiveParse:{}", request);
            return StringUtils.EMPTY;
        }
        AsignContractReceiveRequest asignContractReceiveRequest = (AsignContractReceiveRequest)request.getRequest();
        return RouteUtil.getMappingKey(RouteConstant.ASIGN_CONTRACT_RECEIVE, asignContractReceiveRequest.getContractNo());
    }
}
