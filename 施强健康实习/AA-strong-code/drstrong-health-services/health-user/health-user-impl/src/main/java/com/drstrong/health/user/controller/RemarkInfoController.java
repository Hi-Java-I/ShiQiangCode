package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.RemarkInfoFacade;
import com.drstrong.health.user.dto.request.RemarkRemoteRequest;
import com.drstrong.health.user.dto.request.remarkInfo.QueryRemarkRequest;
import com.drstrong.health.user.dto.request.remarkInfo.SetRemarkRequest;
import com.drstrong.health.user.service.remark.IRemarkInfoService;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.drstrong.health.user.vo.remark.PatientRemarkVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liping
 * @since 2022/8/8
 */
@Api("协同备注")
@RestController
@RequestMapping("/user/remark")
public class RemarkInfoController implements RemarkInfoFacade {

    @Autowired
    private IRemarkInfoService remarkInfoService;

    @ApiOperation(value = "BD/健管给患者添加备注", notes = "添加备注信息", httpMethod = "POST")
    @PostMapping("/bdRemarkPatient")
    public Result<Void> bdRemarkPatient(@RequestBody SetRemarkRequest request) {
        return remarkInfoService.bdRemarkPatient(request);
    }

    @ApiOperation(value = "查询患者协同备注", notes = "查询患者协同备注", httpMethod = "GET")
    @GetMapping("/getPatientTogetherRemark")
    public Result<PatientRemarkVO> getPatientTogetherRemark(Long ucDoctorId, Long ucPatientId, Long patientProfileId) {
        return Result.success(remarkInfoService.getPatientTogetherRemark(ucDoctorId, ucPatientId, patientProfileId));
    }

    @Override
    public Result<List<PatientRemarkVO>> getRemarklist(QueryRemarkRequest request) {
        return remarkInfoService.listRemarks(request);
    }

    @Override
    public Result<List<PatientRemarkVO>> getRemarklistByUcUserId(QueryRemarkRequest request) {
        return remarkInfoService.getRemarklistByUcUserId(request);
    }

    @Override
    public Result<Void> remarkPatient(SetRemarkRequest request) {
        return remarkInfoService.bdRemarkPatient(request);
    }

    /* 2024.08.13优化 */

    @ApiOperation(value = "健管给医生添加备注", notes = "添加备注信息（医生）", httpMethod = "POST")
    @PostMapping("/assRemarkDoctor")
    public Result<Void> assRemarkDoctor(@RequestBody SetRemarkRequest request) {
        return remarkInfoService.assRemarkDoctor(request);
    }

    @ApiOperation(value = "查询医生协同备注", notes = "查询医生协同备注", httpMethod = "GET")
    @ApiImplicitParam(paramType = "query", name = "ucDoctorId", value = "医生用户中心ID", dataType = "long")
    @GetMapping("/getDoctorTogetherRemark")
    public Result<DoctorRemarkVO> getDoctorTogetherRemark(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(remarkInfoService.getDoctorTogetherRemark(ucDoctorId));
    }

    // 有协同备注的存里面，没有的不存
    @Override
    public Result<List<Long>> getDoctorRemarkList(@RequestParam("ucDoctorIds") List<Long> ucDoctorIds) {
        return Result.success(remarkInfoService.getDoctorRemarkList(ucDoctorIds));
    }

    @Override
    public Result<List<DoctorRemarkVO>> getDoctorRemarkInfoList(@RequestParam("ucDoctorIds")  List<Long> ucDoctorIds) {
        return Result.success(remarkInfoService.getDoctorRemarkInfoList(ucDoctorIds));
    }

    @Override
    public Result<PatientRemarkVO> getPatientTogetherRemarkRemote(@RequestBody RemarkRemoteRequest remarkRemoteRequest) {
        return Result.success(remarkInfoService.getPatientTogetherRemark(remarkRemoteRequest.getUcDoctorId(), remarkRemoteRequest.getUcPatientId(), remarkRemoteRequest.getPatientProfileId()));
    }

    @Override
    public Result<List<PatientRemarkVO>> getRemarkListByUcUserIds(@RequestBody RemarkRemoteRequest remarkRemoteRequest) {
        return Result.success(remarkInfoService.getRemarkListByUcUserIds(remarkRemoteRequest));
    }

    @Override
    public Result<Void> remarkPatientNotAuth(SetRemarkRequest request) {
        return remarkInfoService.bdRemarkPatientNotAuth(request);
    }
}
