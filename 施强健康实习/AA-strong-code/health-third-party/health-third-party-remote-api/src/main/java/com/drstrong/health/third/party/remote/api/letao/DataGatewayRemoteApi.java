package com.drstrong.health.third.party.remote.api.letao;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.letao.request.ComponentDataRequest;
import com.drstrong.health.third.party.model.letao.response.ComponentDataResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/24 16:41
 */
@Api(tags = "数据网关API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/data-gateway")
public interface DataGatewayRemoteApi {
//
//    @ApiOperation(value = "组件数据", notes = "组件数据", httpMethod = "POST")
//    @PostMapping("/component/data")
//    Result<List<ComponentDataResponse>> componentData(HttpServletRequest httpServletRequest, @RequestBody List<ComponentDataRequest> messageSendBatchRequest);
}
