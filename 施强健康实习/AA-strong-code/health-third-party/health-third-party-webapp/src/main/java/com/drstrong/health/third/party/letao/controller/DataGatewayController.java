package com.drstrong.health.third.party.letao.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.letao.service.IDataGatewayService;
import com.drstrong.health.third.party.model.letao.request.ComponentDataRequest;
import com.drstrong.health.third.party.model.letao.response.ComponentDataResponse;
import com.drstrong.health.third.party.remote.api.letao.DataGatewayRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/24 16:50
 */
@RestController
@RequestMapping("/data-gateway")
@Slf4j
public class DataGatewayController implements DataGatewayRemoteApi {

    @Resource
    private IDataGatewayService dataGatewayService;

//    @Override
//    public Result<List<ComponentDataResponse>> componentData(HttpServletRequest httpServletRequest, List<ComponentDataRequest> messageSendBatchRequest) {
//        return Result.success(dataGatewayService.componentData(httpServletRequest, messageSendBatchRequest));
//    }
}
