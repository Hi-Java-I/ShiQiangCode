package com.naiterui.ehp.bs.doctor.service.search;

import com.naiterui.ehp.bs.doctor.reponse.pharmacy.AggregateSearchResponse;
import com.naiterui.ehp.bs.doctor.request.pharmacy.AggregateSearchRequest;

import java.util.List;

public interface SearchStrategy {
    List<AggregateSearchResponse> search(AggregateSearchRequest request);
}
