package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.third.party.model.his.request.RechargeSettleRequest;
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
@Component("AliHisPayRechargeSettleParse")
public class AliHisPayRechargeSettleParseImpl implements IParseStrategy {

    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if (!Objects.equals(RouteConstant.CALLBACK_TYPE_HIS_PAY_RECHARGESETTLE, request.getCallbackType())) {
            log.error("回调类型错误！RouteCallbackRequest:{}", request);
            return StringUtils.EMPTY;
        }
        RechargeSettleRequest rechargeSettleRequest = (RechargeSettleRequest) request.getRequest();
        return RouteUtil.getMappingKey(RouteConstant.CALLBACK_TYPE_HIS_PAY_RECHARGESETTLE, rechargeSettleRequest.getOrg_trace_no());
    }

}
