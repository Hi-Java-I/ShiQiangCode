package com.drstrong.health.third.party.letao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.http.Method;
import cn.strong.letao.permission.center.model.request.DataUrlRequest;
import cn.strong.letao.permission.center.model.response.DataUrlResponse;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.third.party.letao.properties.LetaoUrlProperties;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.letao.request.LetaoRquest;
import com.drstrong.health.third.party.letao.service.ILetaoUserCenterService;
import com.drstrong.health.third.party.letao.utils.LetaoRequestUtils;
import com.drstrong.health.third.party.model.letao.response.LetaoUserInfoResponse;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/20 10:27
 */
@Service
@Slf4j
public class LetaoUserCenterServiceImpl implements ILetaoUserCenterService {

    @Resource
    private LetaoUrlProperties letaoUrlProperties;

    @Resource
    private LetaoRequestUtils letaoRequestUtils;

    @Override
    public LeTaoResult<LetaoUserInfoResponse> getUserIdByToken(String token) {
        Ensure.that(token).isNotNullOrEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getGetUserIdByToken());
        Map<String, Object> map = Maps.newHashMap();
        map.put("token", token);
        letaoRquest.setParams(map);
        return letaoRequestUtils.execute(letaoRquest, LetaoUserInfoResponse.class, Method.GET);
    }

    @Override
    public LeTaoResult<DataUrlResponse> getDataUrlAndChildren(DataUrlRequest dataUrlRequest) {
        LetaoRquest letaoRquest = new LetaoRquest();
        letaoRquest.setUrl(letaoUrlProperties.getGetDataUrlAndChildren());
        letaoRquest.setParams(BeanUtil.beanToMap(dataUrlRequest));
        return letaoRequestUtils.execute(letaoRquest, DataUrlResponse.class, Method.POST);
    }
}
