package com.drstrong.health.third.party.invoice.nuonuo.controller;

import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.third.party.invoice.nuonuo.service.INuoNuoInvoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description 回调路由常量类
 * @author qiaojie
 **/
@RestController
@RequestMapping("/callback/invoice")
@Slf4j
public class NuoNuoCallbackController {

    @Autowired
    INuoNuoInvoiceService invoiceService;

    @RequestMapping(value = "/scan", method = {RequestMethod.GET, RequestMethod.POST})
    public NuonuoResponse invoiceScanCallback(@RequestParam(value = "operater", required = false) String operater,
                                              @RequestParam(value = "content", required = false) String content,
                                              @RequestParam(value = "isSuccess", required = false) Boolean isSuccess,
                                              @RequestParam(value = "orderno", required = false) String orderno) {
        log.info("health-third-party invoiceScanCallback start");
        InvoiceCallbackRequest request = new InvoiceCallbackRequest();
        request.setContent(content);
        request.setIsSuccess(isSuccess);
        request.setOperater(operater);
        request.setOrderno(orderno);
        return invoiceService.nuonuoInvoiceCallback(request);
    }


}
