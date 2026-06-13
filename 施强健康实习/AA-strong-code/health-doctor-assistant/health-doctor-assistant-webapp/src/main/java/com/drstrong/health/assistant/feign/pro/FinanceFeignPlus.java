package com.drstrong.health.assistant.feign.pro;

import cn.hutool.json.JSONUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.CalculateTriggerMsg;
import com.drstrong.health.common.vo.WorkOrderQualityFinishRuleVO;
import com.drstrong.health.finance.model.dto.EffectiveScanAuditRecordDTO;
import com.drstrong.health.finance.model.dto.EffectiveScanInfoDTO;
import com.drstrong.health.finance.model.request.EffectiveScanAuditRecordQueryRequest;
import com.drstrong.health.finance.model.request.EffectiveScanQueryRequest;
import com.drstrong.health.finance.model.request.UpdateEffectiveScanDiseaseCourseCycleIdRequest;
import com.drstrong.health.finance.remote.api.EffectiveScanRemoteApi;
import com.drstrong.health.finance.remote.api.MyIncomeRemoteApi;
import com.drstrong.health.finance.model.response.calculate.BusinessCalculateConfigResponse;
import com.drstrong.health.finance.model.response.calculate.BusinessCalculateDetailResponse;
import com.drstrong.health.finance.model.response.calculate.ConditionResult;
import com.drstrong.health.finance.remote.api.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Map;

@Component
@Slf4j
public class FinanceFeignPlus {

    @Resource
    private EffectiveScanRemoteApi effectiveScanRemoteApi;

    @Resource
    private MyIncomeRemoteApi myIncomeRemoteApi;

    @Resource
    private CalculateApi calculateApi;

    @Resource
    private WorkOrderQualityApi workOrderQualityApi;

    @Resource
    private CalculateDetailApi calculateDetailApi;

    @Resource
    private BusinessCalculateConfigApi businessCalculateConfigApi;

    public Boolean judgeIsModelTwo(Long ucDoctorId) {
        try {
            Result<Boolean> result = myIncomeRemoteApi.judgeIsModelTwo(ucDoctorId);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("[finance服务调用异常:judgeIsModelTwo]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<EffectiveScanInfoDTO> existScanRecord(EffectiveScanQueryRequest request) {
        try {
            Result<List<EffectiveScanInfoDTO>> result = effectiveScanRemoteApi.queryScanList(request);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[finance服务调用异常:existScanRecord]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<EffectiveScanAuditRecordDTO> queryScanAuditRecordList(EffectiveScanAuditRecordQueryRequest request) {
        try {
            Result<List<EffectiveScanAuditRecordDTO>> result = effectiveScanRemoteApi.queryScanAuditRecordList(request);
            log.info("[finance服务调用queryScanAuditRecordList返回结果:{}]", result);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[finance服务调用异常:queryScanAuditRecordList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 更新医患扫码记录中的全病程id
     *
     * @author liuqiuyi
     * @date 2024/11/23 15:53
     */
    public void updateScanDiseaseCourseCycleId(UpdateEffectiveScanDiseaseCourseCycleIdRequest updateEffectiveScanDiseaseCourseCycleIdRequest) {
        try {
            log.info("更新医患扫码记录中的全病程id,参数为:{}", JSONUtil.toJsonStr(updateEffectiveScanDiseaseCourseCycleIdRequest));
            Result<Void> result = effectiveScanRemoteApi.updateScanDiseaseCourseCycleId(updateEffectiveScanDiseaseCourseCycleIdRequest);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("更新医患扫码记录中的全病程id失败,返回值为:{}", JSONUtil.toJsonStr(result));
                throw new BusinessException("更新医患扫码记录中的全病程id失败");
            }
        } catch (Exception e) {
            log.error("[finance服务调用异常:updateScanDiseaseCourseCycleId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ConditionResult> trigger(CalculateTriggerMsg calculateTriggerMsg) {
        try {
            Result<List<ConditionResult>> result = calculateApi.trigger(calculateTriggerMsg);
            if (result.isSuccess()) {
                log.info("调用结算中心finance服务的trigger方法成功, calculateTriggerMsg:{}, result:{}", calculateTriggerMsg, result);
                return result.getData();
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("调用结算中心finance服务的trigger方法异常, calculateTriggerMsg:{}, e:{}", calculateTriggerMsg, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WorkOrderQualityFinishRuleVO> getWorkOrderQualityFinishRuleList(String calculateConfigCode, String strategy) {
        try {
            Result<List<WorkOrderQualityFinishRuleVO>> result = workOrderQualityApi.getWorkOrderQualityFinishRuleList(calculateConfigCode, strategy);
            if (result.isSuccess()) {
                log.info("调用结算中心finance服务的getWorkOrderQualityFinishRuleList方法成功, calculateConfigCode:{}, strategy:{}, result:{}", calculateConfigCode, strategy, result);
                return result.getData();
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("调用结算中心finance服务的getWorkOrderQualityFinishRuleList方法异常, calculateConfigCode:{}, strategy:{}, e:{}", calculateConfigCode, strategy, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<BusinessCalculateDetailResponse> queryCalculateDetailList(Long workOrderId, Long adSubTaskId, Integer behavior) {
        try {
            Result<List<BusinessCalculateDetailResponse>> result = calculateDetailApi.queryCalculateDetailList(workOrderId, adSubTaskId, behavior);
            if (result.isSuccess()) {
                log.info("调用结算中心finance服务的queryCalculateResultList方法成功, workOrderId:{}, adSubTaskId:{}, result:{}", workOrderId, adSubTaskId, result);
                return result.getData();
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("调用结算中心finance服务的queryCalculateResultList方法异常, workOrderId:{}, adSubTaskId:{}, e:{}", workOrderId, adSubTaskId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public BusinessCalculateConfigResponse queryParentCalculateConfig(String calculateCondition, String calculateConditionCode) {
        try {
            Result<BusinessCalculateConfigResponse> result = businessCalculateConfigApi.queryParentCalculateConfig(calculateCondition, calculateConditionCode);
            if (result.isSuccess()) {
                log.info("调用结算中心finance服务的queryCalculateConfig方法成功, calculateCondition:{}, calculateConditionCode:{}, result:{}", calculateCondition, calculateConditionCode, result);
                return result.getData();
            } else {
                return new BusinessCalculateConfigResponse();
            }
        } catch (Exception e) {
            log.error("调用结算中心finance服务的queryCalculateConfig方法异常, calculateCondition:{}, calculateConditionCode:{}, e:{}", calculateCondition, calculateConditionCode, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<String, BusinessCalculateConfigResponse> queryMapToParentCalculateConfig(List<BusinessCalculateDetailResponse> list) {
        try {
            Result<Map<String, BusinessCalculateConfigResponse>> result = businessCalculateConfigApi.queryMapToParentCalculateConfig(list);
            if (result.isSuccess()) {
                log.info("调用结算中心finance服务的queryMapToParentCalculateConfig方法成功, result:{}", result);
                return result.getData();
            } else {
                return Collections.emptyMap();
            }
        } catch (Exception e) {
            log.error("调用结算中心finance服务的queryMapToParentCalculateConfig方法异常, list:{}, e:{}", list, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
