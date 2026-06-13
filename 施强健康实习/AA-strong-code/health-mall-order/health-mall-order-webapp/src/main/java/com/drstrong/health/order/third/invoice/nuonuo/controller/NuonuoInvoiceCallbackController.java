package com.drstrong.health.order.third.invoice.nuonuo.controller;

import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.service.IOrderInvoiceService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/invoice/nuonuo/callback")
@Api(tags = "诺诺发票回调处理接口")
public class NuonuoInvoiceCallbackController {

    private static final String RESPONSE_SUCCESS_CODE = "0000";
    private static final String RESPONSE_SUCCESS_MSG = "同步成功";

    private static final String RESPONSE_FAIL_CODE = "9999";
    private static final String RESPONSE_FAIL_MSG = "异常信息";

//    @Autowired
//    private IOrderInvoiceService orderInvoiceService;
//
//    @Deprecated
//    @PostMapping(value = "/scan")
//    public NuonuoResponse invoiceScanCallback(@RequestParam(value = "operater", required = false) String operater,
//                                              @RequestParam(value = "content", required = false) String content,
//                                              @RequestParam(value = "isSuccess", required = false) Boolean isSuccess,
//                                              @RequestParam(value = "orderno", required = false) String orderno) {
//        log.info("诺诺开票回调开始 operater={}, content={}, orderno={}, isSuccess={}", operater, content, orderno, isSuccess);
//        if (isInvoiceApply(operater)) {
//            return invoiceApplyHandler(isSuccess, orderno);
//        } else if (isCallback(operater)) {
//            orderInvoiceService.invoiceScanCallback(content);
//        }
//        return new NuonuoResponse().setStatus(RESPONSE_SUCCESS_CODE).setMsg(RESPONSE_SUCCESS_MSG);
//    }
//
//    @Deprecated
//    @RequestMapping(value = "/allScan", method = {RequestMethod.GET, RequestMethod.POST})
//    public NuonuoResponse allInvoiceSaleCallback(@RequestParam(value = "operater", required = false) String operater,
//                                                 @RequestParam(value = "content", required = false) String content,
//                                                 @RequestParam(value = "isSuccess", required = false) Boolean isSuccess,
//                                                 @RequestParam(value = "orderno", required = false) String orderno) {
////        log.info("诺诺开票回调开始 operater={}, content={}, orderno={}, isSuccess={}", operater, content, orderno, isSuccess);
////        if (isInvoiceApply(operater)) {
////            log.info("invoiceApplyHandler callback, orderno : {}", orderno);
////            return invoiceApplyHandler(isSuccess, orderno);
////        } else if (isCallback(operater)) {
////            log.info("allInvoiceSaleCallback callback, content : {}", content);
////            orderInvoiceService.allInvoiceSaleCallback(content);
////        }
////        return new NuonuoResponse().setStatus(RESPONSE_SUCCESS_CODE).setMsg(RESPONSE_SUCCESS_MSG);
//        log.info("回调废弃");
//        return null;
//    }
//
//    private boolean isInvoiceApply(String operater){
//        final String invoiceApply = "invoiceApply";
//        if (invoiceApply.equals(operater)) {
//            return true;
//        }
//        return false;
//    }
//
//    private boolean isCallback(String operater){
//        final String callback = "callback";
//        if (callback.equals(operater)) {
//            return true;
//        }
//        return false;
//    }
//
//    private NuonuoResponse invoiceApplyHandler(final Boolean isSuccess, final String orderNo){
//        if (Boolean.TRUE.equals(isSuccess)) {
//            orderInvoiceService.invoiceScanInvoiceApply(orderNo);
//            log.info("invoiceApplyHandler success, orderno : {}", orderNo);
//            return new NuonuoResponse().setStatus(RESPONSE_SUCCESS_CODE).setMsg(RESPONSE_SUCCESS_MSG);
//        } else {
//            log.error("invoiceApplyHandler 开票申请回传返回处理失败，orderno : {}, isSuccess : {}", orderNo, isSuccess);
//            return new NuonuoResponse().setStatus(RESPONSE_FAIL_CODE).setMsg(RESPONSE_FAIL_MSG);
//        }
//    }
}

