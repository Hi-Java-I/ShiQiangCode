package com.drstrong.health.third.party.remote.api.invoice.maycur;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.third.party.model.invoice.maycur.request.InvoicingRequest;
import com.drstrong.health.third.party.model.invoice.maycur.response.TokenCache;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2023/9/8
 */
@Api(tags = "每刻三方调用API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/invoice/maycur")
public interface MaycurRemoteApi {

    @ApiOperation(value = "获取token", notes = "获取token", httpMethod = "GET")
    @GetMapping("/getToken")
    Result<TokenCache> getToken();

    @ApiOperation(value = "刷新token", notes = "获取token", httpMethod = "GET")
    @GetMapping("/refreshTokenCache")
    Result<TokenCache> refreshTokenCache();

    @ApiOperation(value = "开票申请单导入和更新", notes = "开票申请单导入和更新", httpMethod = "POST")
    @PostMapping("/importOrUpdateInvoiceApply/batch")
    Result<Void> importOrUpdateInvoiceApply(@RequestBody @Validated List<InvoicingRequest> requestList);

    @ApiOperation(value = "系统执行回调API", notes = "系统执行回调API", httpMethod = "POST")
    @PostMapping("/callback")
    Result<MaycurCallbackResponse> callback(@RequestBody MaycurInvoiceCallBackRequest request);
}
