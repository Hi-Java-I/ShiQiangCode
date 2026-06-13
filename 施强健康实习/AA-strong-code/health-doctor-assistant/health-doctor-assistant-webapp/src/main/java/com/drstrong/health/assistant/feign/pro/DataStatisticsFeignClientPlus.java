package com.drstrong.health.assistant.feign.pro;

import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.IDataStatisticsFeignClient;
import com.drstrong.health.assistant.model.request.dataStatistics.PerformanceStatisticsReq;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceStatisticsResp;
import com.drstrong.health.assistant.model.response.dataStatistics.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.model.response.dataStatistics.SuccessfulServiceDoctorResp;
import com.drstrong.health.assistant.model.response.dataStatistics.SuccessfulServicePatientResp;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/8/31 10:44
 */
@Component
@Slf4j
public class DataStatisticsFeignClientPlus {

    @Resource
    private IDataStatisticsFeignClient dataStatisticsFeignClient;

    public List<PerformanceStatisticsResp> getReserveState(PerformanceStatisticsReq req) {
        try {
            log.info("DataStatisticsFeignClientPlus.getReserveState,request:{}", JSONObject.toJSONString(req));
            Result<List<PerformanceStatisticsResp>> result = dataStatisticsFeignClient.getReserveState(req);
            if (result.getSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[BDApi调用异常:dataStatisticsFeignClient getReserveState]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<SuccessfulServiceDoctorResp> getSuccessfulServiceDoctorCount(JSONObject jsonObject) {
        try {
            log.info("DataStatisticsFeignClientPlus.getSuccessfulServiceDoctorCount,request:{}", JSONObject.toJSONString(jsonObject));
            Result<List<SuccessfulServiceDoctorResp>> result = dataStatisticsFeignClient.getSuccessfulServiceDoctorCount(jsonObject);
            if (result.getSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[BDApi调用异常:dataStatisticsFeignClient getReserveState]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<SuccessfulServicePatientResp> getSuccessfulServicePatientCount(JSONObject jsonObject) {
        try {
            log.info("DataStatisticsFeignClientPlus.getSuccessfulServicePatientCount,request:{}", JSONObject.toJSONString(jsonObject));
            Result<List<SuccessfulServicePatientResp>> result = dataStatisticsFeignClient.getSuccessfulServicePatientCount(jsonObject);
            if (result.getSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[BDApi调用异常:dataStatisticsFeignClient getSuccessfulServicePatientCount]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<SatisfactionEvaluationResp> getSatisfactionEvaluation(JSONObject jsonObject) {
        try {
            log.info("DataStatisticsFeignClientPlus.getSatisfactionEvaluation,request:{}", JSONObject.toJSONString(jsonObject));
            Result<List<SatisfactionEvaluationResp>> result = dataStatisticsFeignClient.getSatisfactionEvaluation(jsonObject);
            if (result.getSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[BDApi调用异常:dataStatisticsFeignClient getSatisfactionEvaluation]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
