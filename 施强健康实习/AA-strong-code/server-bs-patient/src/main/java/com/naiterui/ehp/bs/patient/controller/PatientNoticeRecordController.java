package com.naiterui.ehp.bs.patient.controller;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientNoticeRecordCommonRequest;
import com.drstrong.health.common.request.PatientNoticeRecordListRequest;
import com.drstrong.health.common.response.PatientNoticeRecordResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.patient.service.PatientNoticeRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 患者通知记录Controller
 */
@Slf4j
@RestController
@RequestMapping("/patientNoticeRecord")
@Api(tags = "患者通知记录接口")
public class PatientNoticeRecordController {

    @Resource
    private PatientNoticeRecordService patientNoticeRecordService;

    /**
     * 分页查询通知记录
     */
    @PostMapping("/list/scroll")
    @ApiOperation("分页查询通知记录")
    public Result<List<PatientNoticeRecordResponse>> listScrollPatientNoticeRecord() {
        Long userId = UserUtil.getUserId();
        List<PatientNoticeRecordResponse> result = patientNoticeRecordService.listScrollPatientNoticeRecord(userId);
        return Result.success(result);
    }

    /**
     * 分页查询通知记录
     */
    @PostMapping("/list")
    @ApiOperation("分页查询通知记录")
    public Result<PageResult<PatientNoticeRecordResponse>> listPatientNoticeRecord(@RequestBody @Valid PatientNoticeRecordListRequest request) {
        validateListRequest(request);
        PageResult<PatientNoticeRecordResponse> result = patientNoticeRecordService.listPatientNoticeRecord(request);
        return Result.success(result);
    }

    /**
     * 根据ID查询通知详情
     */
    @GetMapping("/detail")
    @ApiOperation("根据ID查询通知详情")
    public Result<PatientNoticeRecordResponse> detailPatientNoticeRecord(@RequestParam("patientNoticeRecordId") Long patientNoticeRecordId) {
        PatientNoticeRecordResponse result = patientNoticeRecordService.detailPatientNoticeRecord(patientNoticeRecordId);
        return Result.success(result);
    }

    /**
     * 患者已读通知
     */
    @PostMapping("/read")
    @ApiOperation("患者已读通知")
    public Result<Integer> readPatientNoticeRecord(@RequestBody @Valid PatientNoticeRecordCommonRequest request) {
        request.setCurrentRole(UserUtil.getRole());
        request.setCurrentUcUserId(UserUtil.getUserId());
        Integer count = patientNoticeRecordService.readPatientNoticeRecord(request);
        return Result.success(count);
    }

    /**
     * 全部已读通知
     */
    @PostMapping("/readAll")
    @ApiOperation("患者已读通知")
    public Result<Integer> readAllPatientNoticeRecord(@RequestBody PatientNoticeRecordCommonRequest request) {
        request.setCurrentRole(UserUtil.getRole());
        request.setCurrentUcUserId(UserUtil.getUserId());
        Integer count = patientNoticeRecordService.readAllPatientNoticeRecord(request);
        return Result.success(count);
    }

    private void validateListRequest(PatientNoticeRecordListRequest request) {
         AssertUtils.notTrue(request == null, "参数不能为空");
        if (AccountTypeEnum.isPatient(UserUtil.getRole())) {
            // 如果是患者登录 直接查询当前患者的通知记录
            request.setOwnerUcUserId(UserUtil.getUserId());
        }
        // 考虑到其他角色时的权限暂时还没定义  需要先校验
        AssertUtils.notTrue(request.getOwnerUcUserId() == null, "患者ucUserId不能为空");
        AssertUtils.notTrue(request.getPageNo() == null, "分页页码不能为空");
        AssertUtils.notTrue(request.getPageSize() == null, "分页大小不能为空");
    }

}