package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.financial.FinancialBuyFreightResponse;
import com.drstrong.health.order.model.response.financial.FinancialBuyItemResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

@FeignClient(value = "health-mall-order", path = "/inner/order/operation/order/financial")
public interface Order2CmsFinancialRemoteApi {

    /**
     * 财务管理-中药购买明细-列表
     */
    @ApiOperation("财务管理-中药购买明细-列表")
    @PostMapping("/buy-item/page")
    Result<PageResult<FinancialBuyItemResponse>> buyItemPage(@RequestBody @Valid FinancialRequest request);

    /**
     * 财务管理-中药购买明细-列表
     */
    @ApiOperation("财务管理-中药购买明细-导出数据")
    @PostMapping("/buy-item/data")
    Result<List<FinancialBuyItemResponse>> buyItemList(@RequestBody @Valid FinancialRequest request);

    /**
     * 财务管理-中药购买明细-列表
     */
    @ApiOperation("财务管理-购买运费-列表")
    @PostMapping("/buy-freight/page")
    Result<PageResult<FinancialBuyFreightResponse>> buyFreightPage(@RequestBody @Valid FinancialRequest request);

    /**
     * 财务管理-中药购买明细-列表
     */
    @ApiOperation("财务管理-购买运费-导出数据")
    @PostMapping("/buy-freight/data")
    Result<List<FinancialBuyFreightResponse>> buyFreightList(@RequestBody @Valid FinancialRequest request);
}
