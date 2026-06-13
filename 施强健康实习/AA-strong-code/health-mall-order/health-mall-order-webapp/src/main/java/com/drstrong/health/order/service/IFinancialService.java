package com.drstrong.health.order.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.order.model.request.financial.FinancialRequest;
import com.drstrong.health.order.model.response.financial.FinancialBuyFreightResponse;
import com.drstrong.health.order.model.response.financial.FinancialBuyItemResponse;

import java.util.List;

public interface IFinancialService {
    /**【财务报表】-【购买明细】-【分页搜索】*/
    PageResult<FinancialBuyItemResponse> buyItemPage(FinancialRequest request);

    /**【财务报表】-【购买明细】-【导出数据】*/
    List<FinancialBuyItemResponse> buyItemList(FinancialRequest request);

    /**【财务报表】-【购买运费】-【分页搜索】*/
    PageResult<FinancialBuyFreightResponse> buyFreightPage(FinancialRequest request);

    /**【财务报表】-【购买运费】-【导出数据】*/
    List<FinancialBuyFreightResponse> buyFreightList(FinancialRequest request);
}
