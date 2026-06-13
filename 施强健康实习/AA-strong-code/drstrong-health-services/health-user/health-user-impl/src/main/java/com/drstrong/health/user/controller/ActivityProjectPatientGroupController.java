package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.user.ActivityItemBusinessVO;
import com.drstrong.health.user.api.ActivityProjectPatientGroupFacade;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientBatchQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientGroupQueryRequest;
import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorPatientInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityProjectGroupInfoResponse;
import com.drstrong.health.user.service.activity.IActivityProjectPatientGroupService;
import com.drstrong.health.user.vo.DiagnosisGroupVO;
import com.drstrong.health.user.vo.activity.ActivityProjectDoctorPatientInfoVO;
import com.drstrong.health.user.vo.activity.ActivityProjectGroupInfoVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @ClassName ActivityProjectOrgGroupController
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:39
 */
@RestController
@RequestMapping("/activity/patient/group")
public class ActivityProjectPatientGroupController implements ActivityProjectPatientGroupFacade {

    @Autowired
    private IActivityProjectPatientGroupService activityProjectPatientGroupService;

    @Override
    @ApiOperation(value = "查询入组通用接口", httpMethod = "POST")
    public Result<List<ActivityProjectPatientGroupSimpleVO>> getPatientGroupPost(@RequestBody ActivityProjectPatientGroupQueryRequest queryDTO) {
        return Result.success(activityProjectPatientGroupService.getPatientGroupPost(queryDTO));
    }

    @Override
    @ApiOperation(value = "保存入组", httpMethod = "POST")
    public Result<Long> savePatientGroup(@RequestBody ActivityProjectPatientGroupSimpleVO saveSimple) {
        if (Objects.isNull(saveSimple)) {
            return Result.success();
        }
        return Result.success(activityProjectPatientGroupService.savePatientGroup(saveSimple));
    }

    @PostMapping("/searchGroup")
    @ApiOperation(value = "查询组通用接口", httpMethod = "POST")
    public Result<PageResult<ActivityProjectGroupInfoVO>> searchGroup(@RequestBody ActivityProjectGroupInfoResponse response) {
        return Result.success(activityProjectPatientGroupService.searchGroup(response.getName(), response.getProjectCode(), response.getPageNum(), response.getPageSize()));
    }

    @PostMapping("/searchPatientGroup")
    @ApiOperation(value = "查询患者组通用接口", httpMethod = "POST")
    public Result<PageResult<ActivityProjectDoctorPatientInfoVO>> searchPatientGroup(@RequestBody ActivityProjectDoctorPatientInfoResponse response) {
        return Result.success(activityProjectPatientGroupService.searchPatientGroup(response.getActivityGroupId(),
                response.getName(),
                response.getBadFlag(),
                response.getStatus(),
                response.getPageNum(),
                response.getPageSize(),
                response.getDiagnosisGroupCode(),
                response.getDoctorId()));
    }

    @ApiOperation(value = "根据id查入组信息", httpMethod = "GET")
    public Result<ActivityProjectPatientGroupSimpleVO> getPatienGroupById(@RequestParam("id") Long id) {
        return Result.success(activityProjectPatientGroupService.getPatienGroupById(id));
    }


    @Override
    @ApiOperation(value = "批量查询入组", httpMethod = "POST")
    public Result<List<ActivityProjectPatientGroupSimpleVO>> getPatientGroupBatchPost(ActivityProjectPatientBatchQueryRequest queryDTO) {
        return Result.success(activityProjectPatientGroupService.getPatientGroupBatchPost(queryDTO));
    }

    @Override
    public Result<ActivityItemBusinessVO> getBusinessByPatientGroupId(Long id) {
        return Result.success(activityProjectPatientGroupService.getBusinessByPatientGroupId(id));

    }

    @Override
    public Result<ActivityProjectPatientGroupDetailVO> getJoinPatientGroupValue(Long id, Long ucDoctorId, Long ucPatientId) {
        return Result.success(activityProjectPatientGroupService.getJoinPatientGroupValue(id, ucDoctorId, ucPatientId));
    }

    @Override
    public Result<List<DiagnosisGroupVO>> getDiagnosisGroup(String projectCode) {
        return Result.success(activityProjectPatientGroupService.getDiagnosisGroup(projectCode));
    }

    @Override
    public Result<List<DiagnosisGroupVO>> initBusinessJoinTime(String permission, Integer updateFlag) {
        if (!permission.equals("initBusinessJoinTime")) {
            return Result.failed("权限错误");
        }
        String result = activityProjectPatientGroupService.initBusinessJoinTime(updateFlag);
        return Result.success(result);
    }
}
