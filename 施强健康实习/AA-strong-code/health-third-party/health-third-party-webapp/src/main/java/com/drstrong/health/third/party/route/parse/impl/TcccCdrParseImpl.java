package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import com.drstrong.health.third.party.tccc.request.TcccCallBackRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * @description 中台支付回调解析请求
 * @author zkp
 **/
@Slf4j
@Component("TcccCdrParse")
public class TcccCdrParseImpl implements IParseStrategy {

    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if(!Objects.equals(RouteConstant.CALLBACK_TYPE_TCCC_CDR, request.getCallbackType())){
            log.error("回调类型错误！RouteCallbackRequest:{}", request);
            return StringUtils.EMPTY;
        }
        TcccCallBackRequest tcccCallBackRequest = (TcccCallBackRequest)request.getRequest();
        Map<String, Object> params = tcccCallBackRequest.getParams();
        String cdrId = params.getOrDefault("Uui", "").toString();
        return RouteUtil.getMappingKey(RouteConstant.CALLBACK_TYPE_TCCC_CDR,  cdrId);
    }

}
