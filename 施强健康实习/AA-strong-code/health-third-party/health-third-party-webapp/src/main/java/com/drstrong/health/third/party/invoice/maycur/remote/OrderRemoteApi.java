package com.drstrong.health.third.party.invoice.maycur.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/09 10:00
 */
@FeignClient(name = ServiceNameConstants.ORDER, url = "${mall.order.gateway.url}", configuration = RouteFeignHeaderConfig.class)
public interface OrderRemoteApi {

    @ApiOperation("开票结果回调通知")
    @Route(callbackType = RouteConstant.MAYCUR_INVOICE_RECEIVE)
    @PostMapping("/inner/order/invoice/maycur/receive/route")
    Result<MaycurCallbackResponse> invoiceResultReceive(@RequestBody RouteCallbackRequest routeCallbackRequest);

}
