package com.drstrong.health.user.remote;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordDTO;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordVO;
import com.drstrong.health.user.feign.IEmrFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

@Component
@Slf4j
public class EmrRemotePlus {

    @Resource
    private IEmrFeignClient emrFeignClient;


    public BdSupplementMedicalRecordVO supplementMedicalRecordNotAuth(BdSupplementMedicalRecordDTO bdSupplementMedicalRecordVO) {
        log.info("EmrRemotePlus.supplementMedicalRecordNotAuth:{}", JSONObject.toJSONString(bdSupplementMedicalRecordVO));
        try {
            // 调用emr接口
            Result<BdSupplementMedicalRecordVO> result = emrFeignClient.supplementMedicalRecordNotAuth(bdSupplementMedicalRecordVO);
            log.info("[emr服务调用supplementMedicalRecordNotAuth返回结果：{}]", JSONObject.toJSONString(result));
            if (!result.isSuccess()){
                throw new BusinessException(ResultStatus.BAD_REQUEST);
            }
            return Optional.ofNullable(result).map(Result::getData).orElse(null);
        } catch (Exception e) {
            log.error("EmrRemotePlus.supplementMedicalRecordNotAuth error:", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
