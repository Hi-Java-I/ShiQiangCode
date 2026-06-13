package com.naiterui.ehp.bs.cms.modules.combination.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryEffectiveRateReq;
import com.drstrong.health.common.request.combination.*;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.combination.CheckCombinationMedicationInfoVO;
import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.common.vo.combination.CombinationPrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.CombinationPrescriptionDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionOperationLogVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.request.product.QuerySkuDetailByNameReq;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.combination.feign.plus.RecommendFeignPlus;
import com.naiterui.ehp.bs.cms.modules.combination.service.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CheckCombinationImportResponse;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CheckCombinationImportVO;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CombinationPrescriptionExcelVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 13:53
 * @ClassName: CombinationPrescriptionController
 * @Description : 组合方Controller
 */
@Slf4j
@Validated
@Api(tags = "组合方(新推荐方)")
@RestController
@RequestMapping("/cms/prescription")
public class CombinationPrescriptionController {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private RecommendFeignPlus recommendFeignPlus;

    @Resource
    private IDoctorService doctorService;

    @PostMapping("/saveOrUpdate/combinationPrescription")
    @ApiOperation(value = "保存、修改组合方", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:saveOrUpdate')")
    public CommonResponse<Void> saveOrUpdateCombinationPrescription(@RequestBody SaveOrUpdateCombinationRequest request) {
        request.setOperatorUcId(UserUtil.getUserId());
        request.setOperatorUcName(UserUtils.getUser().getUsername());
        combinationPrescriptionService.saveOrUpdateCombinationPrescription(request);
        return CommonResponse.success();
    }

    @PostMapping("/combination/checkMedication")
    @ApiOperation(value = "校验组合方下的药品的情况", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:saveOrUpdate')")
    public CommonResponse<CheckCombinationMedicationInfoVO> checkCombinationMedication(@RequestBody List<CombinationMedicationVO> combinationMedicationList) {
        return CommonResponse.success(combinationPrescriptionService.checkCombinationMedication(combinationMedicationList));
    }

    @PostMapping("/queryCombinationPage")
    @ApiOperation(value = "组合方分页列表", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:list')")
    public CommonResponse<PageResult<CombinationPrescriptionInfoVO>> queryCombinationPage(@RequestBody QueryCombinationPrescriptionRequest request) {
        return CommonResponse.success(combinationPrescriptionService.queryCombinationPage(request));
    }

    @GetMapping("/query/combinationPrescriptionDetail")
    @ApiOperation(value = "组合方详情", httpMethod = "GET")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:saveOrUpdate')")
    public CommonResponse<CombinationPrescriptionDetailVO> queryCombinationPrescriptionDetail(@RequestParam("combinationId") Long combinationId) {
        return CommonResponse.success(combinationPrescriptionService.queryCombinationPrescriptionDetail(combinationId));
    }

    @PostMapping("/delete/combinationPrescription")
    @ApiOperation(value = "批量/单次删除组合方", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:delete')")
    public CommonResponse<BatchOperationPrescriptionResponse> deleteCombinationPrescription(@RequestBody DelCombinationRequest request) {
        request.setOperatorUcId(UserUtil.getUserId());
        request.setOperatorUcName(UserUtils.getUser().getUsername());
        return CommonResponse.success(combinationPrescriptionService.deleteCombinationPrescription(request));
    }

    @PostMapping("/combination/updateUseState")
    @ApiOperation(value = "批量/单次修改组合方使用状态", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:use')")
    public CommonResponse<BatchOperationPrescriptionResponse> updateCombinationUseStateById(@RequestBody UpdateUseStateCombinationRequest request) {
        request.setOperatorUcId(UserUtil.getUserId());
        request.setOperatorUcName(UserUtils.getUser().getUsername());
        return CommonResponse.success(combinationPrescriptionService.updateCombinationUseStateByIds(request));
    }

    @PostMapping("/combination/checkUseState")
    @ApiOperation(value = "校验组合方使用状态（是否可以使用）", httpMethod = "POST")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:use')")
    public CommonResponse<Boolean> checkCombinationUseState(@RequestBody UpdateUseStateCombinationRequest request) {
        return CommonResponse.success(combinationPrescriptionService.checkCombinationUseState(request));
    }

    @PostMapping("/combination/operationLogList")
    @ApiOperation("组合方操作分页查询")
    @SysLog("操作分页查询")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:operation:log')")
    public CommonResponse<PageResult<PrescriptionOperationLogVO>> queryCombinationOperationLogList(@RequestBody PrescriptionOperationLogRequest request) {
        return CommonResponse.success(combinationPrescriptionService.queryCombinationOperationLogList(request));
    }

    @GetMapping("/combination/operationLog")
    @ApiOperation("组合方操作记录详情")
    @SysLog("操作记录详情")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:operation:log:detail')")
    public CommonResponse<CombinationPrescriptionDetailVO> queryCombinationOperationLogDetail(@RequestParam("operationId") @NotNull(message = "operationId不能为空") Long operationId) {
        return CommonResponse.success(combinationPrescriptionService.queryCombinationOperationLogDetail(operationId));
    }

    @GetMapping("/combination/template/download")
    @ApiOperation("推荐方库—导入模板下载")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:import')")
    public void getCombinationPrescriptionExcelTemplate(HttpServletRequest request, HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("推荐方库—导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            ClassPathResource cpr = new ClassPathResource("excel/combination-prescription-template.xlsx");
            EasyExcel.write(response.getOutputStream(), CombinationPrescriptionExcelVO.class).withTemplate(cpr.getInputStream()).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            log.error("推荐方库—导入模板下载error, e:{}", JSONObject.toJSONString(e));
        }
    }

    @PostMapping("/checkCombinationImportExcel")
    @ApiOperation("推荐方库-校验组合方导入文件")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:import')")
    public CommonResponse<CheckCombinationImportResponse> checkCombinationImportExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException, IOException {
        return CommonResponse.success(combinationPrescriptionService.checkCombinationImportExcel(file, Boolean.TRUE));
    }

    @GetMapping("/getCheckCombinationImportDataPageList")
    @ApiOperation("推荐方库—获取组合方导入分页数据")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:import')")
    public CommonResponse<PageResult<CheckCombinationImportVO>> getCheckCombinationImportDataPageList(@RequestParam("taskId") String taskId,
                                                                                                      @RequestParam(value = "pageNo", defaultValue = "1", required = false) Integer pageNo,
                                                                                                      @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize,
                                                                                                      @RequestParam(value = "importFlag", defaultValue = "false") Boolean importFlag) {
        return CommonResponse.success(combinationPrescriptionService.getCheckCombinationImportDataPageList(taskId, pageNo, pageSize, importFlag));
    }

    @GetMapping("/importCombinationPrescriptionExcel")
    @ApiOperation("推荐方库—批量导入")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:import')")
    public CommonResponse<BatchOperationPrescriptionResponse> importCombinationPrescriptionExcel(@RequestParam("taskId") String taskId) throws BusinessException {
        return CommonResponse.success(combinationPrescriptionService.importCombinationPrescriptionExcel(taskId));
    }

    @PostMapping("/combination/query/medicine")
    @ApiOperation("查询组合方下的药品信息（中西成药、健康用品）")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:saveOrUpdate')")
    public ResultVO<List<MedicineDetailInfoVO>> queryMedicineDetailByName(@RequestBody @Valid QuerySkuDetailByNameReq querySkuDetailByNameReq) {
        return combinationPrescriptionService.getMedicineDetailByName(querySkuDetailByNameReq);
    }

    @PostMapping("/combination/query/prescription")
    @ApiOperation("查询组合方下的药品信息（协定方）")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:saveOrUpdate')")
    public CommonResponse<PageResult<PrescriptionVO>> queryPrescriptionDetailByName(@RequestBody QueryPrescriptionRequest request) {
        return CommonResponse.success(combinationPrescriptionService.queryPrescription(request));
    }

    @PostMapping("/combination/calculatePrice")
    @ApiOperation("计算组合方药品总价")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:saveOrUpdate')")
    public CommonResponse<String> calculateCombinationPrescriptionTotalPrice(@RequestBody CalculateCombinationTotalPriceRequest request) {
        return CommonResponse.success(combinationPrescriptionService.calculateCombinationPrescriptionTotalPrice(request));
    }

    @PostMapping("/query/doctorInfo")
    @ApiOperation("批量查询医生信息（排序预览）")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:preview')")
    public Result<List<DoctorVO>> selectByDoctorIdList(@RequestBody List<String> doctorIds) {
        return Result.success(doctorService.selectByDoctorIdList(doctorIds));
    }

    @PostMapping("/combination/recommended/list")
    @ApiOperation("排序预览")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:preview')")
    public Result<List<PrescriptionRecommendedVO>> combinationRecommendedList(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        return Result.success(combinationPrescriptionService.combinationRecommendedList(prescriptionRecommendedReq));
    }

    @GetMapping("/queryAbnormalCombinationPage")
    @ApiOperation("异常组合方分页列表")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:list')")
    public CommonResponse<PageResult<CombinationPrescriptionInfoVO>> queryAbnormalCombinationPage(@RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
                                                                                                  @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return CommonResponse.success(combinationPrescriptionService.queryAbnormalCombinationPage(pageNo, pageSize));
    }

    @GetMapping("/alert/abnormal/export")
    @ApiOperation("异常组合方导出")
    public CommonResponse<Void> exportAbnormalCombinationAlert(HttpServletRequest request, HttpServletResponse response) throws BusinessException {
        combinationPrescriptionService.exportAbnormalCombinationAlert(request, response);
        return CommonResponse.success();
    }

    @PostMapping("/effective/diagnosis/query")
    @ApiOperation("推荐新增页面-获取诊断有效率治愈率")
    public CommonResponse<List<EffectiveRateVO>> queryDiagnosisEffectiveRate(@RequestBody QueryEffectiveRateReq queryEffectiveRateReq) {
        return CommonResponse.success(recommendFeignPlus.queryDiagnosisEffectiveRate(queryEffectiveRateReq));
    }

    @Deprecated
    @PostMapping("/importProjectCombinationPrescriptionExcel")
    @ApiOperation("推荐方库-批量导入项目推荐方")
    @PreAuthorize("hasPermission(authenticated,'recomPrescription:import')")
    public CommonResponse<BatchOperationPrescriptionResponse> importProjectCombinationPrescriptionExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException, IOException {
        return CommonResponse.success(combinationPrescriptionService.importProjectCombinationPrescriptionExcel(file));
    }
}
