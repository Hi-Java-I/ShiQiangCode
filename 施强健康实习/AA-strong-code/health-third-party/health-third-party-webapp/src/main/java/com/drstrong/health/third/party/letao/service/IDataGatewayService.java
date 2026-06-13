package com.drstrong.health.third.party.letao.service;

import com.drstrong.health.third.party.model.letao.request.ComponentDataRequest;
import com.drstrong.health.third.party.model.letao.response.ComponentDataResponse;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/24 16:55
 */
public interface IDataGatewayService {
    List<ComponentDataResponse> componentData(HttpServletRequest httpServletRequest, List<ComponentDataRequest> messageSendBatchRequest);
}
