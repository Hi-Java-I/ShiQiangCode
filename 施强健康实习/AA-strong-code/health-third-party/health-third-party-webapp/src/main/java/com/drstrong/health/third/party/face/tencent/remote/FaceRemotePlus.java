package com.drstrong.health.third.party.face.tencent.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.AddFaceDataRequest;
import com.drstrong.health.finance.model.request.QueryFaceDataRequest;
import com.drstrong.health.finance.model.request.UpdateFaceDataRequest;
import com.drstrong.health.finance.model.response.UcFaceResponse;
import com.drstrong.health.finance.remote.api.FaceApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/9/7
 */
@Slf4j
@Component
public class FaceRemotePlus {

    @Resource
    FaceApi faceApi;

    public void addFaceData(AddFaceDataRequest addFaceDataRequest) {
        try {
            Result<Void> result = faceApi.addFaceData(addFaceDataRequest);
            if (!result.isSuccess()) {
                log.error("[FINANCE服务调用异常:faceApi-addFaceData] addFaceDataRequest:{}", addFaceDataRequest);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:faceApi-addFaceData]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void updateFaceData(UpdateFaceDataRequest updateFaceDataRequest) {
        try {
            Result<Void> result = faceApi.updateFaceData(updateFaceDataRequest);
            if (!result.isSuccess()) {
                log.error("[FINANCE服务调用异常:faceApi-updateFaceData] updateFaceDataRequest:{}", updateFaceDataRequest);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:faceApi-updateFaceData]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public UcFaceResponse queryFaceData(QueryFaceDataRequest queryFaceDataRequest) {
        try {
            Result<UcFaceResponse> result = faceApi.queryFaceData(queryFaceDataRequest);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("查询人脸识别数据失败");
                }
                return result.getData();
            } else {
                log.error("[FINANCE服务调用异常:faceApi-queryFaceData] queryFaceDataRequest :{},result:{}", queryFaceDataRequest, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:faceApi-queryFaceData]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
