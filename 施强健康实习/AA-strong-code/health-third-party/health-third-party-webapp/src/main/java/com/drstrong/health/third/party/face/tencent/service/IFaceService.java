package com.drstrong.health.third.party.face.tencent.service;

import com.drstrong.health.third.party.face.tencent.dto.response.TencentResult;
import com.drstrong.health.third.party.model.face.tencent.request.TencentFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.request.TencentQueryFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.response.TencentFaceResponse;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 14:30
 */
public interface IFaceService {
    TencentResult<TencentFaceResponse> getFaceId(TencentFaceRequest tencentFaceRequest);

    TencentResult<TencentQueryFaceResponse> queryFaceRecord(TencentQueryFaceRequest tencentQueryFaceRequest);
}
