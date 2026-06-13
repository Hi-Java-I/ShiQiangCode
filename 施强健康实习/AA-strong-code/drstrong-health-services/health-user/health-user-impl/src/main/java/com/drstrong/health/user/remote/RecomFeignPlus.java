package com.drstrong.health.user.remote;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleInfoDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleQueryDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.common.vo.ConvertDiagnosisDataVO;
import com.drstrong.health.common.vo.combination.CheckPrescriptionOrSkuInfoVO;
import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.user.feign.RecomFeginClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @ClassName RecomFeignPlus
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/6 11:33
 */
@Component
@Slf4j
public class RecomFeignPlus {

    @Resource
    private RecomFeginClient recomFegin;

    /**
     * 根据查询条件查询用药周期
     *
     * @param medicationCycleQueryDTO
     * @return
     */
    public List<MedicationCycleInfoDTO> queryMedicationCycleByConditon(MedicationCycleQueryDTO medicationCycleQueryDTO) {
        try {
            Result<List<MedicationCycleInfoDTO>> result = recomFegin.queryMedicationCycleByConditon(medicationCycleQueryDTO);
            log.info("[recommend服务调用:queryMedicationCycleByConditon]入参：{}，返参：{}", JSON.toJSONString(medicationCycleQueryDTO), JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[recommend服务调用异常:queryMedicationCycleByConditon]入参：{}", JSON.toJSONString(medicationCycleQueryDTO), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 获取处方信息
     *
     * @param serialNumbers
     * @return
     */
    public List<MedicationRecommendDTO> getRecommendBySerialNumbers(List<String> serialNumbers) {
        try {
            Result<List<MedicationRecommendDTO>> result = recomFegin.getRecommendBySerialNumbers(serialNumbers);
            log.info("[recommend服务调用:getRecommendBySerialNumbers]入参：{}，返参：{}", JSON.toJSONString(serialNumbers), JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecommendBySerialNumbers]入参：{}", JSON.toJSONString(serialNumbers), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 根据查询条件查询用药周期 - 创建时间查区间数据
     *
     * @param medicationCycleQueryDTO
     * @return
     */
    public List<MedicationCycleInfoDTO> queryMedicationCycleByConditonList(MedicationCycleQueryDTO medicationCycleQueryDTO) {
        try {
            Result<List<MedicationCycleInfoDTO>> result = recomFegin.queryMedicationCycleByConditonList(medicationCycleQueryDTO);
            log.info("[recommend服务调用:queryMedicationCycleByConditonList]入参：{}，返参：{}", JSON.toJSONString(medicationCycleQueryDTO), JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[recommend服务调用异常:queryMedicationCycleByConditonList]入参：{}", JSON.toJSONString(medicationCycleQueryDTO), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Result<Void> patientReceivePrescription(PatientCommonHandleReq req) {
        log.info("[recommend服务调用:patientReceivePrescription]入参：{}", JSON.toJSONString(req));
        try {
            Result<Void> result = recomFegin.patientReceivePrescription(req);
            log.info("[recommend服务调用:patientReceivePrescription]入参：{}，返参：{}", JSON.toJSONString(req), JSON.toJSONString(result));
            return result;
        } catch (Exception e) {
            log.error("[recommend服务调用异常:queryMedicationCycleByConditonList]入参：{}", JSON.toJSONString(req), e);
            return Result.failed(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Result<Void> margeAdvanceMedicalRecord(List<Long> accompanyPatientsRecordIds) {
        log.info("[recommend服务调用margeAdvanceMedicalRecord:{}]", accompanyPatientsRecordIds);
        try {
            Result<Void> result = recomFegin.margeAdvanceMedicalRecord(accompanyPatientsRecordIds);
            log.info("[recommend服务调用margeAdvanceMedicalRecord返回结果:{}]", JSONObject.toJSONString(result));
            if (!result.isSuccess()) {
                log.error("[recommend服务调用margeAdvanceMedicalRecord异常:{}]", result);
                return Result.failed(result.getMsg());
            }
            return result;
        } catch (Exception e) {
            log.error("recommend服务调用margeAdvanceMedicalRecord异常，e:", e);
            return Result.failed(e.getMessage());
        }
    }

    public List<AmrRelationPrescriptionVO> getPrescriptionSnListByAccompanyPatientsRecordIds(List<Long> existAccompanyIds) {
        log.info("[recommend服务调用getPrescriptionSnListByAccompanyPatientsRecordIds:{}]", existAccompanyIds);
        try {
            Result<List<AmrRelationPrescriptionVO>> result = recomFegin.getPrescriptionSnListByAccompanyPatientsRecordIds(existAccompanyIds);
            log.info("[recommend服务调用getPrescriptionSnListByAccompanyPatientsRecordIds返回结果:{}]", JSONObject.toJSONString(result));
            if (!result.isSuccess()) {
                log.error("[recommend服务调用getPrescriptionSnListByAccompanyPatientsRecordIds异常:{}]", result);
            }
            return Optional.of(result).map(Result::getData).orElse(Lists.newArrayList());
        }catch (Exception e){
            log.error("recommend服务调用getPrescriptionSnListByAccompanyPatientsRecordIds异常，e:", e);
            return Lists.newArrayList();
        }
    }

    public List<PrescriptionInstanceRelationResponse> queryParentByInstanceSns(Set<String> instanceSns){
        try {
            if (CollectionUtil.isEmpty(instanceSns)) {
                return Lists.newArrayList();
            }
            Result<List<PrescriptionInstanceRelationResponse>> result = recomFegin.queryParentByInstanceSns(instanceSns);
            if (!result.isSuccess() || Objects.isNull(result.getData())){
                return null;
            }
            return result.getData();
        }catch (Exception e){
            log.error("[recommend服务调用异常:queryByInstanceSn]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<String, Long> batchQueryParentSnTime(Set<String> instanceSns){
        try {
            if (CollectionUtil.isEmpty(instanceSns)) {
                return new HashMap<>();
            }
            Result<Map<String, Long>> result = recomFegin.batchQueryParentSnTime(instanceSns);
            if (!result.isSuccess() || Objects.isNull(result.getData())){
                return new HashMap<>();
            }
            return result.getData();
        }catch (Exception e){
            log.error("[recommend服务调用异常:batchQueryParentSnTime]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<String, CheckPrescriptionOrSkuInfoVO> getPrescriptionInfoOrSkuInfoMap(List<String> codeList){
        log.info("查询code对应的sku信息或者协定方信息入参 codeList:{}", codeList);
        try {
            Result<Map<String, CheckPrescriptionOrSkuInfoVO>> result = recomFegin.getPrescriptionInfoOrSkuInfoMap(codeList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询code对应的sku信息或者协定方信息 报错 codeList:{}, e:", codeList, e);
        }
        return null;
    }

    public List<SimpleAdvanceMedicalRecordInfoVO> getAdvanceByScaleResultIds(List<Long> scaleResultIds){
        if (CollectionUtil.isEmpty(scaleResultIds)) {
            return Lists.newArrayList();
        }
        log.info("根据量表结果ID获取预病历信息入参 scaleResultIds:{}", scaleResultIds);
        try {
            Result<List<SimpleAdvanceMedicalRecordInfoVO>> result = recomFegin.getAdvanceByScaleResultIds(scaleResultIds);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据量表结果ID获取预病历信息 报错 scaleResultIds:{}, e:", scaleResultIds, e);
        }
        return Lists.newArrayList();
    }

    public Boolean checkCombinationStatus(List<Long> combinationIdList){
        log.info("校验推荐方状态及其药品状态入参 combinationIdList:{}", combinationIdList);
        try {
            Result<Boolean> result = recomFegin.checkCombinationStatus(combinationIdList);
            if (ObjectUtil.isNull(result) || ObjectUtil.isNull(result.getData()) || !result.isSuccess()) {
                log.error("校验推荐方状态及其药品状态失败 combinationIdList:{}", combinationIdList);
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("校验推荐方状态及其药品状态报错 combinationIdList:{}, e:", combinationIdList, e);
        }
        return null;
    }

    public List<PrescriptionInstanceRelationResponse> listByInstanceSnList(Set<String> instanceSnList){
        if (CollectionUtil.isEmpty(instanceSnList)) {
            return Lists.newArrayList();
        }
        log.info("查询处方实例关系信息入参 instanceSnList:{}", instanceSnList);
        try {
            Result<List<PrescriptionInstanceRelationResponse>> result = recomFegin.listByInstanceSnList(instanceSnList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("查询处方实例关系信息失败 instanceSnList:{}", instanceSnList);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询处方实例关系信息报错 instanceSnList:{}, e:", instanceSnList, e);
        }
        return Lists.newArrayList();
    }

    public Map<String, DiagnosisVO> convertDiagnosisData(ConvertDiagnosisDataVO convertDiagnosisDataVO){
        if (ObjectUtil.isNull(convertDiagnosisDataVO)) {
            return Maps.newHashMap();
        }
        log.info("转换诊断or证型数据入参 convertDiagnosisDataVO:{}", convertDiagnosisDataVO);
        try {
            Result<Map<String, DiagnosisVO>> result = recomFegin.convertDiagnosisData(convertDiagnosisDataVO);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("转换诊断or证型数据失败 convertDiagnosisDataVO:{}", convertDiagnosisDataVO);
                return Maps.newHashMap();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("转换诊断or证型数据报错 convertDiagnosisDataVO:{}, e:", convertDiagnosisDataVO, e);
        }
        return Maps.newHashMap();
    }
}
