package com.naiterui.ehp.bs.recommend.controller.inner;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryEffectiveRateReq;
import com.drstrong.health.common.request.combination.*;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.combination.*;
import com.drstrong.health.common.vo.prescription.ChineseCustomPrescriptionQueryVO;
import com.drstrong.health.common.vo.prescription.CombinationPrescriptionDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionOperationLogVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.AdsHuihuiEffectResultStatService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.sub.ChineseCustomPrescriptionSubVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/12/31 14:07
 * @ClassName: InnerCombinationPrescriptionController
 * @Description : 组合方内部类
 */
@RestController
@RequestMapping("/inner/main/prescription")
@Slf4j
public class InnerCombinationPrescriptionController {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private ICombinationPrescriptionV2Service combinationPrescriptionV2Service;

    @Resource
    private AdsHuihuiEffectResultStatService adsHuihuiEffectResultStatService;

    @ApiOperation(value = "保存(批量)、修改组合方", httpMethod = "POST")
    @PostMapping("/saveOrUpdate/combinationPrescription")
    public Result<Void> saveOrUpdateCombinationPrescription(@RequestBody SaveOrUpdateCombinationRequest request) {
        combinationPrescriptionService.saveOrUpdateCombinationPrescription(request);
        return Result.success();
    }

    @ApiOperation(value = "分页查询组合方", httpMethod = "POST")
    @PostMapping("/queryCombinationPage")
    public Result<PageResult<CombinationPrescriptionInfoVO>> queryCombinationPage(@RequestBody QueryCombinationPrescriptionRequest request) {
        return Result.success(combinationPrescriptionService.queryCombinationPage(request));
    }

    @ApiOperation(value = "单次/批量删除组合方", httpMethod = "POST")
    @PostMapping("/delete/combinationPrescription")
    public Result<BatchOperationPrescriptionResponse> deleteCombinationPrescription(@RequestBody DelCombinationRequest request) {
        return Result.success(combinationPrescriptionService.deleteCombinationPrescription(request));
    }

    @ApiOperation(value = "查询组合方详情接口", httpMethod = "GET")
    @GetMapping("/queryCombinationPrescriptionDetail")
    public Result<CombinationPrescriptionDetailVO> queryCombinationPrescriptionDetail(@RequestParam("combinationId") Long combinationId) {
        return Result.success(combinationPrescriptionService.selectCombinationPrescriptionDetail(combinationId));
    }

    @ApiOperation(value = "分页查询组合方操作日志", httpMethod = "POST")
    @PostMapping("/queryCombinationOperationLogList")
    public Result<PageResult<PrescriptionOperationLogVO>> queryCombinationOperationLogList(@RequestBody PrescriptionOperationLogRequest request) {
        return Result.success(combinationPrescriptionService.queryCombinationOperationLogList(request));
    }

    @ApiOperation(value = "查询组合方操作日志详情", httpMethod = "GET")
    @GetMapping("/queryCombinationOperationLogDetail")
    public Result<CombinationPrescriptionDetailVO> queryCombinationOperationLogDetail(@RequestParam("operationId") Long operationId) {
        return Result.success(combinationPrescriptionService.queryCombinationOperationLogDetail(operationId));
    }

    @ApiOperation(value = "计算组合方药品总价", httpMethod = "POST")
    @PostMapping("/calculateCombinationPrescriptionTotalPrice")
    public Result<BigDecimal> calculateCombinationPrescriptionTotalPrice(@RequestBody CalculateCombinationTotalPriceRequest request) {
        return Result.success(combinationPrescriptionService.calculateCombinationPrescriptionTotalPrice(request));
    }

    @ApiOperation(value = "校验组合方下药品情况", httpMethod = "POST")
    @PostMapping("/checkCombinationMedication")
    public Result<CheckCombinationMedicationInfoVO> checkCombinationMedication(@RequestBody List<CombinationMedicationVO> combinationMedicationList) {
        return Result.success(combinationPrescriptionService.checkCombinationMedication(combinationMedicationList));
    }

    @ApiOperation(value = "修改组合方使用状态", httpMethod = "POST")
    @PostMapping("/updateCombinationUseStateByIds")
    public Result<BatchOperationPrescriptionResponse> updateCombinationUseStateByIds(@RequestBody UpdateUseStateCombinationRequest request) {
        return Result.success(combinationPrescriptionService.updateCombinationUseStateByIds(request));
    }

    @ApiOperation(value = "查询所有的组合方详情Map", httpMethod = "GET")
    @GetMapping("/getAllCombinationPrescription")
    public Result<Map<Long, CombinationPrescriptionDetailVO>> getAllCombinationPrescription() {
        return Result.success(combinationPrescriptionService.getAllCombinationPrescription());
    }

    @ApiOperation(value = "查询组合方详情Map(根据名称)", httpMethod = "POST")
    @PostMapping("/getCombinationDetailByName")
    public Result<Map<String, CombinationPrescriptionDetailVO>> getCombinationDetailByName(@RequestBody List<String> nameList) {
        return Result.success(combinationPrescriptionService.getCombinationDetailByName(nameList));
    }

    @ApiOperation(value = "查询所有的诊断（包括中西）", httpMethod = "GET")
    @PostMapping("/getAllDiagnosisByStr")
    public Result<Map<String, List<DiagnosisVO>>> getAllDiagnosisByStr(@RequestBody List<String> keyList) {
        return Result.success(combinationPrescriptionService.getAllDiagnosisByStr(keyList));
    }

    @ApiOperation(value = "查询code对应的sku信息或者协定方信息", httpMethod = "POST")
    @PostMapping("/getMapToPrescriptionOrSkuInfoVO")
    public Result<Map<String, CheckPrescriptionOrSkuInfoVO>> getMapToPrescriptionOrSkuInfoVO(@RequestBody List<String> codeList) {
        return Result.success(combinationPrescriptionService.getMapToPrescriptionOrSkuInfoVO(codeList));
    }

    @ApiOperation(value = "查询code对应的sku信息或者协定方信息（效率快，参数少）", httpMethod = "POST")
    @PostMapping("/getPrescriptionInfoOrSkuInfoMap")
    public Result<Map<String, CheckPrescriptionOrSkuInfoVO>> getPrescriptionInfoOrSkuInfoMap(@RequestBody List<String> codeList) {
        return Result.success(combinationPrescriptionService.getPrescriptionInfoOrSkuInfoMap(codeList));
    }

    @ApiOperation(value = "排序预览", httpMethod = "POST")
    @PostMapping("/combination/recommended/list")
    public Result<List<PrescriptionRecommendedVO>> combinationRecommendedList(@RequestBody @Valid PrescriptionRecommendedReq request) {
        return Result.success(combinationPrescriptionV2Service.combinationRecommendedListToCMS(request));
    }

    @ApiOperation(value = "批量导入", httpMethod = "POST")
    @PostMapping("/importCombinationPrescriptionExcel")
    public Result<BatchOperationPrescriptionResponse> importCombinationPrescriptionExcel(@RequestBody List<ImportCombinationVO> list) {
        return Result.success(combinationPrescriptionService.importCombinationPrescriptionExcel(list));
    }

    @ApiOperation(value = "销售端-分页搜索组合方列表", httpMethod = "POST")
    @PostMapping("/sale/combination/list")
    public Result<PageResult<CombinationPrescriptionInfoVO>> saleCombinationList(@RequestBody CombinationPrescriptionListReq request) {
        return Result.success(combinationPrescriptionService.saleCombinationList(request));
    }

    @ApiOperation("修改推荐方使用状态+生效/失效")
    @PostMapping("/updateUseStateAndEfficiencyStatus")
    public void updateUseStateAndEfficiencyStatus(@RequestBody List<CombinationPrescriptionInfoVO> modifyStateList) {
        combinationPrescriptionService.updateUseStateAndEfficiencyStatus(modifyStateList);
    }

    @ApiOperation("cms-根据诊断查询药品有效率和治愈率")
    @PostMapping("/queryDiagnosisEffectiveRate")
    public Result<List<EffectiveRateVO>> queryDiagnosisEffectiveRate(@RequestBody QueryEffectiveRateReq queryEffectiveRateReq) {
        return Result.success(adsHuihuiEffectResultStatService.selectDiagnosisEffectiveRate(queryEffectiveRateReq));
    }

    @ApiOperation("cms-根据查询药品有效率和治愈率")
    @PostMapping("/queryMedicineEffectiveRate")
    Result<List<EffectiveRateVO>> queryMedicineEffectiveRate(@RequestBody List<String> skuCodes){
        return Result.success(adsHuihuiEffectResultStatService.selectMedicineEffectiveRate(skuCodes));
    }

    @ApiOperation("空中药房—搜索查询推荐方")
    @PostMapping("/air-pharmacy/searchCombinationPrescriptionPage")
    public ResponseVO<PageResult<PrescriptionRecommendedVO>> searchCombinationPrescriptionPageByAirPharmacy(@RequestBody PrescriptionRecommendedReq prescriptionRecommendedReq) {
        if (ObjectUtil.isNull(prescriptionRecommendedReq.getCurrentRoleId())) {
            prescriptionRecommendedReq.setCurrentRoleId(UserUtil.getRole());
        }
        return PublicService.returnResponseVO(PageUtil.newPageResult(combinationPrescriptionV2Service.searchCombinationPrescriptionPageByAirPharmacy(prescriptionRecommendedReq)));
    }

    @ApiOperation("空中药房/智能处方—判断当前搜索类型")
    @GetMapping("/air-pharmacy/getSearchTypeByKey")
    public ResponseVO<Integer> getSearchTypeByKeyAndAirPharmacy(@RequestParam("searchKey") String searchKey) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, combinationPrescriptionService.getSearchTypeByKeyAndAirPharmacy(searchKey));
    }

    @ApiOperation("校验推荐方状态及其药品状态")
    @PostMapping("/checkCombinationStatus")
    public Result<Boolean> checkCombinationStatus(@RequestBody List<Long> combinationIdList) {
        return Result.success(combinationPrescriptionService.checkCombinationStatus(combinationIdList));
    }
}
