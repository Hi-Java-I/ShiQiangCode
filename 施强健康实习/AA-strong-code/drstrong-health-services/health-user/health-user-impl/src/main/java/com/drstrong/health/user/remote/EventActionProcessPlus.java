package com.drstrong.health.user.remote;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.common.dto.activity.ActivityBindFollowPhaseDTO;
import com.drstrong.health.common.dto.medicationcycle.PatientGroupDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.eventProcessor.ActionConfigVO;
import com.drstrong.health.common.vo.user.ActivityItemBusinessVO;
import com.drstrong.health.eventactionprocessor.remote.api.EventActionRemoteApi;
import com.drstrong.health.eventactionprocessor.remote.api.ExectionLogRemoteApi;
import com.drstrong.health.user.dto.request.activity.ActivityPhaseExecuteRuleRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class EventActionProcessPlus {

    @Resource
    private ExectionLogRemoteApi exectionLogRemoteApi;

    @Resource
    private EventActionRemoteApi eventActionRemoteApi;


    public Boolean saveExectionLog(List<PatientGroupDTO> patientGroupDTOList) {
        try {
            Result<Boolean> result = exectionLogRemoteApi.saveExectionLog(patientGroupDTOList);
            log.info("saveExectionLog 入参：{} result:{}", JSONObject.toJSONString(patientGroupDTOList), JSONObject.toJSONString(result));
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[event-action服务调用异常:saveExectionLog]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Boolean.FALSE;
    }

    public ActivityItemBusinessVO getBusinessByPatientGroupId(Long id) {
        try {
            Result<ActivityItemBusinessVO> result = eventActionRemoteApi.getBusinessByPatientGroupId(id);
            log.info("getBusinessByPatientGroupId 入参：{} result:{}", id, JSONObject.toJSONString(result));
            if (result != null && result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[event-action服务调用异常:getBusinessByPatientGroupId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Integer getSendCycleDayBySubcriber(String subscriber) {
        try {
            Result<Integer> result = eventActionRemoteApi.getSendCycleDayBySubcriber(subscriber);
            log.info("getSendCycleDayBySubcriber 入参：{} result:{}", subscriber, JSONObject.toJSONString(result));
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[event-action服务调用异常:getSendCycleDayBySubcriber]", e);
            throw new BusinessException("获取量表发送周期间隔天数异常");
        }
        throw new BusinessException("获取量表发送周期间隔天数异常");
    }

    public List<ActionConfigVO> getActionConfigByProject(String actionMethod, String projectCode) {
        try {
            Result<List<ActionConfigVO>> result = eventActionRemoteApi.getActionConfigByProject(actionMethod, projectCode);
            log.info("getActionConfigByProject 入参：actionMethod{} projectCode:{}", actionMethod,projectCode);
            if (result != null && result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("[event-action服务调用异常:getActionConfigByProject]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ActivityPhaseExecuteRuleRequest phaseExecuteRule(ActivityPhaseExecuteRuleRequest ruleRequest) {
        try {
            Result<ActivityPhaseExecuteRuleRequest> result = eventActionRemoteApi.phaseExecuteRule(ruleRequest);
            if (result != null && result.isSuccess()) {
                log.info("量表能否发放数据返回成功");
                return result.getData();
            }
            return ruleRequest;
        } catch (Exception e) {
            log.error("[event-action服务调用异常:getActionConfigByProject]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void bindFollowupPhase(ActivityBindFollowPhaseDTO phaseDTO) {
        try {
            Result<Void> result = exectionLogRemoteApi.bindFollowupPhase(phaseDTO);
            if (result != null && result.isSuccess()) {
                log.info("量表关联发放成功");
            }
        } catch (Exception e) {
            log.error("[event-action服务调用异常:bindFollowupPhase]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
