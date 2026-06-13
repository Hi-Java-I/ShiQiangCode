package com.drstrong.health.assistant.feign;

import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.request.dataStatistics.PerformanceStatisticsReq;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceStatisticsResp;
import com.drstrong.health.assistant.model.response.dataStatistics.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.model.response.dataStatistics.SuccessfulServiceDoctorResp;
import com.drstrong.health.assistant.model.response.dataStatistics.SuccessfulServicePatientResp;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/8/30 18:46
 */
public interface IDataStatisticsFeignClient {

    /**
     * 查询健管绩效指标
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/api/jiankang/getManageBenefitsStatics")
    Result<List<PerformanceStatisticsResp>> getReserveState(@RequestBody PerformanceStatisticsReq req);

    /**
     * 成功服务医生人数
     *
     * @param jsonObject
     * @return
     */
    @PostMapping(value = "/api/bd/getSuccessfulServiceDoctorCount")
    Result<List<SuccessfulServiceDoctorResp>> getSuccessfulServiceDoctorCount(@RequestBody JSONObject jsonObject);

    /**
     * 成功服务患者人数
     *
     * @param jsonObject
     * @return
     */
    @PostMapping(value = "/api/bd/getSuccessfulServicePatientCount")
    Result<List<SuccessfulServicePatientResp>> getSuccessfulServicePatientCount(@RequestBody JSONObject jsonObject);

    /**
     * 满意度评价
     *
     * @param jsonObject
     * @return
     */
    @PostMapping(value = "/api/bd/getSatisfactionEvaluation")
    Result<List<SatisfactionEvaluationResp>> getSatisfactionEvaluation(@RequestBody JSONObject jsonObject);

}
