package com.naiterui.ehp.bs.patient.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientOtherBacklogReq;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.doctorassistant.PatientOtherBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.PatientWorkbenchBacklogInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.*;
import com.naiterui.ehp.bs.patient.service.BacklogService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description 患者待办
 * @since 2025/8/1
 */
@Slf4j
@RestController
@RequestMapping("/backlog")
public class BacklogController {

    @Resource
    private BacklogService backlogService;

    @ApiOperation("患者工作台首页待办信息")
    @PostMapping("workbench/homepage")
    public Result<PatientWorkbenchBacklogInfoVO> workbenchHomepage() {
        return Result.success(backlogService.workbenchHomepage(UserUtil.getUserId()));
    }

    @GetMapping("/workbench/backLogDateInfo")
    @ApiOperation("根据日期获取待办日期列表")
    public Result<List<String>> getBackLogDateInfo(@RequestParam(value = "businessType", required = false) Integer businessType,
                                                   @RequestParam(value = "backlogStatus", required = false) Integer backlogStatus,
                                                   @RequestParam("startDateStr") String startDateStr,
                                                   @RequestParam("endDateStr") String endDateStr) throws Exception {
        return Result.success(backlogService.getBackLogDateInfo(businessType, backlogStatus, startDateStr, endDateStr));
    }

    @PostMapping("/workbench/other")
    @ApiOperation("患者工作台首页其他待办列表")
    public Result<PageResult<PatientOtherBacklogInfoVO>> workbenchOther(@RequestBody PatientOtherBacklogReq patientOtherBacklogReq) {
        patientOtherBacklogReq.setPatientUcId(UserUtil.getUserId());
        return Result.success(backlogService.workbenchOther(patientOtherBacklogReq));
    }

    @GetMapping("/workbench/prescriptionUnpaidBacklogVOList")
    @ApiOperation("患者工作台处方待购列表")
    public Result<PrescriptionUnpaidBacklogVO> getPrescriptionUnpaidBacklogVOList() {
        return Result.success(backlogService.getPrescriptionUnpaidBacklogVO());
    }

    @GetMapping("/workbench/XufangRemindBacklogVOList")
    @ApiOperation("患者工作台续方提醒列表")
    public Result<List<XufangRemindBacklogVO>> getXufangRemindBacklogVOList() {
        return Result.success(backlogService.getXufangRemindBacklogVOList());
    }

    @GetMapping("/workbench/cureReserveBacklogVOList")
    @ApiOperation("患者工作台复诊提醒列表")
    public Result<List<CureReserveBacklogVO>> getCureReserveBacklogVOList() {
        return Result.success(backlogService.getCureReserveBacklogVOList());
    }

    @GetMapping("/workbench/scaleEvaluationBacklogVOList")
    @ApiOperation("患者工作台量表测评列表")
    public Result<List<ScaleEvaluationBacklogVO>> getScaleEvaluationBacklogVOList() {
        return Result.success(backlogService.getScaleEvaluationBacklogVOList());
    }

    @GetMapping("/workbench/efficacyFollowupBacklogVOList")
    @ApiOperation("患者工作台疗效跟踪列表")
    public Result<List<EfficacyFollowupBacklogVO>> getEfficacyFollowupBacklogVOList() {
        return Result.success(backlogService.getEfficacyFollowupBacklogVOList());
    }

    @GetMapping("/repairRealNameAuthenticationBacklog")
    @ApiOperation("修复患者实名认证待办信息")
    public Result<Void> repairRealNameAuthenticationBacklog(@RequestParam(value = "ucUserId", required = false) Long ucUserId, @RequestParam(value = "cursorId", required = false) Long cursorId) {
        backlogService.repairRealNameAuthenticationBacklog(ucUserId, cursorId);
        return Result.success();
    }

}
