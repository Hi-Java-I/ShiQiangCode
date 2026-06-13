package com.drstrong.health.third.party.remote.api.tccc;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.model.tccc.request.TcccDeleteUserSeatRequest;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.drstrong.health.common.model.Result;


/**
 * @author chengliangliang
 */
@Api(tags = "调用腾讯云操作用户虚拟坐席的接口")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/userSeat")
public interface TcccUserSeatRemoteApi {

    /**
     * 批量删除虚拟坐席记录
     * @param tcccDeleteUserSeatRequest
     * @return Result<Boolean>
     */
    @ApiOperation(
            value = "批量删除虚拟坐席接口",
            notes = "批量删除虚拟坐席接口",
            httpMethod = "post"
    )
    @PostMapping("/batchDeleteStaffSeat")
    Result<Boolean> batchDeleteStaffSeat(@RequestBody TcccDeleteUserSeatRequest tcccDeleteUserSeatRequest);
}
