package com.naiterui.ehp.bs.doctor.service.search;

import com.drstrong.health.product.model.dto.product.CallWordVO;
import com.drstrong.health.product.model.dto.product.ProductListInfoVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.doctor.reponse.SimpleCallWordResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.IntentionalDrugSearchResponse;
import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimpleAggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;
import com.naiterui.ehp.bs.doctor.request.pharmacy.IntentionalDrugSearchRequest;
import com.naiterui.ehp.bs.doctor.vo.param.SimpleProductSearchParam;
import com.naiterui.ehp.bs.doctor.vo.param.ProductSearchParam;

import java.util.List;

public interface AggregateSearchService {

    List<AggregateSearchResponse> aggSearch(AggregateSearchRequest aggregateSearchRequest);

    List<SimpleAggregateSearchResponse> simpleSearch(SimpleProductSearchParam simpleProductSearchParam);

    List<CallWordVO> getCallWordList(ProductSearchParam productSearch);

    List<SimpleCallWordResponse> getSimpleCallWordList(SimpleProductSearchParam productSearch);

    PageVO<ProductListInfoVO> addDrugSearch(AggregateSearchRequest aggregateSearchRequest);

    /**
     * 患者端-意向用药搜索
     *
     * @author liuqiuyi
     * @date 2025/12/24 15:09
     */
    List<IntentionalDrugSearchResponse> intentionalDrugSearch(IntentionalDrugSearchRequest intentionalDrugSearchRequest);
}
