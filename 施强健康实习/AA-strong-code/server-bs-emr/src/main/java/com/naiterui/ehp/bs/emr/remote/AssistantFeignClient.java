package com.naiterui.ehp.bs.emr.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface AssistantFeignClient {

    @ApiOperation("医生端/患者端IM补充诊疗记录确认线下复诊时加入陪诊列表")
    @PostMapping("/inner/assistant/confirmVisitDateAddBdAccompany")
    Result<Void> confirmVisitDateAddBdAccompany(@RequestBody BdAccompanySaveReq bdAccompanySaveReq);
}
