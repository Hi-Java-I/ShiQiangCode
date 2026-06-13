package com.drstrong.health.order.controller.callback;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.order.service.IOrderInvoiceService;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


@Slf4j
@RestController
@RequestMapping("inner/order")
public class OrderCallbackController {

    @Resource
    private IOrderInvoiceService orderInvoiceService;

    /**
     * 每刻回调结果通知
     */
    @PostMapping("/invoice/maycur/receive/route")
    public Result<MaycurCallbackResponse> updateNewChineseOrderDelivery(@RequestBody RouteCallbackRequest routeCallbackRequest) {
        log.info("routeCallbackRequest:{}", JSONObject.toJSONString(routeCallbackRequest));
        MaycurInvoiceCallBackRequest request = new ObjectMapper().convertValue(routeCallbackRequest.getRequest(), MaycurInvoiceCallBackRequest.class);
        return Result.success(orderInvoiceService.maycurInvoiceCallback(request));
    }
}
