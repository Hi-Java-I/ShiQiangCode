package com.drstrong.health.third.party.invoice.nuonuo.service.impl;

import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.third.party.invoice.nuonuo.plus.B2cRemotePlusService;
import com.drstrong.health.third.party.invoice.nuonuo.service.INuoNuoInvoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description 诺诺发票回调
 * @author qiaojie
 **/
@Slf4j
@Service
public class NuoNuoInvoiceServiceImpl implements INuoNuoInvoiceService {

    @Autowired
    B2cRemotePlusService b2cRemotePlusService;

    @Override
    public NuonuoResponse nuonuoInvoiceCallback(InvoiceCallbackRequest request) {
        return b2cRemotePlusService.nuonuoInvoiceCallback(request);
    }
}
