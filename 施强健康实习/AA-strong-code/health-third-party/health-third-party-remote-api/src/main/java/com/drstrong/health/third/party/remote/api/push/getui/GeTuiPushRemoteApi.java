package com.drstrong.health.third.party.remote.api.push.getui;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.drstrong.health.third.party.model.push.getui.request.SingleCidRequest;

import java.util.List;

/**
 * @author huangpeng
 * @description GeTuiPushRemoteApi
 * @since 2025/6/12
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/push/getui")
public interface GeTuiPushRemoteApi {

    @PostMapping("/single/cid")
    @ApiOperation(value = "执行cid单推", httpMethod = "POST")
    Result<Void> singleCid(@RequestBody SingleCidRequest singleCidRequest);

    @PostMapping("/single/batch/cid")
    @ApiOperation(value = "执行cid批量单推", httpMethod = "POST")
    Result<Void> singleBatchCid(@RequestBody List<SingleCidRequest> singleBatchCidRequest);
}
