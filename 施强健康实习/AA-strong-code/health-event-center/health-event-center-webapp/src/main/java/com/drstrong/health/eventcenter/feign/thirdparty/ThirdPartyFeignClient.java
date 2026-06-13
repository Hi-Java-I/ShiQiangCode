package com.drstrong.health.eventcenter.feign.thirdparty;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.model.route.request.RouteMappingRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, url = "${feign.url.third-party}")
public interface ThirdPartyFeignClient {

    @PostMapping(value = "/inner/mq/third-party/recordMapping")
    void recordMapping(@RequestBody RouteMappingRequest request);
}
