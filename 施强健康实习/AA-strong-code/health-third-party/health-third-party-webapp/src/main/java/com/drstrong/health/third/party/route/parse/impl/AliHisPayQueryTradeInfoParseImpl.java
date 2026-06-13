package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.payment.model.request.inner.QueryTradeInfoRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 支付宝移动医保支付 HIS 回调解析
 *
 * @author liuqiuyi
 * @date 2023/4/28 10:15
 */
@Slf4j
@Component("AliHisPayQueryTradeInfoParse")
public class AliHisPayQueryTradeInfoParseImpl implements IParseStrategy {

    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if (!Objects.equals(RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_TRADE_INFO, request.getCallbackType())) {
            log.error("回调类型错误！RouteCallbackRequest:{}", request);
            return StringUtils.EMPTY;
        }
        QueryTradeInfoRequest queryTradeInfoRequest = (QueryTradeInfoRequest) request.getRequest();
        return RouteUtil.getMappingKey(RouteConstant.CALLBACK_TYPE_HIS_PAY_QUERY_TRADE_INFO, queryTradeInfoRequest.getUcUserId().toString());
    }
}
