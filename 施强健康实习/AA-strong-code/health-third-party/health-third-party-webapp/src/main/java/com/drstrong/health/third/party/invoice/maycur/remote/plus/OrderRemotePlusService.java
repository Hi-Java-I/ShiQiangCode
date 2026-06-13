package com.drstrong.health.third.party.invoice.maycur.remote.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.third.party.invoice.maycur.remote.OrderRemoteApi;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/09 10:19
 */
@Service
@Slf4j
public class OrderRemotePlusService {
    @Resource
    private OrderRemoteApi orderRemoteApi;

    public Result<MaycurCallbackResponse> maycurInvoiceReceive(MaycurInvoiceCallBackRequest request) {
        log.info("invoke OrderRemotePlusService.maycurInvoiceReceive() request:{}", JSONUtil.toJsonStr(request));
        Result<MaycurCallbackResponse> result;
        try {
            RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
            routeCallbackRequest.setRequest(request);
            routeCallbackRequest.setCallbackType(RouteConstant.MAYCUR_INVOICE_RECEIVE);
            result = orderRemoteApi.invoiceResultReceive(routeCallbackRequest);
            log.info("invoke OrderRemotePlusService.maycurInvoiceReceive() response:{}", JSONUtil.toJsonStr(result));
        } catch (Exception e){
            log.error("invoke OrderRemotePlusService.maycurInvoiceReceive() an error occurred!", e);
            throw new BusinessException("系统异常");
        }
        return result;
    }
}
