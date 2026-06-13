package com.naiterui.ehp.bs.doctor.service.search;

import com.naiterui.ehp.bs.doctor.reponse.pharmacy.SimpleAggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.SimpleAggregateSearchRequest;

import java.util.List;

public interface SimpleSearchStrategy {

    List<SimpleAggregateSearchResponse> search(SimpleAggregateSearchRequest request);
}
