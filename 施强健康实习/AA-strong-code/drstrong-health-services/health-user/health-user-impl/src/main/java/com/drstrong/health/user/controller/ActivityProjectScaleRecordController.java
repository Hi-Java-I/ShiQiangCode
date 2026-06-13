package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectScaleRecordFacade;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordFillAiRequest;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordFillRequest;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordPageRequest;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * 活动项目表单记录controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:46 2025/3/13
 * @description ：活动项目表单记录controller
 */
@RestController
@RequestMapping("/activity/scale-record")
public class ActivityProjectScaleRecordController implements ActivityProjectScaleRecordFacade {

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    /**
     * 填写量表记录
     * @param fillRequest
     * @return
     */
    @PostMapping("/fill-scale-record")
    @ApiOperation(value = "填写量表记录", notes = "填写量表记录", httpMethod = "POST")
    public Result<ActivityRecordResponse> fillScaleRecord(@RequestBody ActivityProjectScaleRecordFillRequest fillRequest) {
        return Result.success(activityProjectRecordService.fillScaleRecord(fillRequest));
    }

    /**
     * 填写量表记录-AI
     * @param
     * @return
     */
    @PostMapping(value = "/fill-scale-record/ai")
    @ApiOperation(value = "填写量表记录-AI", notes = "填写量表记录-AI", httpMethod = "POST")
    public Result<ActivityRecordResponse> fillScaleRecordAi(@RequestParam(value = "scaleRecordId") Long scaleRecordId,
                                                            @RequestParam(value = "projectCode", required = false) String projectCode,
                                                            @RequestParam(value = "files") MultipartFile[] files) {
        return Result.success(activityProjectRecordService.fillScaleRecordAi(scaleRecordId,projectCode,files));
    }

    @GetMapping(value = "get-by-scaleResultId")
    @ApiOperation(value = "根据scaleResultId获取记录", notes = "根据scaleResultId获取记录", httpMethod = "GET")
    public Result<ActivityRecordResponse> getByScaleResultId(@RequestParam(value = "scaleResultId") Long scaleResultId) {
        return Result.success(activityProjectRecordService.getRecordByScaleResultId(scaleResultId));
    }

    @Override
    public Result<ActivityRecordResponse> push(ActivityProjectScaleRecordPushRequest pushRequest) {
        return Result.success(activityProjectRecordService.push(pushRequest));
    }

    @Override
    public Result<ActivityRecordResponse> getRecordById(Long id) {
        return Result.success(activityProjectRecordService.getRecordById(id));
    }

    @Override
    public Result<ActivityRecordResponse> getLastRecord(Long patientId, Long doctorId, Long scaleId) {
        ActivityProjectScaleRecordEntity entity = activityProjectRecordService.getLastRecord(patientId, doctorId, scaleId);
        return Result.success(Optional.ofNullable(entity).map(e -> BeanUtil.copyProperties(e, ActivityRecordResponse.class)).orElse(null));
    }

    @Override
    public Result<PageResult<ActivityRecordResponse>> getActivityRecordPage(ActivityRecordPageRequest pageRequest) {
        return Result.success(activityProjectRecordService.getActivityRecordPage(pageRequest));
    }

    @Override
    public Result<List<ActivityRecordResponse>> getRecordByIds(List<Long> ids) {
        return Result.success(activityProjectRecordService.getRecordByIds(ids));
    }

    @Override
    public Result<Long> getCityIdFromScaleResult(ActivityRecordPageRequest request) {
        return Result.success(activityProjectRecordService.getCityIdByUserAndProject(request));
    }

    @Override
    public Result<Void> sendGnqScaleResultToMsg(Integer groupType, Long ucPatientId, Long ucDoctorId, Long scaleRecordId) {
        activityProjectRecordService.sendGnqScaleResultToMsg(groupType,ucPatientId,ucDoctorId,null,null);
        return Result.success();
    }

    @Override
    public Result<ActivityRecordResponse> saveDoctorScaleRecord(ActivityProjectScaleRecordPushRequest pushRequest) {
        return Result.success(activityProjectRecordService.saveDoctorScaleRecord(pushRequest));
    }

    /**
     * 查询量表结果id
     * @param
     * @return
     */
    @GetMapping(value = "/getProjectScaleRecordResultId")
    @ApiOperation(value = "查询量表结果id", notes = "查询量表结果id", httpMethod = "GET")
    public Result<Long> getProjectScaleRecordResultId(@RequestParam(value = "scaleId") Long scaleId,
                                                      @RequestParam(value = "projectId", required = false) Long projectId,
                                                      @RequestParam(value = "patientId") Long patientId) {
        return Result.success(activityProjectRecordService.getProjectScaleRecordResultId(scaleId,projectId,patientId));
    }
}
