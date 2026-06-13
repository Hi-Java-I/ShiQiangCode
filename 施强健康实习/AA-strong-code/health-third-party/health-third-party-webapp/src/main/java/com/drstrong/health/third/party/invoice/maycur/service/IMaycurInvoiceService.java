package com.drstrong.health.third.party.invoice.maycur.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.response.TokenCache;

import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/06 21:13
 */
public interface IMaycurInvoiceService {

    /**
     * 获取缓存token
     *
     * @return
     */
    TokenCache getTokenCache();

    /**
     * 刷新token
     *
     * @return
     */
    TokenCache refreshTokenCache();

    /**
     * 批量导入更新发票申请单
     */
    Result<Void> importOrUpdateInvoiceApply(List<InvoicingRequest> invoicingRequests);


    /**
     * 开票结果回调通知
     *
     * @param request
     * @return
     */
    MaycurCallbackResponse invoiceCallBackResult(MaycurInvoiceCallBackRequest request);
}
