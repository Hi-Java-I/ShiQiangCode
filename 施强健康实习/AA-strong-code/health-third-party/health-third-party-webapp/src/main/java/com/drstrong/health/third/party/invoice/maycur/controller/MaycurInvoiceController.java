package com.drstrong.health.third.party.invoice.maycur.controller;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.third.party.invoice.maycur.service.IMaycurInvoiceService;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.response.TokenCache;
import com.drstrong.health.third.party.remote.api.invoice.maycur.MaycurRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author zhagnzhenwu@cnstrong.cn
 * @data 2023/09/07 11:28
 */
@RestController
@RequestMapping("/inner/invoice/maycur")
@Slf4j
public class MaycurInvoiceController implements MaycurRemoteApi {

    @Resource
    private IMaycurInvoiceService maycurInvoiceService;

    @Override
    public Result<TokenCache> getToken() {
        return Result.success(maycurInvoiceService.getTokenCache());
    }

    @Override
    public Result<TokenCache> refreshTokenCache() {
        return Result.success(maycurInvoiceService.refreshTokenCache());
    }

    @Override
    public Result<Void> importOrUpdateInvoiceApply(List<InvoicingRequest> requestList) {
        return maycurInvoiceService.importOrUpdateInvoiceApply(requestList);
    }

    @Override
    public Result<MaycurCallbackResponse> callback(MaycurInvoiceCallBackRequest request) {
        log.info("系统定时任务替补maycur回调");
        return Result.success(maycurInvoiceService.invoiceCallBackResult(request));
    }
}
