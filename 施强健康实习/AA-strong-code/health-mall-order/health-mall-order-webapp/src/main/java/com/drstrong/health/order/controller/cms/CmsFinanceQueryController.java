package com.drstrong.health.order.controller.cms;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.remote.api.order.CmsFinanceQueryRemoteApi;
import com.drstrong.health.order.service.CmsFinanceQueryService;
import com.drstrong.health.ware.model.result.ResultVO;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description Cms端财务管理查询远程接口(供应链四期新增)
 * @since 2023/12/14
 */
@Api(tags = "Cms端财务管理查询远程接口")
@RestController
@RequestMapping("/order/cms/finance")
public class CmsFinanceQueryController implements CmsFinanceQueryRemoteApi {

    @Resource
    private CmsFinanceQueryService cmsFinanceQueryService;

    /**
     * 治疗方案订单明细分页
     *
     * @param treatmentPlanDetailRequest
     * @return
     */
    @Override
    public com.drstrong.health.product.model.response.result.ResultVO<Page<TreatmentPlanPurchaseDetailVO>> pageQueryTreatmentPlanDetail(TreatmentPlanDetailRequest treatmentPlanDetailRequest) {
        return com.drstrong.health.product.model.response.result.ResultVO.success(cmsFinanceQueryService.pageQueryTreatmentPlanDetail(treatmentPlanDetailRequest));
    }

    /**
     * 治疗方案订单明细列表
     *
     * @param treatmentPlanDetailRequest
     * @return
     */
    @Override
    public com.drstrong.health.product.model.response.result.ResultVO<List<TreatmentPlanPurchaseDetailVO>> queryTreatmentPlanDetailList(TreatmentPlanDetailRequest treatmentPlanDetailRequest) {
        return com.drstrong.health.product.model.response.result.ResultVO.success(cmsFinanceQueryService.queryTreatmentPlanDetailList(treatmentPlanDetailRequest));
    }

    /**
     * 协定方订单明细分页
     *
     * @param orderAgreementDetailRequest
     * @return
     */
    @Override
    public com.drstrong.health.product.model.response.result.ResultVO<Page<OrderAgreementDetailVO>> pageQueryOrderAgreementDetailVO(OrderAgreementDetailRequest orderAgreementDetailRequest) {
        return com.drstrong.health.product.model.response.result.ResultVO.success(cmsFinanceQueryService.pageQueryOrderAgreementDetailVO(orderAgreementDetailRequest));
    }

    /**
     * 协定方订单明细列表
     *
     * @param orderAgreementDetailRequest
     * @return
     */
    @Override
    public com.drstrong.health.product.model.response.result.ResultVO<List<OrderAgreementDetailVO>> queryOrderAgreementDetailList(OrderAgreementDetailRequest orderAgreementDetailRequest) {
        return com.drstrong.health.product.model.response.result.ResultVO.success(cmsFinanceQueryService.queryOrderAgreementDetailList(orderAgreementDetailRequest));
    }

    /**
     * 协定方发票分页
     *
     * @param orderAgreementInvoiceRequest
     * @return
     */
    @Override
    public com.drstrong.health.product.model.response.result.ResultVO<Page<OrderAgreementInvoiceVO>> pageQueryOrderAgreementInvoiceVO(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest) {
        return com.drstrong.health.product.model.response.result.ResultVO.success(cmsFinanceQueryService.pageQueryOrderAgreementInvoiceVO(orderAgreementInvoiceRequest));
    }

    /**
     * 协定方发票列表
     *
     * @param orderAgreementInvoiceRequest
     * @return
     */
    @Override
    public com.drstrong.health.product.model.response.result.ResultVO<List<OrderAgreementInvoiceVO>> queryOrderAgreementInvoiceList(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest) {
        return com.drstrong.health.product.model.response.result.ResultVO.success(cmsFinanceQueryService.queryOrderAgreementInvoiceList(orderAgreementInvoiceRequest));
    }

    /**
     * 分页查询订单药品购买明细
     *
     * @param orderDrugPurchaseDetailRequest
     * @return
     */
    @Override
    public ResultVO<Page<OrderDrugPurchaseDetailVO>> pageQueryOrderDrugDetail(@RequestBody OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.pageQueryOrderDrugPurchaseDetail(orderDrugPurchaseDetailRequest));
    }

    /**
     * 查询订单药品购买明细列表
     *
     * @param orderDrugPurchaseDetailRequest
     * @return
     */
    @Override
    public ResultVO<List<OrderDrugPurchaseDetailVO>> queryOrderDrugDetailList(@RequestBody OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.queryOrderDrugPurchaseDetailList(orderDrugPurchaseDetailRequest));
    }

    /**
     * 分页查询订单药品售后明细
     *
     * @param orderDrugPostsaleDetailRequest
     * @return
     */
    @Override
    public ResultVO<Page<OrderDrugPostsaleDetailVO>> pageQueryOrderDrugPostsaleDetail(@RequestBody OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.pageQueryOrderDrugPostsaleDetail(orderDrugPostsaleDetailRequest));
    }

    /**
     * 查询订单药品售后明细列表
     *
     * @param orderDrugPostsaleDetailRequest
     * @return
     */
    @Override
    public ResultVO<List<OrderDrugPostsaleDetailVO>> queryOrderDrugPostsaleDetailList(@RequestBody OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.queryOrderDrugPostsaleDetailList(orderDrugPostsaleDetailRequest));
    }

    /**
     * 分页查询订单运费收入明细
     *
     * @param orderFreightIncomeDetailRequest
     * @return
     */
    @Override
    public ResultVO<Page<OrderFreightIncomeDetailVO>> pageQueryOrderFreightIncomeDetail(@RequestBody OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.pageQueryOrderFreightIncomeDetail(orderFreightIncomeDetailRequest));
    }

    /**
     * 查询订单运费收入明细列表
     *
     * @param orderFreightIncomeDetailRequest
     * @return
     */
    @Override
    public ResultVO<List<OrderFreightIncomeDetailVO>> queryOrderFreightIncomeDetailList(@RequestBody OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.queryOrderFreightIncomeDetailList(orderFreightIncomeDetailRequest));
    }

    /**
     * 分页查询订单运费售后明细
     *
     * @param orderFreightPostsaleDetailRequest
     * @return
     */
    @Override
    public ResultVO<Page<OrderFreightPostsaleDetailVO>> pageQueryOrderFreightPostsaleDetail(@RequestBody OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.pageQueryOrderFreightPostsaleDetail(orderFreightPostsaleDetailRequest));
    }

    /**
     * 查询订单运费售后明细列表
     *
     * @param orderFreightPostsaleDetailRequest
     * @return
     */
    @Override
    public ResultVO<List<OrderFreightPostsaleDetailVO>> queryOrderFreightPostsaleDetail(@RequestBody OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.queryOrderFreightPostsaleDetail(orderFreightPostsaleDetailRequest));
    }

    /**
     * 分页查询订单发票明细
     *
     * @param orderInvoiceDetailRequest
     * @return
     */
    @Override
    public ResultVO<Page<OrderInvoiceDetailVO>> pageQueryOrderInvoiceDetailVO(@RequestBody OrderInvoiceDetailRequest orderInvoiceDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.pageQueryOrderInvoiceDetailVO(orderInvoiceDetailRequest));
    }

    /**
     * 查询订单发票明细列表
     *
     * @param orderInvoiceDetailRequest
     * @return
     */
    @Override
    public ResultVO<List<OrderInvoiceDetailVO>> queryOrderInvoiceDetailVOList(OrderInvoiceDetailRequest orderInvoiceDetailRequest) {
        return ResultVO.success(cmsFinanceQueryService.queryOrderInvoiceDetailVOList(orderInvoiceDetailRequest));
    }

}
