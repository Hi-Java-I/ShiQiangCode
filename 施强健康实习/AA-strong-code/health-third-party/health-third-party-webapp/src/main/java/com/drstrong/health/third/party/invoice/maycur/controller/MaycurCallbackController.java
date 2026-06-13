package com.drstrong.health.third.party.invoice.maycur.controller;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.third.party.invoice.maycur.service.IMaycurInvoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/9/07 17:37
 */
@RestController
@RequestMapping("/callback/maycur")
@Slf4j
@Valid
public class MaycurCallbackController {

    @Autowired
    private IMaycurInvoiceService maycurInvoiceService;

    @PostMapping("/invoice")
    public MaycurCallbackResponse callback(@RequestBody MaycurInvoiceCallBackRequest request) {
        log.info("maycur callback, params={}", JSONObject.toJSONString(request));
        return maycurInvoiceService.invoiceCallBackResult(request);
    }
}
