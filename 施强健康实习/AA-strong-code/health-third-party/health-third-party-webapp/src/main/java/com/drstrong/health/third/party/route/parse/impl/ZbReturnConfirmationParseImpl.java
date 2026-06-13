package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.third.party.model.deposit.ZbFeedBackDetailVo;
import com.drstrong.health.third.party.model.deposit.ZbReturnConfirmation;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 中宝退货明细 回调解析
 *
 * @author liuqiuyi
 * @date 2023/4/28 10:15
 */
@Slf4j
@Component("ZbReturnConfirmationParse")
public class ZbReturnConfirmationParseImpl implements IParseStrategy {

    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if (!Objects.equals(RouteConstant.CALLBACK_TYPE_CANCEL_ORDER_DETAIL, request.getCallbackType())) {
            log.error("回调类型错误！RouteCallbackRequest:{}", request);
            return StringUtils.EMPTY;
        }
        ZbReturnConfirmation<List<ZbFeedBackDetailVo>> confirmationInfo = (ZbReturnConfirmation) request.getRequest();
        return RouteUtil.getMappingKey(RouteConstant.CALLBACK_TYPE_CANCEL_ORDER_DETAIL, confirmationInfo.toString());
    }
}
