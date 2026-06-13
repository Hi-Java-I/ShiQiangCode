package com.drstrong.health.user.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.QueryFaceDataRequest;
import com.drstrong.health.finance.model.response.UcFaceResponse;
import com.drstrong.health.finance.remote.api.FaceApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Slf4j
@Component
public class FinanceRemotePlus {

    @Resource
    FaceApi faceApi;

    public UcFaceResponse queryFaceData(QueryFaceDataRequest queryFaceDataRequest) {
        try {
            Result<UcFaceResponse> result = faceApi.queryFaceData(queryFaceDataRequest);
            if (result.isSuccess()) {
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
