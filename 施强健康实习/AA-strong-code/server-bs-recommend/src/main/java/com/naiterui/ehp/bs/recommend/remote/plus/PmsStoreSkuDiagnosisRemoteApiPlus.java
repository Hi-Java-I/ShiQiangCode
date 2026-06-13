package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.product.model.request.product.PmsStoreSkuDiagnosisQueryRequest;
import com.drstrong.health.product.model.response.product.PmsStoreSkuDiagnosisResponse;
import com.drstrong.health.product.remote.api.product.PmsStoreSkuDiagnosisRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/12/13 16:25
 */
@Component
@Slf4j
public class PmsStoreSkuDiagnosisRemoteApiPlus {

    @Resource
    private PmsStoreSkuDiagnosisRemoteApi pmsStoreSkuDiagnosisRemoteApi;

    public List<PmsStoreSkuDiagnosisResponse> getByAgencyIdAndDiagnosisList(PmsStoreSkuDiagnosisQueryRequest pmsStoreSkuDiagnosisQueryRequest) {
        Ensure.that(pmsStoreSkuDiagnosisQueryRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<List<PmsStoreSkuDiagnosisResponse>> result = pmsStoreSkuDiagnosisRemoteApi.getByAgencyIdAndDiagnosisList(pmsStoreSkuDiagnosisQueryRequest);
            log.info("调用getByAgencyIdAndDiagnosisList 接口, result:{}", result);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("调用getByAgencyIdAndDiagnosisList 接口返回失败,参数为:{},响应值为:{}", pmsStoreSkuDiagnosisQueryRequest, JSONUtil.toJsonStr(result));
                throw new BusinessException("调用PmsStoreSkuDiagnosisRemoteApi失败!");
            }
            return result.getData();
        } catch (Exception e) {
            log.error("调用getByAgencyIdAndDiagnosisList 接口返回失败,参数为:{}", pmsStoreSkuDiagnosisQueryRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}

