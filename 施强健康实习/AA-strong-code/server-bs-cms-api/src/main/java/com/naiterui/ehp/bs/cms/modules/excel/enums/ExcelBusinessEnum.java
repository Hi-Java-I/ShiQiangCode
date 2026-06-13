package com.naiterui.ehp.bs.cms.modules.excel.enums;

import com.drstrong.health.common.request.combination.QueryCombinationPrescriptionRequest;
import com.drstrong.health.common.vo.combination.CombinationPrescriptionInfoVO;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.postsale.model.request.CMSPostsaleRequest;
import com.drstrong.health.postsale.model.response.CMSExportPostsaleInfoVO;
import com.naiterui.ehp.bs.cms.modules.excel.service.ExportStrategy;
import com.naiterui.ehp.bs.cms.modules.excel.service.impl.strategy.*;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.CMSPostsaleInfoExcel;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.CmsOrderInfoExcel;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;

/**
 * @author liuyi
 */

public enum ExcelBusinessEnum {
    //财务管理-商品购买明细
    FINANCE_ORDER_DRUG_DETAIL(1, "商品购买明细", OrderDrugPurchaseDetailRequest.class, OrderDrugPurchaseDetailVO.class, OrderDrugPurchaseDetailExcelVO.class, OrderDrugDetailStrategy.class),
    //财务管理-商品退款明细
    FINANCE_ORDER_DRUG_POSTSALE_DETAIL(2, "商品退款明细", OrderDrugPostsaleDetailRequest.class, OrderDrugPostsaleDetailVO.class, OrderDrugPostsaleDetailExcelVO.class, OrderDrugPostsaleDetailStrategy.class),
    //财务管理-运费收入明细
    FINANCE_ORDER_FREIGHT_INCOME_DETAIL(3, "运费收入明细", OrderFreightIncomeDetailRequest.class, OrderFreightIncomeDetailVO.class, OrderFreightIncomeDetailExcelVO.class, OrderFreightIncomeStrategy.class),
    //财务管理-运费退款明细
    FINANCE_ORDER_FREIGHT_POSTSALE_DETAIL(4, "运费退款明细", OrderFreightPostsaleDetailRequest.class, OrderFreightPostsaleDetailVO.class, OrderFreightPostsaleDetailExcelVO.class, OrderFreightPostsaleDetailStrategy.class),
    //财务管理-协定方明细
    FINANCE_ORDER_AGREEMENT_DETAIL(5, "协定方明细", OrderAgreementDetailRequest.class, OrderAgreementDetailVO.class, OrderAgreementDetailExcelVO.class, OrderAgreementDetailStrategy.class),
    //财务管理-协定方发票
    FINANCE_ORDER_AGREEMENT_INVOICE_DETAIL(6, "协定方发票", OrderAgreementInvoiceRequest.class, OrderAgreementInvoiceVO.class, OrderAgreementInvoiceExcelVO.class, OrderAgreementInvoiceStrategy.class),
    //财务管理-发票列表明细
    FINANCE_ORDER_INVOICE_DETAIL(7, "发票列表明细", OrderInvoiceDetailRequest.class, OrderInvoiceDetailVO.class, OrderInvoiceDetailExcelVO.class, OrderInvoiceDetailStrategy.class),
    //订单管理-销售订单
    ORDER_DETAIL(8, "销售订单", CmsOrderRequest.class, CmsOrderInfoVO.class, CmsOrderInfoExcel.class, OrderStrategy.class),
    //订单管理-售后订单
    ORDER_POSTSALE_DETAIL(9, "售后订单", CMSPostsaleRequest.class, CMSExportPostsaleInfoVO.class, CMSPostsaleInfoExcel.class, OrderPostsaleStrategy.class),
    //处方管理—推荐方库(动态表单，没有固定的导出类型VO)
    PRESCRIPTION_COMBINATION_DETAIL(10, "推荐方库", QueryCombinationPrescriptionRequest.class, CombinationPrescriptionInfoVO.class, null, CombinationPrescriptionStrategy.class),
    //财务管理-治疗方案明细
    FINANCE_ORDER_TREATMENT_PLAN_PURCHASE_DETAIL(11, "治疗方案明细", TreatmentPlanDetailRequest.class, TreatmentPlanPurchaseDetailVO.class, TreatmentPlanDetailExcelVO.class, OrderTreatmentPlanDetailStrategy.class);
    private final Integer businessType;

    private final String businessName;

    private final Class<?> queryParamClass;

    private final Class<?> queryResultClass;

    private final Class<?> exportParamClass;

    private final Class<? extends ExportStrategy> strategyClass;

    ExcelBusinessEnum(Integer businessType, String businessName, Class<?> queryParamClass, Class<?> queryResultClass, Class<?> exportParamClass, Class<? extends ExportStrategy> strategyClass) {
        this.businessType = businessType;
        this.businessName = businessName;
        this.queryParamClass = queryParamClass;
        this.queryResultClass = queryResultClass;
        this.exportParamClass = exportParamClass;
        this.strategyClass = strategyClass;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public String getBusinessName() {
        return businessName;
    }

    public Class<?> getQueryParamClass() {
        return queryParamClass;
    }

    public Class<?> getQueryResultClass() {
        return queryResultClass;
    }

    public Class<?> getExportParamClass() {
        return exportParamClass;
    }

    public Class<? extends ExportStrategy> getStrategyClass() {
        return strategyClass;
    }

    /**
     * 根据业务类型获取业务名称
     *
     * @param businessType
     * @return
     */
    public static String getBusinessNameByType(Integer businessType) {
        for (ExcelBusinessEnum value : ExcelBusinessEnum.values()) {
            if (value.getBusinessType().equals(businessType)) {
                return value.getBusinessName();
            }
        }
        return null;
    }

    /**
     * 根据业务类型获取策略类
     *
     * @param businessType
     * @return
     */
    public static Class<? extends ExportStrategy> getStrategyClassByType(Integer businessType) {
        for (ExcelBusinessEnum value : ExcelBusinessEnum.values()) {
            if (value.getBusinessType().equals(businessType)) {
                return value.getStrategyClass();
            }
        }
        return null;
    }
}
