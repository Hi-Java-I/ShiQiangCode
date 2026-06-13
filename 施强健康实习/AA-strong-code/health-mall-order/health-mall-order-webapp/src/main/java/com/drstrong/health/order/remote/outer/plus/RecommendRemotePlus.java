package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.dto.recommend.WesternMedicationDrugCycleDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOnlineReq;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanReq;
import com.drstrong.health.common.request.prescription.QueryAgreementRequest;
import com.drstrong.health.common.response.prescription.AgreementPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.recom.WesternMedicationDrugCycleVO;
import com.drstrong.health.order.feign.IRecommendFeignClient;
import com.drstrong.health.order.model.dto.MedicationDiagnosisDTO;
import com.drstrong.health.order.model.old.DrMedicationRecomDiagnosis;
import com.drstrong.health.order.model.old.PrescriptionInstanceRelation;
import com.drstrong.health.order.model.old.RecommendInfoVO;
import com.drstrong.health.order.model.vo.OrderMedicationRecomDrugCycleVO;
import com.drstrong.health.order.remote.outer.PrescriptionRemoteService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/12/27 17:04
 */
@Component
@Slf4j
public class RecommendRemotePlus {

    @Resource
    private IRecommendFeignClient recommendFeignClient;

    @Autowired
    private PrescriptionRemoteService prescriptionRemoteService;

    public Map<Long, PrescriptionSimpleInstanceBO> getByInstantIds(Set<Long> instanceIdList) {
        return getByInstantIds(Lists.newArrayList(instanceIdList));
    }

    public Map<Long, PrescriptionSimpleInstanceBO> getByInstantIds(List<Long> instanceIdList) {
        if (CollUtil.isEmpty(instanceIdList)) {
            return Maps.newHashMap();
        }

        try {
            Result<Map<Long, PrescriptionSimpleInstanceBO>> result = recommendFeignClient.getByInstantIds(instanceIdList);
            if (null != result && result.isSuccess()) {
                log.info("调用查询推荐简易处方信息成功， param:{}, result:{}", instanceIdList, result);
                return result.getData();
            } else {
                log.error("调用查询推荐简易处方信息失败， param:{}, result:{}", instanceIdList, result);
                return Maps.newHashMap();
            }
        } catch (Exception e) {
            log.error("查询推荐简易信息失败,请求的参数为:{}", JSONUtil.toJsonStr(instanceIdList), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<String, Long> queryConsultIdByInstanceId(List<String> instanceSnList) {
        if (CollUtil.isEmpty(instanceSnList)) {
            return Maps.newHashMap();
        }
        try {
            Result<Map<String, Long>> result = recommendFeignClient.queryConsultIdByInstanceId(instanceSnList);
            if (null != result && result.isSuccess()) {
                log.info("查询处方问诊ID信息,param:{}, result:{}", instanceSnList, result);
                return result.getData();
            } else {
                log.error("查询处方问诊ID信息失败， param:{}, result:{}", instanceSnList, result);
                return Maps.newHashMap();
            }
        } catch (Exception e) {
            log.error("查询处方问诊ID信息失败,请求的参数为:{}", JSONUtil.toJsonStr(instanceSnList), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 根据协定方方号、编码、处方编号查询关联处方信息
     *
     * @param queryAgreementRequest
     * @return
     */
    public List<AgreementPrescriptionResponse> queryByAgreementRequest(QueryAgreementRequest queryAgreementRequest) {
        try {
            Result<List<AgreementPrescriptionResponse>> result = prescriptionRemoteService.queryByAgreementRequest(queryAgreementRequest);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.queryByAgreementRequest success,请求的参数为:{}, result:{}", JSONUtil.toJsonStr(queryAgreementRequest), result);
                return result.getData();
            } else {
                log.error("invoke RecommendRemotePlus.queryByAgreementRequest error,请求的参数为:{}, result:{}", JSONUtil.toJsonStr(queryAgreementRequest), result);
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.queryByAgreementRequest error,请求的参数为:{}，异常:{}", JSONUtil.toJsonStr(queryAgreementRequest), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 通过处方编号批量查询
     *
     * @param prescriptionSnList
     * @return
     */
    public Map<String, ChinesePrescriptionInfoVO> getMapByPrescriptionSnList(List<String> prescriptionSnList) {
        log.info("查询中药处方扩展信息远程接口，入参prescriptionSnList = {}", prescriptionSnList);
        if (CollUtil.isEmpty(prescriptionSnList)) {
            return Maps.newHashMap();
        }
        Map<String, ChinesePrescriptionInfoVO> map = recommendFeignClient.getMapByPrescriptionSnList(prescriptionSnList);
        log.info("查询中药处方扩展信息远程接口，结果prescriptionSnList = {}", map);
        return map;
    }

    public List<String> getBusinessByScene(String businessScene) {
        try {
            Result<List<String>> result = recommendFeignClient.getBusinessByScene(businessScene);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.getBusinessByScene  businessScene success,请求的参数为:{}, result:{}", businessScene, result);
                return result.getData();
            } else {
                log.error("invoke RecommendRemotePlus.getBusinessByScene  businessScene error,请求的参数为:{}, result:{}", businessScene, result);
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.getBusinessByScene  businessScene error,请求的参数为:{}，异常:{}", businessScene, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PrescriptionInstanceRelation queryByInstanceSn(String instanceSn) {
        try {
            Result<PrescriptionInstanceRelation> result = recommendFeignClient.queryByInstanceSn(instanceSn);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.queryByInstanceSn  instanceSn success,请求的参数为:{}, result:{}", instanceSn, result);
                return result.getData();
            } else {
                log.error("invoke RecommendRemotePlus.queryByInstanceSn  instanceSn error,请求的参数为:{}, result:{}", instanceSn, result);
                return null;
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.queryByInstanceSn  instanceSn error,请求的参数为:{}，异常:{}", instanceSn, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<DrMedicationRecomDiagnosis> listDiagnosisBySerialNumber(MedicationDiagnosisDTO medicationDiagnosisDTO) {
        try {
            Result<List<DrMedicationRecomDiagnosis>> result = recommendFeignClient.listDiagnosisBySerialNumber(medicationDiagnosisDTO);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.listDiagnosisBySerialNumber medicationDiagnosisDTO success,请求的参数为:{}, result:{}", medicationDiagnosisDTO, result);
                return result.getData();
            } else {
                log.error("invoke RecommendRemotePlus.listDiagnosisBySerialNumber medicationDiagnosisDTO error,请求的参数为:{}, result:{}", medicationDiagnosisDTO, result);
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.listDiagnosisBySerialNumber medicationDiagnosisDTO error,请求的参数为:{}，异常:{}", medicationDiagnosisDTO, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<OrderMedicationRecomDrugCycleVO> getMedicationDrugCycleBySerialNumbers(List<String> serialNumbers) {
        try {
            Result<List<OrderMedicationRecomDrugCycleVO>> result = recommendFeignClient.getMedicationDrugCycleBySerialNumbers(serialNumbers);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.getMedicationDrugCycleBySerialNumbers serialNumbers success,请求的参数为:{}, result:{}", serialNumbers, result);
                return result.getData();
            } else {
                log.error("invoke RecommendRemotePlus.getMedicationDrugCycleBySerialNumbers serialNumbers error,请求的参数为:{}, result:{}", serialNumbers, result);
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.getMedicationDrugCycleBySerialNumbers serialNumbers error,请求的参数为:{}，异常:{}", serialNumbers, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<WesternMedicationDrugCycleVO> getWesternMedicationDrugCycle(List<WesternMedicationDrugCycleDTO> cycleDTOList) {
        try {
            Result<List<WesternMedicationDrugCycleVO>> result = recommendFeignClient.getWesternMedicationDrugCycle(cycleDTOList);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.getWesternMedicationDrugCycle cycleDTOList success,请求的参数为:{}, result:{}", cycleDTOList, result);
                return result.getData();
            } else {
                log.error("invoke RecommendRemotePlus.getWesternMedicationDrugCycle serialNumbers error,请求的参数为:{}, result:{}", cycleDTOList, result);
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.getWesternMedicationDrugCycle serialNumbers error,请求的参数为:{}，异常:{}", cycleDTOList, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void onlineSignMedicationCyclePlan(List<MedicationCyclePlanReq> reqs) {
        try {
            if (CollectionUtil.isEmpty(reqs)) {
                log.error("invoke RecommendRemotePlus.onlineSignMedicationCyclePlan reqs is empty");
                return;
            }
            log.info("invoke RecommendRemotePlus.onlineSignMedicationCyclePlan reqs:{}", reqs);
            Result<Void> result = recommendFeignClient.onlineSignMedicationCyclePlan(reqs);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.onlineSignMedicationCyclePlan success,请求的参数为:{}, result:{}", reqs, result);
            } else {
                log.error("invoke RecommendRemotePlus.onlineSignMedicationCyclePlan error,请求的参数为:{}, result:{}", reqs, result);
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.medicationDiagnosisDTO error,请求的参数为:{}，异常:{}", reqs, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void handleOnlineMedicationCyclePlanPurchase(List<MedicationCyclePlanOnlineReq> reqs) {
        try {
            if (CollectionUtil.isEmpty(reqs)) {
                log.error("invoke RecommendRemotePlus.handleOnlineMedicationCyclePlanPurchase reqs is empty");
                return;
            }
            log.info("invoke RecommendRemotePlus.handleOnlineMedicationCyclePlanPurchase reqs:{}", reqs);
            Result<Void> result = recommendFeignClient.handleOnlineMedicationCyclePlanPurchase(reqs);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.handleOnlineMedicationCyclePlanPurchase success,请求的参数为:{}, result:{}", reqs, result);
            } else {
                log.error("invoke RecommendRemotePlus.handleOnlineMedicationCyclePlanPurchase error,请求的参数为:{}, result:{}", reqs, result);
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.handleOnlineMedicationCyclePlanPurchase error,请求的参数为:{}，异常:{}", reqs, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<String, List<PrescriptionSimpleInstanceBO>> querySimpleByParentSn(List<String> parentSnList) {
        try {
            if (CollectionUtil.isEmpty(parentSnList)) {
                log.error("invoke RecommendRemotePlus.querySimpleByParentSn reqs is empty");
                return Maps.newHashMap();
            }
            log.info("invoke RecommendRemotePlus.querySimpleByParentSn reqs:{}", parentSnList);
            Result<Map<String, List<PrescriptionSimpleInstanceBO>>> result = recommendFeignClient.querySimpleByParentSn(parentSnList);
            if (Objects.nonNull(result) && result.isSuccess()) {
                log.info("invoke RecommendRemotePlus.querySimpleByParentSn success,请求的参数为:{}, result:{}", parentSnList, result);
                return result.getData();
            } else {
                log.error("invoke RecommendRemotePlus.querySimpleByParentSn error,请求的参数为:{}, result:{}", parentSnList, result);
            }
        } catch (Exception e) {
            log.error("invoke RecommendRemotePlus.querySimpleByParentSn error,请求的参数为:{}，异常:{}", parentSnList, e);
        }
        return Maps.newHashMap();
    }

}
