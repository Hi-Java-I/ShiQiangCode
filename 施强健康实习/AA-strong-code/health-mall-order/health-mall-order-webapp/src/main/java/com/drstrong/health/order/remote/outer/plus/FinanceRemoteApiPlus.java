package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.calculate.VerifyDataRequest;
import com.drstrong.health.finance.model.request.policy.CommonPolicyInfoRequest;
import com.drstrong.health.finance.model.response.calculate.VerifyDataResponse;
import com.drstrong.health.finance.model.request.policy.DoctorPolicyInfoBySkuCodesRequest;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.finance.remote.api.CalculateApi;
import com.drstrong.health.finance.remote.api.PolicyInfoApi;
import com.drstrong.health.order.model.dto.SkuPolicyDTO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;
import com.drstrong.health.finance.model.request.policy.DoctorTeamPolicyInfoRequest;
import com.drstrong.health.finance.model.response.policy.DoctorTeamPolicyInfoResponse;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/6 14:23
 */
@Slf4j
@Component
public class FinanceRemoteApiPlus {

    @Resource
    private PolicyInfoApi policyInfoApi;

    @Resource
    private CalculateApi calculateApi;


    public List<CommonPolicyInfoResponse> simpleQueryRecommendPolicy(CommonPolicyInfoRequest commonPolicyInfoRequest) {
        if (CollUtil.isEmpty(commonPolicyInfoRequest.getPolicyInfoOwnerIds())) {
            log.info("批量查询处方的政策信息 入参校验失败 policyOwnerIds：{}", commonPolicyInfoRequest.getPolicyInfoOwnerIds());
            return new ArrayList<>();
        }
        try {
            Result<List<CommonPolicyInfoResponse>> result = policyInfoApi.getPolicyByPolicyOwnerIds(commonPolicyInfoRequest);
            if (null != result && result.isSuccess()) {
                log.info("批量查询处方的政策信息 param:{}, result:{},", commonPolicyInfoRequest, result.getData());
                return result.getData();
            } else {
                log.error("批量查询处方的政策信息 param:{}, result:{}", commonPolicyInfoRequest, result);
            }
        } catch (Exception e) {
            log.error("批量查询处方的政策信息 param:{}", commonPolicyInfoRequest, e);
        }
        return new ArrayList<>();
    }
    public Map<String, SkuPolicyDTO> queryRecommendPolicy(CommonPolicyInfoRequest commonPolicyInfoRequest) {
        if (CollUtil.isEmpty(commonPolicyInfoRequest.getPolicyInfoOwnerIds())) {
            log.info("批量查询处方的政策信息 入参校验失败 policyOwnerIds：{}", commonPolicyInfoRequest.getPolicyInfoOwnerIds());
            return new HashMap<>();
        }
        try {
            Result<List<CommonPolicyInfoResponse>> result = policyInfoApi.getPolicyByPolicyOwnerIds(commonPolicyInfoRequest);
            if (null != result && result.isSuccess()) {
                Map<String, SkuPolicyDTO> resultMap = convertPolicyListToMap(result.getData());
                log.info("批量查询处方的政策信息 param:{}, result:{}, resultMap:{}", commonPolicyInfoRequest, result, resultMap);
                return resultMap;
            } else {
                log.error("批量查询处方的政策信息 param:{}, result:{}", commonPolicyInfoRequest, result);
            }
        } catch (Exception e) {
            log.error("批量查询处方的政策信息 param:{}", commonPolicyInfoRequest, e);
        }
        return new HashMap<>();
    }

    public Map<String, SkuPolicyDTO> convertPolicyListToMap(List<CommonPolicyInfoResponse> policyList) {
        return policyList.stream().collect(Collectors.toMap(CommonPolicyInfoResponse::getPolicyInfoOwnerId, policy -> {
            SkuPolicyDTO dto = BeanUtil.toBean(policy, SkuPolicyDTO.class);
            dto.setSourceCode(policy.getSkuCode());
            dto.setSkuPolicyValue(new BigDecimal(policy.getSimplePolicyValue()));
            dto.setSkuPolicyType(policy.getPolicyMode());
            dto.setSkuPolicyOwnerId(policy.getSettlementOwnerId().toString());
            dto.setSkuPolicyOwnerType(policy.getOwnerType());
            return dto;
        }, (existing, replacement) -> existing));
    }

    public Map<String, List<CommonPolicyInfoResponse>> getNewPolicyInfo(Set<String> codes, Long ucDoctorId) {
        Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = new HashMap<>();
        DoctorPolicyInfoBySkuCodesRequest doctorPolicyInfoBySkuCodesRequest = new DoctorPolicyInfoBySkuCodesRequest();
        try {
            doctorPolicyInfoBySkuCodesRequest.setSkuCodeList(new ArrayList<>(codes)).setUcDoctorId(ucDoctorId);
            log.info("调用新查询政策接口 入参 doctorPolicyInfoBySkuCodesRequest={}", doctorPolicyInfoBySkuCodesRequest);
            List<CommonPolicyInfoResponse> policyInfos = policyInfoApi.getDoctorPolicyBySkuCodeListAndUcDoctorId(doctorPolicyInfoBySkuCodesRequest).getData();
            // policyInfos 根据skuCode 分组
            policyInfoMap = policyInfos.stream().collect(Collectors.groupingBy(CommonPolicyInfoResponse::getSkuCode));
        } catch (Exception e) {
            log.error("获取医生政策信息失败,param:{},e:{}", JSONUtil.toJsonStr(doctorPolicyInfoBySkuCodesRequest), e);
        }
        return policyInfoMap;
    }


    public VerifyDataResponse verifyCalculateData(VerifyDataRequest verifyDataRequest) {
        if (CollUtil.isEmpty(verifyDataRequest.getOrderSnList())) {
            log.info("计算结果校验入参失败 verifyDataRequest：{}", JSONUtil.toJsonStr(verifyDataRequest));
            return new VerifyDataResponse();
        }
        try {
            Result<VerifyDataResponse> result = calculateApi.verifyCalculateData(verifyDataRequest);
            if (null != result && result.isSuccess()) {
                log.info("计算结果校验 param:{}, result:{},", JSONUtil.toJsonStr(verifyDataRequest), result.getData());
                return result.getData();
            } else {
                log.error("计算结果校验 param:{}, result:{}", JSONUtil.toJsonStr(verifyDataRequest), result);
            }
        } catch (Exception e) {
            log.error("计算结果校验 param:{}", JSONUtil.toJsonStr(verifyDataRequest), e);
        }
        return new VerifyDataResponse();
    }

    /**
     * 获取医生药品政策信息
     *
     * @param requests
     * @return
     */
    public Map<Long, Map<String, DoctorTeamPolicyInfoResponse>> getDoctorTeamPolicyInfos(List<DoctorTeamPolicyInfoRequest> requests) {
        Map<Long, Map<String, DoctorTeamPolicyInfoResponse>> result = Maps.newHashMap();
        try {
            log.info("获取医生药品政策信息,入参:{}", requests);
            result = policyInfoApi.getDoctorTeamPolicyInfos(requests).getData();
        } catch (Exception e) {
            log.error("获取医生药品政策信息失败,param:{},e:{}", JSONUtil.toJsonStr(requests), e);
        }
        return result;
    }

}
