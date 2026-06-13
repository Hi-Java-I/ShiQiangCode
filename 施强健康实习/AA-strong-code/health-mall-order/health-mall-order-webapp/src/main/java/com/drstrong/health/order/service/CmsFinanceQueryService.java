package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.model.request.OrderAgreementDetailRequest;
import com.drstrong.health.order.model.request.OrderAgreementInvoiceRequest;
import com.drstrong.health.order.model.vo.OrderAgreementDetailVO;
import com.drstrong.health.order.model.vo.OrderAgreementInvoiceVO;

import java.util.List;

/**
 * @author huangpeng
 * @description CmsFinanceQueryService
 * @since 2023/12/15
 */

public interface CmsFinanceQueryService {

    Page<OrderAgreementDetailVO> pageQueryOrderAgreementDetailVO(OrderAgreementDetailRequest orderAgreementDetailRequest);

    List<OrderAgreementDetailVO> queryOrderAgreementDetailList(OrderAgreementDetailRequest orderAgreementDetailRequest);

    Page<OrderAgreementInvoiceVO> pageQueryOrderAgreementInvoiceVO(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest);

    List<OrderAgreementInvoiceVO> queryOrderAgreementInvoiceList(OrderAgreementInvoiceRequest orderAgreementInvoiceRequest);

    Page<OrderDrugPurchaseDetailVO> pageQueryOrderDrugPurchaseDetail(OrderDrugPurchaseDetailRequest orderDrugDetailRequest);

    List<OrderDrugPurchaseDetailVO> queryOrderDrugPurchaseDetailList(OrderDrugPurchaseDetailRequest orderDrugDetailRequest);

    Page<OrderDrugPostsaleDetailVO> pageQueryOrderDrugPostsaleDetail(OrderDrugPostsaleDetailRequest orderDrugDetailRequest);

    List<OrderDrugPostsaleDetailVO> queryOrderDrugPostsaleDetailList(OrderDrugPostsaleDetailRequest orderDrugDetailRequest);

    Page<OrderFreightIncomeDetailVO> pageQueryOrderFreightIncomeDetail(OrderFreightIncomeDetailRequest freightIncomeDetailRequest);

    List<OrderFreightIncomeDetailVO> queryOrderFreightIncomeDetailList(OrderFreightIncomeDetailRequest freightIncomeDetailRequest);

    Page<OrderFreightPostsaleDetailVO> pageQueryOrderFreightPostsaleDetail(OrderFreightPostsaleDetailRequest freightIncomeDetailRequest);

    List<OrderFreightPostsaleDetailVO> queryOrderFreightPostsaleDetail(OrderFreightPostsaleDetailRequest freightIncomeDetailRequest);

    Page<OrderInvoiceDetailVO> pageQueryOrderInvoiceDetailVO(OrderInvoiceDetailRequest orderInvoiceDetailRequest);

    List<OrderInvoiceDetailVO> queryOrderInvoiceDetailVOList(OrderInvoiceDetailRequest orderInvoiceDetailRequest);

    Page<TreatmentPlanPurchaseDetailVO> pageQueryTreatmentPlanDetail(TreatmentPlanDetailRequest treatmentPlanDetailRequest);

    List<TreatmentPlanPurchaseDetailVO> queryTreatmentPlanDetailList(TreatmentPlanDetailRequest treatmentPlanDetailRequest);
}
