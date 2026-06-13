package com.drstrong.health.third.party.letao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.permission.center.model.request.DataUrlRequest;
import cn.strong.letao.permission.center.model.response.DataUrlResponse;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.third.party.letao.request.CommonRequest;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.service.IDataGatewayService;
import com.drstrong.health.third.party.letao.service.ILetaoUserCenterService;
import com.drstrong.health.third.party.letao.utils.CommonRequestUtils;
import com.drstrong.health.third.party.model.letao.request.ComponentDataRequest;
import com.drstrong.health.third.party.model.letao.response.ComponentDataResponse;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/24 17:35
 */
@Service
@Slf4j
public class DataGatewayServiceImpl implements IDataGatewayService {
    @Resource
    private CommonRequestUtils commonRequestUtils;

    @Resource
    private ILetaoUserCenterService letaoUserCenterService;

    @Override
    public List<ComponentDataResponse> componentData(HttpServletRequest httpServletRequest, List<ComponentDataRequest> messageSendBatchRequest) {
        if (CollUtil.isEmpty(messageSendBatchRequest)) {
            return Lists.newArrayList();
        }

        List<ComponentDataResponse> result = Lists.newArrayList();

        List<Long> dataIds = messageSendBatchRequest.stream().map(ComponentDataRequest::getComponentId).collect(Collectors.toList());

        DataUrlRequest dataUrlRequest = new DataUrlRequest();
        dataUrlRequest.setIds(dataIds);
        LeTaoResult<DataUrlResponse> dataUrlAndChildren = letaoUserCenterService.getDataUrlAndChildren(dataUrlRequest);
        if (null == dataUrlAndChildren || null == dataUrlAndChildren.getData()) {
            return Lists.newArrayList();
        }
        Map<Long, String> dataUrlMap = dataUrlAndChildren.getData().getDataUrlMap();


        messageSendBatchRequest.forEach(x -> {
            ComponentDataResponse componentDataResponse = new ComponentDataResponse();
            componentDataResponse.setComponentId(x.getComponentId());

            CommonRequest commonRequest = new CommonRequest();
            commonRequest.setUrl(dataUrlMap.get(x.getComponentId()));
            commonRequest.setParams(BeanUtil.beanToMap(JSON.parseObject(x.getComponentData())));
            componentDataResponse.setComponentData(commonRequestUtils.execute(httpServletRequest, commonRequest, x.getMethod()));
            result.add(componentDataResponse);
        });
        return result;
    }
}
