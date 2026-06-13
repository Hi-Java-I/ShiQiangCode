package com.drstrong.health.third.party.invoice.nuonuo.service;

import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;

/**
 * @description 诺诺发票回调
 * @author qiaojie
 **/
public interface INuoNuoInvoiceService {

    NuonuoResponse nuonuoInvoiceCallback (InvoiceCallbackRequest request);

}
