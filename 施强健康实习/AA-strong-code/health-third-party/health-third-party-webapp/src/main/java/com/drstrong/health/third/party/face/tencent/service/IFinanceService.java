package com.drstrong.health.third.party.face.tencent.service;

import com.drstrong.health.third.party.face.tencent.dto.response.TencentResult;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 14:30
 */
public interface IFinanceService {

    void addFaceData(String orderNo, Long ucUserId, Integer role);

    void updateFaceData(TencentResult<TencentQueryFaceResponse> execute);
}
