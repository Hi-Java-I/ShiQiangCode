package com.drstrong.health.order.third.logistics.best.model;

import lombok.Data;

@Data
public class BestTraceQueryRequest implements BestRequest {

    private BestMailNos mailNos;

    @Override
    public String getServiceType() {
        return "KD_TRACE_QUERY";
    }

}
