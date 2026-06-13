package com.drstrong.health.order.remote.api.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.ware.model.result.ResultVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author huangpeng
 * @description CmsFinanceQueryRemoteApi
 * @since 2023/12/21
 */
@FeignClient(value = "health-mall-order", path = "/order/cms/finance")
public interface CmsFinanceQueryRemoteApi {

    @ApiOperation("治疗方案订单明细分页")
    @PostMapping("/pageQuery/treatmentPlanDetail")
    com.drstrong.health.product.model.response.result.ResultVO<Page<TreatmentPlanPurchaseDetailVO>> pageQueryTreatmentPlanDetail(@RequestBody TreatmentPlanDetailRequest treatmentPlanDetailRequest);

    @ApiOperation("治疗方案订单明细列表")
    @PostMapping("/query/treatmentPlanDetailList")
    com.drstrong.health.product.model.response.result.ResultVO<List<TreatmentPlanPurchaseDetailVO>> queryTreatmentPlanDetailList(@RequestBody TreatmentPlanDetailRequest treatmentPlanDetailRequest);

    @ApiOperation("协定方订单明细分页")
    @PostMapping("/pageQuery/orderAgreementDetail")
    com.drstrong.health.product.model.response.result.ResultVO<Page<OrderAgreementDetailVO>> pageQueryOrderAgreementDetailVO(@RequestBody OrderAgreementDetailRequest orderAgreementDetailRequest);

    @ApiOperation("协定方订单明细列表")
    @PostMapping("/query/orderAgreementDetailList")
    com.drstrong.health.product.model.response.result.ResultVO<List<OrderAgreementDetailVO>> queryOrderAgreementDetailList(@RequestBody OrderAgreementDetailRequest orderAgreementDetailRequest);

    @ApiOperation("协定方发票分页")
    @PostMapping("/pageQuery/orderAgreementInvoice")
    com.drstrong.health.product.model.response.result.ResultVO<Page<OrderAgreementInvoiceVO>> pageQueryOrderAgreementInvoiceVO(@RequestBody OrderAgreementInvoiceRequest orderAgreementInvoiceRequest);

    @ApiOperation("协定方发票列表")
    @PostMapping("/query/orderAgreementInvoiceList")
    com.drstrong.health.product.model.response.result.ResultVO<List<OrderAgreementInvoiceVO>> queryOrderAgreementInvoiceList(@RequestBody OrderAgreementInvoiceRequest orderAgreementInvoiceRequest);

    @ApiOperation("分页查询订单药品购买明细")
    @PostMapping("/pageQuery/drugDetail")
    ResultVO<Page<OrderDrugPurchaseDetailVO>> pageQueryOrderDrugDetail(@RequestBody OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest);

    @ApiOperation("查询订单药品购买明细列表")
    @PostMapping("/query/drugDetailList")
    ResultVO<List<OrderDrugPurchaseDetailVO>> queryOrderDrugDetailList(@RequestBody OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest);

    @ApiOperation("分页查询订单药品售后明细")
    @PostMapping("/pageQuery/postsaleDetail")
    ResultVO<Page<OrderDrugPostsaleDetailVO>> pageQueryOrderDrugPostsaleDetail(@RequestBody OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest);

    @ApiOperation("查询订单药品售后明细列表")
    @PostMapping("/query/postsaleDetailList")
    ResultVO<List<OrderDrugPostsaleDetailVO>> queryOrderDrugPostsaleDetailList(@RequestBody OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest);

    @ApiOperation("分页查询订单运费收入明细")
    @PostMapping("/pageQuery/freightDetail")
    ResultVO<Page<OrderFreightIncomeDetailVO>> pageQueryOrderFreightIncomeDetail(@RequestBody OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest);

    @ApiOperation("查询订单运费收入明细列表")
    @PostMapping("/query/freightDetailList")
    ResultVO<List<OrderFreightIncomeDetailVO>> queryOrderFreightIncomeDetailList(@RequestBody OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest);

    @ApiOperation("分页查询订单运费售后明细")
    @PostMapping("/pageQuery/freightPostsaleDetail")
    ResultVO<Page<OrderFreightPostsaleDetailVO>> pageQueryOrderFreightPostsaleDetail(@RequestBody OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest);

    @ApiOperation("查询订单运费售后明细列表")
    @PostMapping("/query/freightPostsaleDetailList")
    ResultVO<List<OrderFreightPostsaleDetailVO>> queryOrderFreightPostsaleDetail(@RequestBody OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest);

    @ApiOperation("分页查询订单发票明细")
    @PostMapping("/pageQuery/orderInvoiceDetail")
    ResultVO<Page<OrderInvoiceDetailVO>> pageQueryOrderInvoiceDetailVO(@RequestBody OrderInvoiceDetailRequest orderInvoiceDetailRequest);

    @ApiOperation("查询订单发票明细列表")
    @PostMapping("/query/orderInvoiceDetailList")
    ResultVO<List<OrderInvoiceDetailVO>> queryOrderInvoiceDetailVOList(@RequestBody OrderInvoiceDetailRequest orderInvoiceDetailRequest);
}
