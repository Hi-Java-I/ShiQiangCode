package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.payment.model.request.third.MpPayCallbackRequest;
import com.drstrong.health.payment.model.request.zfb.AliPayCallbackRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @description 中台支付回调解析请求
 * @author zkp
 **/
@Slf4j
@Component("AliPayParse")
public class AliPayParseImpl implements IParseStrategy {

    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if(!Objects.equals(RouteConstant.CALLBACK_TYPE_ALI_PAY, request.getCallbackType())){
            log.error("回调类型错误！RouteCallbackRequest:{}", request);
            return StringUtils.EMPTY;
        }
        AliPayCallbackRequest aliPayCallbackRequest = (AliPayCallbackRequest)request.getRequest();

        return RouteUtil.getMappingKey(RouteConstant.CALLBACK_TYPE_ALI_PAY, aliPayCallbackRequest.getAliPayNotifyRequestBO().getOut_trade_no());
    }

}
