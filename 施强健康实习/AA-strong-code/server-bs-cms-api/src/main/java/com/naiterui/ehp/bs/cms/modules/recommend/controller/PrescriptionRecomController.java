package com.naiterui.ehp.bs.cms.modules.recommend.controller;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomAuditDTO;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BeanValidatorUtil;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.recommend.request.BatchInvalidRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.OperationLogListRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.PrescriptionRecomLogicDeleteRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionOperationLogService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomHistoryService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.*;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.ChineseMedicineVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.WesternMedicineVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Validated
@Api(tags = "推荐方")
@RestController
@RequestMapping("cms/prescription/recom")
public class PrescriptionRecomController {

    @Autowired
    private IPrescriptionRecomService prescriptionRecomService;

    @Autowired
    private IPrescriptionRecomHistoryService prescriptionRecomHistoryService;

    @Autowired
    private IPrescriptionOperationLogService prescriptionOperationLogService;

    @Value("${prescription.recom.audit.template.url}")
    private String prescriptionRecomTemplateUrl;

    @ApiOperation("更新中药推荐方上下架状态")
    @SysLog("更新中药推荐方上下架状态")
    @PostMapping("/updateChineseEffective")
    public ResponseEntity<Void> searchDiagnosis() {
        log.info("开始更新中药推荐方上下架状态");
        prescriptionRecomService.pollingPrescriptionRecom();
        log.info("更新中药推荐方上下架状态---成功");
        return ResponseEntity.ok();
    }

    @ApiOperation("中西医诊断搜索")
    @SysLog("中西医诊断搜索")
    @GetMapping("/searchDiagnosis")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:add')")
    public ResponseEntity<PageVO<Diagnosis>> searchDiagnosis(PageParamsVO pageParamsVO, @Validated SearchVO searchVO) {
        PageVO<Diagnosis> pageVO = prescriptionRecomService.searchDiagnosisNew(pageParamsVO, searchVO);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("添加中药协定方")
    @SysLog("添加中药协定方")
    @PostMapping("/addChinese")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:add')")
    public ResponseEntity<Boolean> addChinese(@RequestBody @Validated PrescriptionRecomAddChineseVO addChineseVO) throws BusinessException {
        Assert.isFalse(addChineseVO.getAgencyId() == null , ()->new BusinessException("互联网医院不得为空"));
        UsageBO usage = addChineseVO.getUsage();
        List<Diagnosis> diagnoses = addChineseVO.getDiagnoses();
        List<ChineseMedicineVO> medicines = addChineseVO.getMedicines();
        checkChinese(usage, diagnoses, medicines);
        prescriptionRecomService.addChinese(addChineseVO);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("添加西药推荐方")
    @SysLog("添加西药推荐方")
    @PostMapping("/add")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:add')")
    public ResponseEntity<Boolean> add(@RequestBody @Validated PrescriptionRecomAddVO addVO) throws BusinessException {
        List<Diagnosis> diagnoses = addVO.getDiagnoses();
        List<WesternMedicineVO> medicines = addVO.getMedicines();
        checkWestern(diagnoses, medicines);
        prescriptionRecomService.add(addVO);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("编辑中药协定方")
    @SysLog("编辑中药协定方")
    @PostMapping("/updateChinese")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:update')")
    public ResponseEntity<Boolean> updateChinese(@RequestBody @Validated PrescriptionRecomEditChineseVO editChineseVO) throws BusinessException {
        Assert.isFalse(editChineseVO.getAgencyId() == null , ()->new BusinessException("互联网医院不得为空"));
        UsageBO usage = editChineseVO.getUsage();
        List<Diagnosis> diagnoses = editChineseVO.getDiagnoses();
        List<ChineseMedicineVO> medicines = editChineseVO.getMedicines();
        checkChinese(usage, diagnoses, medicines);
        prescriptionRecomService.updateChinese(editChineseVO);
        return ResponseEntity.ok(true);
    }

    private void checkChinese(UsageBO usage, List<Diagnosis> diagnoses, List<ChineseMedicineVO> medicines) {
        BeanValidatorUtil.check(usage);
        for (Diagnosis diagnosis : diagnoses) {
            BeanValidatorUtil.check(diagnosis);
        }
        for (ChineseMedicineVO medicine : medicines) {
            BeanValidatorUtil.check(medicine);
        }
    }

    @ApiOperation("编辑西药推荐方")
    @SysLog("编辑西药推荐方")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:update')")
    public ResponseEntity<Boolean> update(@RequestBody @Validated PrescriptionRecomEditVO editVO) throws BusinessException {
        List<Diagnosis> diagnoses = editVO.getDiagnoses();
        List<WesternMedicineVO> medicines = editVO.getMedicines();
        checkWestern(diagnoses, medicines);
        prescriptionRecomService.update(editVO);
        return ResponseEntity.ok(true);
    }

    private void checkWestern(List<Diagnosis> diagnoses, List<WesternMedicineVO> medicines) {
        for (Diagnosis diagnosis : diagnoses) {
            BeanValidatorUtil.check(diagnosis);
        }
        if(CollectionUtils.isNotEmpty(medicines)){
            for (WesternMedicineVO medicine : medicines) {
                BeanValidatorUtil.check(medicine);
            }
        }
    }

    @ApiOperation("推荐方列表")
    @SysLog("推荐方列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:list')")
    public ResponseEntity<PageVO<PrescriptionRecomVO>> list(PageParamsVO pageParamsVO, @Validated PrescriptionRecomQueryVO queryVO) {
        PageVO<PrescriptionRecomVO> pageVO = prescriptionRecomService.list(pageParamsVO, queryVO);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("导出推荐方列表")
    @SysLog("导出推荐方列表")
    @GetMapping("/exportList")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:list')")
    public void exportList(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        prescriptionRecomService.exportList(pageParamsVO,queryVO,request,response);
    }

    @ApiOperation("推荐方上下架")
    @SysLog("推荐方上下架")
    @PostMapping("/updateStatus")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:updateStatus')")
    public ResponseEntity<Boolean> updateStatus(@RequestBody @Validated PrescriptionRecomUpdateStatusVO updateStatusVO) throws BusinessException {
        return ResponseEntity.ok(prescriptionRecomService.updateStatus(updateStatusVO));
    }

    @ApiOperation("中药推荐方详情")
    @SysLog("中药推荐方详情")
    @GetMapping("/chineseDetail")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:detail')")
    public ResponseEntity<PrescriptionRecomChineseDetailVO> chineseDetail(Long id, Long historyId) throws BusinessException {
        PrescriptionRecomChineseDetailVO detailVO = new PrescriptionRecomChineseDetailVO();
        if(null == historyId){
            detailVO = prescriptionRecomService.chineseDetail(id);
        }else{
            detailVO = prescriptionRecomHistoryService.chineseDetail(id, historyId);
        }
        return ResponseEntity.ok(detailVO);
    }

    @ApiOperation("西药推荐方详情")
    @SysLog("西药推荐方详情")
    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:detail')")
    public ResponseEntity<PrescriptionRecomDetailVO> detail(Long id, Long historyId) throws BusinessException {
        PrescriptionRecomDetailVO detailVO = new PrescriptionRecomDetailVO();
        if(null == historyId){
            detailVO = prescriptionRecomService.detail(id);
        } else {
            detailVO = prescriptionRecomHistoryService.detail(id,historyId);
        }
        return ResponseEntity.ok(detailVO);
    }

    @ApiOperation("药品替换")
    @SysLog("药品替换")
    @PostMapping("/medicineReplace")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:medicineReplace')")
    public ResponseEntity<Boolean> medicineReplace(@RequestBody @Validated PrescriptionRecomWesternMedicineReplaceVO replaceVO) throws BusinessException {
        prescriptionRecomService.medicineReplace(replaceVO);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("中西药搜索")
    @SysLog("中西药搜索")
    @GetMapping("/medicineSearch")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:add')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "all", value = "是否搜索所有西药（1：是 0：否，西药搜索时选填，中药搜索时不填）", dataType = "int", paramType = "path"),
            @ApiImplicitParam(name = "agencyId", value = "是否搜索所有西药（1：是 0：否，西药搜索时必填）", dataType = "int", paramType = "path"),
            @ApiImplicitParam(name = "dosageForm", value = "剂型", dataType = "int", paramType = "path")
    })
    public ResponseEntity<PageVO<MedicineVO>> medicineSearch(PageParamsVO pageParamsVO, @Validated SearchVO searchVO, Integer all, Integer agencyId,Integer dosageForm) throws BusinessException {
        if (all == null) {
            all = 0;
        }
        if (ChineseConstant.WESTERN.equals(searchVO.getChinese()) && ObjectUtil.notEqual(searchVO.getNewPageQuery(), 1)) {
            if (agencyId == null || agencyId < 0 || agencyId > 2) {
                throw new BusinessException("agencyId传值错误");
            }
        }
        PageVO<MedicineVO> pageVO = prescriptionRecomService.medicineSearch(pageParamsVO, searchVO, all, agencyId,dosageForm);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("推荐方删除")
    @SysLog("推荐方删除")
    @GetMapping("/del")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:del')")
    public ResponseEntity<Boolean> del(@NotNull(message = "ID不能为空") Long id) throws BusinessException {
        prescriptionRecomService.del(id);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("推荐方逻辑删除")
    @SysLog("推荐方逻辑删除")
    @PostMapping("/logicDelete")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:del')")
    public ResponseEntity<Boolean> logicDelete(@RequestBody PrescriptionRecomLogicDeleteRequest logicDeleteRequest) throws BusinessException {
        prescriptionRecomService.logicDelete(logicDeleteRequest);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("推荐方批量逻辑删除")
    @SysLog("推荐方批量逻辑删除")
    @PostMapping("/logicDelete/batch")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:del')")
    public ResponseEntity<Boolean> logicDeleteBatch(@RequestBody PrescriptionRecomLogicDeleteRequest logicDeleteRequest) throws BusinessException {
        prescriptionRecomService.logicDeleteBatch(logicDeleteRequest);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("中医常用枚举列表")
    @SysLog("中医常用枚举列表")
    @GetMapping("/enumList")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:add')")
    @ApiImplicitParams({@ApiImplicitParam(name = "code", value = "枚举类型： 1 服用方式 2 服用时间 3 服用禁忌",
            required = true, dataType = "int", paramType = "query")})
    public ResponseEntity<List<String>> enumList(@NotNull(message = "枚举类型不能为空") Integer code) {
        List<String> list = prescriptionRecomService.enumList(code);
        return ResponseEntity.ok(list);
    }


    @ApiOperation("关联推荐方")
    @SysLog("关联推荐方")
    @GetMapping("/association")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:association')")
    public ResponseEntity<Boolean> association(@NotNull(message = "推荐处方ID不能为空") Long prescriptionRecomId, @NotNull(message = "关联ID不能为空") String associationId) throws BusinessException {
        prescriptionRecomService.association(prescriptionRecomId, associationId);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("操作分页查询")
    @SysLog("操作分页查询")
    @PostMapping("/operationLogList")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:log')")
    public ResponseEntity<PageVO<OperationLogListVO>> operationLogList(@RequestBody OperationLogListRequest operationLogListRequest) {
        return ResponseEntity.ok(prescriptionOperationLogService.operationLogList(operationLogListRequest));
    }

    @ApiOperation("操作记录详情")
    @SysLog("操作记录详情")
    @GetMapping("/operationLog")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:log')")
    public ResponseEntity<PrescriptionOperationLogDetailVO> operationLog(@NotNull(message = "operationId不能为空") Long operationId) {
        return ResponseEntity.ok(prescriptionOperationLogService.operationLog(operationId));
    }

    @ApiOperation("批量使用/不使用")
    @SysLog("批量使用/不使用")
    @PostMapping("/batchUpdateInvalid")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:updateStatus')")
    public ResponseEntity<BatchOperaPrescriptionRecomVO> batchUpdateInvalid(@RequestBody @Validated BatchInvalidRequest request) {
        return ResponseEntity.ok(prescriptionRecomService.batchUpdateInvalid(request));
    }

    @ApiOperation("推荐处方审核")
    @SysLog("推荐处方审核")
    @PostMapping("/audit")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:audit')")
    public ResponseEntity<Void> audit(@RequestBody @Validated PrescriptionRecomAuditDTO dto) {
        prescriptionRecomService.audit(dto);
        return ResponseEntity.ok();
    }

    @ApiOperation("推荐审核数据导出")
    @SysLog("推荐审核数据导出")
    @GetMapping("/auditDataExport")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:list')")
    public void auditDataExport(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        prescriptionRecomService.auditDataExport(pageParamsVO, queryVO, request, response);
    }

    @GetMapping("/template/download")
    @ApiOperation("导入模板下载")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:template:download')")
    public void downLoadAuditTemplate(HttpServletResponse response, HttpServletRequest request) {
        try {
            byte[] s = HttpUtil.downloadBytes(prescriptionRecomTemplateUrl);
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("推荐处方审核导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), Object.class).withTemplate(new ByteArrayInputStream(s)).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            log.error(e.getMessage());
        }
    }

    @PostMapping("/auditResult/import")
    @ApiOperation("推荐处方审核结果导入")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:template:download')")
    public ResponseEntity<BatchOperaPrescriptionRecomVO> auditResultImport(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        return ResponseEntity.ok(prescriptionRecomService.auditResultImport(file));
    }

    @ApiOperation("获取推荐处方排序")
    @PostMapping("/recommended/sort")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:recommended:sort')")
    public ResponseEntity<Integer> getRecommendedPrescriptionSort(@RequestBody @Valid QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq) throws BusinessException {
        return ResponseEntity.ok(prescriptionRecomService.getRecommendedPrescriptionSort(queryRecommendPrescriptionSortReq));
    }

}
