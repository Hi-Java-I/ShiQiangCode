package com.drstrong.health.third.party.letao.service;

import cn.strong.letao.permission.center.model.request.DataUrlRequest;
import cn.strong.letao.permission.center.model.response.DataUrlResponse;
import com.drstrong.health.third.party.letao.request.LeTaoResult;
import com.drstrong.health.third.party.model.letao.response.LetaoUserInfoResponse;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/20 10:27
 */
public interface ILetaoUserCenterService {
    LeTaoResult<LetaoUserInfoResponse> getUserIdByToken(String token);

    LeTaoResult<DataUrlResponse> getDataUrlAndChildren(DataUrlRequest dataUrlRequest);
}
