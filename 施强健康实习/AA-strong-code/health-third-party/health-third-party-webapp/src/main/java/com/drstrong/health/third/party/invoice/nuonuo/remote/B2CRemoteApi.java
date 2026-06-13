package com.drstrong.health.third.party.invoice.nuonuo.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.B2C,  url = "${feign.url.b2c}")
public interface B2CRemoteApi {

    @Route(callbackType = RouteConstant.CALLBACK_TYPE_NUONUO_INVOICE)
    @PostMapping("/inner/third-party/mall/invoice/callback")
    Result<NuonuoResponse> nuonuoInvoiceCallback(@RequestBody RouteCallbackRequest request);

}
