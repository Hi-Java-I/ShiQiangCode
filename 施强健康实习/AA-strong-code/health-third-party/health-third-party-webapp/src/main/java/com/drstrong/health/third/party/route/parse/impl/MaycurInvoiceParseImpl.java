package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author zzw
 * @description maycur发票回调解析请求
 **/
@Slf4j
@Component("MaycurInvoiceReceiveParse")
public class MaycurInvoiceParseImpl implements IParseStrategy {

    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if (!Objects.equals(RouteConstant.MAYCUR_INVOICE_RECEIVE, request.getCallbackType())) {
            log.error("回调类型错误！");
            return StringUtils.EMPTY;
        }
        MaycurInvoiceCallBackRequest maycurInvoiceCallBackRequest = (MaycurInvoiceCallBackRequest) request.getRequest();
        try {
            String businessId = maycurInvoiceCallBackRequest.getCalloutParams().getBizData().getDocumentCorrelates().get(0).getBizCode();
            return RouteUtil.getMappingKey(RouteConstant.MAYCUR_INVOICE_RECEIVE, businessId);
        } catch (Exception e) {
            log.error("每刻回调参数异常,msg:{}", e.getMessage());
            return StringUtils.EMPTY;
        }
    }
}
