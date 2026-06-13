package com.drstrong.health.user.remote;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.face.tencent.request.TencentFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.request.TencentQueryFaceRequest;
import com.drstrong.health.third.party.model.face.tencent.response.TencentFaceResponse;
import com.drstrong.health.third.party.model.face.tencent.response.TencentQueryFaceResponse;
import com.drstrong.health.third.party.remote.api.face.tencent.TencentFaceRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/4 17:02
 */
@Slf4j
@Component
public class TencentFaceRemoteApiPlus {
    @Resource
    private TencentFaceRemoteApi tencentFaceRemoteApi;

    // 版本号
    public Result<TencentFaceResponse> getFaceId(TencentFaceRequest tencentFaceRequest) {
        try {
            Result<TencentFaceResponse> faceId = tencentFaceRemoteApi.getFaceId(tencentFaceRequest);
            faceId = null != faceId ? faceId : Result.failed("三方调用失败");
            if (Boolean.FALSE.equals(faceId.isSuccess())) {
                log.warn("[三方服务调用异常:getFaceId] orderNo:{}, ucUserId:{}, result:{}", tencentFaceRequest.getOrderNo(), tencentFaceRequest.getUserId(), faceId);
            }
            return faceId;
        } catch (Exception e) {
            log.error("[三方服务调用异常:getFaceId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public Result<TencentQueryFaceResponse> queryFaceRecord(TencentQueryFaceRequest tencentQueryFaceRequest) {
        try {
            Result<TencentQueryFaceResponse> tencentQueryFaceResponseResult = tencentFaceRemoteApi.queryFaceRecord(tencentQueryFaceRequest);
            tencentQueryFaceResponseResult = null != tencentQueryFaceResponseResult ? tencentQueryFaceResponseResult : Result.failed("三方调用失败");
            if (Boolean.FALSE.equals(tencentQueryFaceResponseResult.isSuccess())) {
                log.warn("[三方服务调用异常:queryFaceRecord] orderNo:{}, result:{}", tencentQueryFaceRequest.getOrderNo(), tencentQueryFaceResponseResult);
            }
            return tencentQueryFaceResponseResult;
        } catch (Exception e) {
            log.error("[三方服务调用异常:queryFaceRecord]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
