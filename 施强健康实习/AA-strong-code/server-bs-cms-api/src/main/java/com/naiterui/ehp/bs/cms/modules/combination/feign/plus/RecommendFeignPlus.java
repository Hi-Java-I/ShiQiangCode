package com.naiterui.ehp.bs.cms.modules.combination.feign.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryEffectiveRateReq;
import com.drstrong.health.common.request.combination.CalculateCombinationTotalPriceRequest;
import com.drstrong.health.common.request.combination.DelCombinationRequest;
import com.drstrong.health.common.request.combination.QueryCombinationPrescriptionRequest;
import com.drstrong.health.common.request.combination.UpdateUseStateCombinationRequest;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.combination.*;
import com.drstrong.health.common.vo.prescription.CombinationPrescriptionDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionOperationLogVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.cms.modules.combination.feign.IRecommendFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Author Zan
 * @Create 2024/12/31 14:12
 * @ClassName: RecommendFeignPlus
 * @Description : 组合方远程调用Plus封装
 */
@Component
@Slf4j
public class RecommendFeignPlus {

    @Resource
    private IRecommendFeignClient combinationPrescriptionFeignClient;

    /**
     * 分页查询组合方
     *
     * @param request
     * @return
     */
    public PageResult<CombinationPrescriptionInfoVO> queryCombinationPage(QueryCombinationPrescriptionRequest request) {
        try {
            log.info("分页查询组合方 queryCombinationPage, request:{}", JSONObject.toJSONString(request));
            Result<PageResult<CombinationPrescriptionInfoVO>> result = combinationPrescriptionFeignClient.queryCombinationPage(request);
            if (result.isSuccess() && result.getData() != null) {
                log.info("分页查询组合方 queryCombinationPage success, result.size:{}", JSONObject.toJSONString(result.getData().getTotalCount()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("分页查询组合方 queryCombinationPage error, request:{}, e", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new PageResult<>();
    }

    /**
     * 单次/批量删除组合方
     *
     * @param request
     */
    public BatchOperationPrescriptionResponse deleteCombinationPrescription(DelCombinationRequest request) {
        try {
            log.info("单次/批量删除组合方 deleteCombinationPrescription 入参 request:{}", request);
            Result<BatchOperationPrescriptionResponse> result = combinationPrescriptionFeignClient.deleteCombinationPrescription(request);
            if (result.isSuccess() && result.getData() != null) {
                log.info("单次/批量删除组合方 deleteCombinationPrescription success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("单次/批量删除组合方 deleteCombinationPrescription error, request:{}, e", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new BatchOperationPrescriptionResponse(ObjectUtil.isNotEmpty(request.getCombinationIds()) ? request.getCombinationIds().size() : 0, 0);
    }

    /**
     * 查询组合方操作记录
     */
    public PageResult<PrescriptionOperationLogVO> queryCombinationOperationLogList(PrescriptionOperationLogRequest request) {
        try {
            log.info("分页查询组合方操作日志 queryOperationLogList, request:{}", JSONObject.toJSONString(request));
            Result<PageResult<PrescriptionOperationLogVO>> result = combinationPrescriptionFeignClient.queryCombinationOperationLogList(request);
            if (result.isSuccess() && result.getData() != null) {
                log.info("分页查询组合方操作日志 queryOperationLogList success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("分页查询组合方操作日志 queryOperationLogList error, request:{}, e", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new PageResult<>();
    }

    /**
     * 查询组合方详情
     */
    public CombinationPrescriptionDetailVO queryCombinationPrescriptionDetail(Long combinationId) {
        try {
            log.info("查询组合方详情 queryCombinationPrescriptionDetail, request:{}", JSONObject.toJSONString(combinationId));
            Result<CombinationPrescriptionDetailVO> result = combinationPrescriptionFeignClient.queryCombinationPrescriptionDetail(combinationId);
            if (result.isSuccess() && result.getData() != null) {
                log.info("查询组合方详情 queryCombinationPrescriptionDetail success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询组合方详情 queryCombinationPrescriptionDetail error, request:{}, e", JSONObject.toJSONString(combinationId), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new CombinationPrescriptionDetailVO();
    }

    /**
     * 查询组合方操作日志详情
     */
    public CombinationPrescriptionDetailVO queryCombinationOperationLogDetail(Long operationId) {
        try {
            log.info("查询组合方操作日志详情 queryCombinationOperationLogDetail, request:{}", JSONObject.toJSONString(operationId));
            Result<CombinationPrescriptionDetailVO> result = combinationPrescriptionFeignClient.queryCombinationOperationLogDetail(operationId);
            if (result.isSuccess() && result.getData() != null) {
                log.info("查询组合方操作日志详情 queryCombinationOperationLogDetail success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询组合方操作日志详情 queryCombinationOperationLogDetail error, request:{}, e", JSONObject.toJSONString(operationId), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new CombinationPrescriptionDetailVO();
    }

    public String calculateCombinationPrescriptionTotalPrice(CalculateCombinationTotalPriceRequest request) {
        BigDecimal bigDecimal = new BigDecimal(0);
        try {
            log.info("计算组合方药品总价 calculateCombinationPrescriptionTotalPrice, request:{}", JSONObject.toJSONString(request));
            Result<BigDecimal> result = combinationPrescriptionFeignClient.calculateCombinationPrescriptionTotalPrice(request);
            if (result.isSuccess() && result.getData() != null) {
                log.info("计算组合方药品总价 calculateCombinationPrescriptionTotalPrice success, result:{}", JSONObject.toJSONString(result.getData()));
                bigDecimal = result.getData();
            }
        } catch (Exception e) {
            log.error("计算组合方药品总价 calculateCombinationPrescriptionTotalPrice error, request:{}, e", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return BigDecimalUtil.F2Y(bigDecimal.longValue()) + "元";
    }

    public CheckCombinationMedicationInfoVO checkCombinationMedication(List<CombinationMedicationVO> combinationMedicationList) {
        try {
            log.info("查询组合方下药品情况 checkCombinationMedication, request:{}", JSONObject.toJSONString(combinationMedicationList));
            Result<CheckCombinationMedicationInfoVO> result = combinationPrescriptionFeignClient.checkCombinationMedication(combinationMedicationList);
            if (result.isSuccess() && result.getData() != null) {
                log.info("查询组合方下药品情况 checkCombinationMedication success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询组合方下药品情况 checkCombinationMedication error, request:{}, e", JSONObject.toJSONString(combinationMedicationList), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new CheckCombinationMedicationInfoVO();
    }

    public BatchOperationPrescriptionResponse updateCombinationUseStateByIds(UpdateUseStateCombinationRequest request) {
        try {
            log.info("单次/批量修改组合方使用状态 updateCombinationUseStateByIds 入参 request:{}", JSONObject.toJSONString(request));
            Result<BatchOperationPrescriptionResponse> result = combinationPrescriptionFeignClient.updateCombinationUseStateByIds(request);
            if (result.isSuccess() && result.getData() != null) {
                log.info("单次/批量修改组合方使用状态 updateCombinationUseStateByIds success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("单次/批量修改组合方使用状态 updateCombinationUseStateByIds error, request:{}, e", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new BatchOperationPrescriptionResponse(ObjectUtil.isNotEmpty(request.getCombinationIds()) ? request.getCombinationIds().size() : 0, 0);
    }

    public Boolean checkCombinationUseState(UpdateUseStateCombinationRequest request) {
        Boolean b = Boolean.FALSE;
        try {
            log.info("校验组合方使用状态（是否可以使用） checkCombinationUseState, request:{}", JSONObject.toJSONString(request));
            Result<Boolean> result = combinationPrescriptionFeignClient.checkCombinationUseState(request);
            if (result.isSuccess() && result.getData() != null) {
                log.info("校验组合方使用状态（是否可以使用） checkCombinationUseState success, result:{}", JSONObject.toJSONString(result.getData()));
                b = result.getData();
            }
        } catch (Exception e) {
            log.error("校验组合方使用状态（是否可以使用） checkCombinationUseState error, request:{}, e", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return b;
    }

    public Map<Long, CombinationPrescriptionDetailVO> getAllCombinationPrescription() {
        try {
            Result<Map<Long, CombinationPrescriptionDetailVO>> result = combinationPrescriptionFeignClient.getAllCombinationPrescription();
            if (result.isSuccess() && result.getData() != null) {
                log.info("查询所有组合方Map getAllCombinationPrescription success, result.size:{}", result.getData().size());
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询所有组合方Map getAllCombinationPrescription error, e:{}", JSONObject.toJSONString(e));
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Maps.newHashMap();
    }

    public Map<String, CombinationPrescriptionDetailVO> getCombinationDetailByName(List<String> nameList) {
        log.info("查询所有组合方Map getCombinationDetailByName request:{}", nameList);
        try {
            Result<Map<String, CombinationPrescriptionDetailVO>> result = combinationPrescriptionFeignClient.getCombinationDetailByName(nameList);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询所有组合方Map getCombinationDetailByName error, e:{}", JSONObject.toJSONString(e));
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Maps.newHashMap();
    }

    public Map<String, List<DiagnosisVO>> getAllDiagnosisByStr(List<String> keyList) {
        try {
            log.info("查询所有诊断Map getAllDiagnosisByStr, keyList:{}", keyList);
            Result<Map<String, List<DiagnosisVO>>> result = combinationPrescriptionFeignClient.getAllDiagnosisByStr(keyList);
            if (result.isSuccess() && result.getData() != null) {
                log.info("查询所有诊断Map getAllDiagnosisByStr success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询所有诊断Map getAllDiagnosisByStr error, e", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Maps.newHashMap();
    }

    public Map<String, CheckPrescriptionOrSkuInfoVO> getMapToPrescriptionOrSkuInfoVO(List<String> codeList) {
        try {
            log.info("查询对应code的sku信息或者协定方信息 getMapToPrescriptionOrSkuInfoVO, codeList:{}", codeList);
            Result<Map<String, CheckPrescriptionOrSkuInfoVO>> result = combinationPrescriptionFeignClient.getMapToPrescriptionOrSkuInfoVO(codeList);
            if (result.isSuccess() && result.getData() != null) {
                log.info("查询对应code的sku信息或者协定方信息 getMapToPrescriptionOrSkuInfoVO success, result:{}", result.getData());
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询对应code的sku信息或者协定方信息 getMapToPrescriptionOrSkuInfoVO error, e", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Maps.newHashMap();
    }

    public List<PrescriptionRecommendedVO> combinationRecommendedList(PrescriptionRecommendedReq request) {
        try {
            log.info("推荐方库排序预览 combinationRecommendedList, request:{}", JSONObject.toJSONString(request));
            Result<List<PrescriptionRecommendedVO>> result = combinationPrescriptionFeignClient.combinationRecommendedList(request);
            if (result.isSuccess() && result.getData() != null) {
                log.info("推荐方库排序预览 combinationRecommendedList success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("推荐方库排序预览 combinationRecommendedList error, request:{}, e", JSONObject.toJSONString(request), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Lists.newArrayList();
    }

    public BatchOperationPrescriptionResponse importCombinationPrescriptionExcel(List<ImportCombinationVO> list) {
        try {
            Result<BatchOperationPrescriptionResponse> result = combinationPrescriptionFeignClient.importCombinationPrescriptionExcel(list);
            if (result.isSuccess() && result.getData() != null) {
                log.info("批量导入组合方(新增/修改) importCombinationPrescriptionExcel success, result:{}", JSONObject.toJSONString(result.getData()));
                return result.getData();
            }
        } catch (Exception e) {
            log.error("批量导入组合方(新增/修改) importCombinationPrescriptionExcel error, e", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new BatchOperationPrescriptionResponse(CollectionUtil.isEmpty(list) ? 0 : list.size(), 0);

    }
    public List<EffectiveRateVO> queryDiagnosisEffectiveRate(QueryEffectiveRateReq queryEffectiveRateReq) {
        log.info("查询诊断的有效率信息 queryDiagnosisEffectiveRate queryEffectiveRateReq:{}", JSONObject.toJSONString(queryEffectiveRateReq));
        try {
            Result<List<EffectiveRateVO>> result = combinationPrescriptionFeignClient.queryDiagnosisEffectiveRate(queryEffectiveRateReq);
            return Optional.ofNullable(result).map(Result::getData).orElse(Collections.emptyList());
        } catch (Exception e) {
            log.error("查询诊断的有效率信息 queryDiagnosisEffectiveRate error, e:", e);
        }
        return Lists.newArrayList();
    }

    public List<EffectiveRateVO> queryMedicineEffectiveRate(List<String> skuCodes){
        log.info("查询药品的有效率信息 queryMedicineEffectiveRate skuCodes:{}", JSONObject.toJSONString(skuCodes));
        try {
            Result<List<EffectiveRateVO>> result = combinationPrescriptionFeignClient.queryMedicineEffectiveRate(skuCodes);
            return Optional.ofNullable(result).map(Result::getData).orElse(Collections.emptyList());
        } catch (Exception e) {
            log.error("查询药品的有效率信息 queryMedicineEffectiveRate error, e:", e);
            return Collections.emptyList();
        }

    }
}
