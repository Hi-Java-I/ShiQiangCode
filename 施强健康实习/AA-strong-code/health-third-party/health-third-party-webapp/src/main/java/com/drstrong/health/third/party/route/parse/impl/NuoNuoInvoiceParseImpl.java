package com.drstrong.health.third.party.route.parse.impl;

import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.IParseStrategy;
import com.drstrong.health.third.party.route.util.RouteUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @description 发票回调解析请求
 * @author qiaojie
 **/
@Slf4j
@Component("NuoNuoInvoiceParse")
public class NuoNuoInvoiceParseImpl implements IParseStrategy {

    @Override
    public String parseRequest(RouteCallbackRequest request) {
        if(!Objects.equals(RouteConstant.CALLBACK_TYPE_NUONUO_INVOICE, request.getCallbackType())){
            log.error("回调类型错误！");
            return StringUtils.EMPTY;
        }
        InvoiceCallbackRequest invoiceCallbackRequest = (InvoiceCallbackRequest)request.getRequest();
        return RouteUtil.getMappingKey(RouteConstant.CALLBACK_TYPE_NUONUO_INVOICE, invoiceCallbackRequest.getOrderno());
    }

}
