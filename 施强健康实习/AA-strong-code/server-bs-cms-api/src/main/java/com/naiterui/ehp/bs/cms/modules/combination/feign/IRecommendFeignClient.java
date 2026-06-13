package com.naiterui.ehp.bs.cms.modules.combination.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryEffectiveRateReq;
import com.drstrong.health.common.request.combination.*;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.combination.*;
import com.drstrong.health.common.vo.prescription.CombinationPrescriptionDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionOperationLogVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/12/31 14:05
 * @ClassName: IRecommendFeignClient
 * @Description : 组合方Feign
 */
@FeignClient(name = ServiceNameConstants.RECOMMEND, configuration = BusinessFeignClientsConfiguration.class)
public interface IRecommendFeignClient {

    /**
     * 保存修改组合方
     */
    @PostMapping("/inner/main/prescription/saveOrUpdate/combinationPrescription")
    void saveOrUpdateCombinationPrescription(@RequestBody SaveOrUpdateCombinationRequest request);

    /**
     * 分页查询组合方
     */
    @PostMapping("/inner/main/prescription/queryCombinationPage")
    Result<PageResult<CombinationPrescriptionInfoVO>> queryCombinationPage(@RequestBody QueryCombinationPrescriptionRequest request);

    /**
     * 单次/批量删除组合方
     */
    @PostMapping("/inner/main/prescription/delete/combinationPrescription")
    Result<BatchOperationPrescriptionResponse> deleteCombinationPrescription(@RequestBody DelCombinationRequest request);

    /**
     * 分页查询组合方操作日志
     */
    @PostMapping("/inner/main/prescription/queryCombinationOperationLogList")
    Result<PageResult<PrescriptionOperationLogVO>> queryCombinationOperationLogList(@RequestBody PrescriptionOperationLogRequest request);

    /**
     * 查询组合方详情
     */
    @GetMapping("/inner/main/prescription/queryCombinationPrescriptionDetail")
    Result<CombinationPrescriptionDetailVO> queryCombinationPrescriptionDetail(@RequestParam("combinationId") Long combinationId);

    /**
     * 查询组合方操作日志详情
     */
    @GetMapping("/inner/main/prescription/queryCombinationOperationLogDetail")
    Result<CombinationPrescriptionDetailVO> queryCombinationOperationLogDetail(@RequestParam("operationId") Long operationId);

    /**
     * 计算组合方药品总价
     */
    @PostMapping("/inner/main/prescription/calculateCombinationPrescriptionTotalPrice")
    Result<BigDecimal> calculateCombinationPrescriptionTotalPrice(@RequestBody CalculateCombinationTotalPriceRequest request);

    /**
     * 校验组合方下药品情况
     */
    @PostMapping("/inner/main/prescription/checkCombinationMedication")
    Result<CheckCombinationMedicationInfoVO> checkCombinationMedication(@RequestBody List<CombinationMedicationVO> combinationMedicationList);

    /**
     * 修改组合方使用状态
     */
    @PostMapping("/inner/main/prescription/updateCombinationUseStateByIds")
    Result<BatchOperationPrescriptionResponse> updateCombinationUseStateByIds(@RequestBody UpdateUseStateCombinationRequest request);

    /**
     * 校验组合方使用状态（是否可以使用）
     */
    @PostMapping("/inner/main/prescription/checkCombinationUseState")
    Result<Boolean> checkCombinationUseState(@RequestBody UpdateUseStateCombinationRequest request);

    /**
     * 查询所有的组合方详情Map
     */
    @GetMapping("/inner/main/prescription/getAllCombinationPrescription")
    Result<Map<Long, CombinationPrescriptionDetailVO>> getAllCombinationPrescription();

    /**
     * 查询所有的诊断
     */
    @PostMapping("/inner/main/prescription/getAllDiagnosisByStr")
    Result<Map<String, List<DiagnosisVO>>> getAllDiagnosisByStr(@RequestBody List<String> keyList);

    /**
     * 查询code对应的sku信息或者协定方信息
     */
    @PostMapping("/inner/main/prescription/getMapToPrescriptionOrSkuInfoVO")
    Result<Map<String, CheckPrescriptionOrSkuInfoVO>> getMapToPrescriptionOrSkuInfoVO(@RequestBody List<String> codeList);

    /**
     * 排序预览
     */
    @PostMapping("/inner/main/prescription/combination/recommended/list")
    Result<List<PrescriptionRecommendedVO>> combinationRecommendedList(@RequestBody @Valid PrescriptionRecommendedReq request);

    /**
     * 批量导入
     */
    @PostMapping("/inner/main/prescription/importCombinationPrescriptionExcel")
    Result<BatchOperationPrescriptionResponse> importCombinationPrescriptionExcel(@RequestBody List<ImportCombinationVO> list);

    /**
     * 修改推荐方使用状态+生效/失效
     */
    @PostMapping("/inner/main/prescription/updateUseStateAndEfficiencyStatus")
    void updateUseStateAndEfficiencyStatus(@RequestBody List<CombinationPrescriptionInfoVO> modifyStateList);


    @PostMapping("/inner/main/prescription/queryDiagnosisEffectiveRate")
    Result<List<EffectiveRateVO>> queryDiagnosisEffectiveRate(@RequestBody QueryEffectiveRateReq queryEffectiveRateReq);

    @PostMapping("/inner/main/prescription/queryMedicineEffectiveRate")
    Result<List<EffectiveRateVO>> queryMedicineEffectiveRate(@RequestBody List<String> skuCodes);

    @PostMapping("/inner/main/prescription/repairCombinationPrescription")
    Result<BatchOperationPrescriptionResponse> repairCombinationPrescription();

    @PostMapping("/inner/main/prescription/repairCombinationPrescriptionRecommend")
    Result<BatchOperationPrescriptionResponse> repairCombinationPrescriptionRecommend();

    @PostMapping("/inner/main/prescription/getCombinationDetailByName")
    Result<Map<String, CombinationPrescriptionDetailVO>> getCombinationDetailByName(@RequestBody List<String> nameList);
}
