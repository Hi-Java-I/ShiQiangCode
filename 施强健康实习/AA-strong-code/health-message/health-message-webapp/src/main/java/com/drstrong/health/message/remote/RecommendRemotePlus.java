package com.drstrong.health.message.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.recom.PatientDiagnosisInfoVO;
import com.drstrong.health.message.fegin.IRecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/12/25
 */
@Slf4j
@Component
public class RecommendRemotePlus {

    @Resource
    private IRecommendFeignClient recommendFeignClient;

    public PatientDiagnosisInfoVO getLastPatientDiagnosisInfoByUcPatientId(Long ucPatientId) {
        log.info("查询患者最近诊断信息,ucPatientId:{}", ucPatientId);
        try {
            Result<PatientDiagnosisInfoVO> result = recommendFeignClient.getLastPatientDiagnosisInfoByUcPatientId(ucPatientId);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[recommend服务调用异常:recommendFeignClient-getLastPatientDiagnosisInfoByUcPatientId] ucPatientId:{}, result:{}", ucPatientId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:recommendFeignClient-getLastPatientDiagnosisInfoByUcPatientId]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
