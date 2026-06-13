package com.drstrong.health.user.api;

import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.ScaleEvaluationBacklogVO;
import com.drstrong.health.common.vo.activityGroup.ProjectManagerInfoVO;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.ObservationDoctorJoinResponse;
import com.drstrong.health.user.dto.response.activity.*;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.activity.DigitalMarketingProjectDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/activity/manage")
@Api(tags = "活动项目管理API")
public interface ActivityProjectManageFacade {

    @PostMapping("/page")
    @ApiOperation(value = "分页查询活动项目信息", notes = "分页查询活动项目信息", httpMethod = "POST")
    Result<PageResult<ActivityManageInfoResponse>> page(@RequestBody ActivityManageQueryRequest activityManageQueryRequest);


    @PostMapping("/save")
    @ApiOperation(value = "保存活动项目信息", notes = "保存活动项目信息", httpMethod = "POST")
    Result<Void> save(@RequestBody ActivityManageSaveRequest activityManageSaveRequest);


    @PostMapping("/update")
    @ApiOperation(value = "更新活动项目信息", notes = "更新活动项目信息", httpMethod = "POST")
    Result<Void> update(@RequestBody ActivityManageUpdateRequest activityManageUpdateRequest);

    @PostMapping("/updateContent")
    @ApiOperation(value = "更新活动项目内容", notes = "更新活动项目内容", httpMethod = "POST")
    Result<Void> updateContent(@RequestBody ActivityManageUpdateRequest activityManageUpdateRequest);


    @PostMapping("/org/page")
    @ApiOperation(value = "分页查询活动项目机构信息", notes = "分页查询活动项目机构信息", httpMethod = "POST")
    Result<PageResult<ActivityOrgInfoResponse>> orgPage(@RequestBody ActivityOrgQueryRequest activityOrgQueryRequest);


    @PostMapping("/org/update")
    @ApiOperation(value = "更新活动项目机构信息", notes = "更新活动项目机构信息", httpMethod = "POST")
    Result<Void> orgUpdate(@RequestBody ActivityOrgUpdateRequest activityOrgUpdateRequest);

    @GetMapping(value = "/get-by-code")
    @ApiOperation(value = "根据项目code获得项目信息", notes = "根据项目code获得项目信息", httpMethod = "GET")
    Result<ActivityManageInfoResponse> getByCode(@RequestParam("projectCode") String projectCode);

    @PostMapping("/scaleWriteRecord")
    @ApiOperation(value = "查询患者7天内是否填写过量表", notes = "查询患者7天内是否填写过量表", httpMethod = "POST")
    Result<List<ActivityRecordDetailResponse>> queryPatientWriteScaleByScaleId(@RequestBody @Validated ActivityRecordQueryRequest activityRecordQueryRequest);


    @GetMapping("/query/project")
    @ApiOperation(value = "根据项目ID获取项目信息", notes = "根据项目ID获取项目信息", httpMethod = "GET")
    Result<ActivityManageInfoResponse> queryActivityManageInfoByProjectId(@RequestParam("projectId") Long projectId);

    @ApiOperation(value = "获取项目状态（是否进行中）", notes = "更新活动项目机构信息", httpMethod = "POST")
    @PostMapping("/getProjectStatus")
    Result<ActivityManageInfoResponse> getProjectStatus(@RequestBody @Validated ActivityManageInfoRequest activityManageInfoRequest);

    @PostMapping("/getJoinProjectList")
    Result<List<ActivityManageInfoResponse>> getJoinProjectList(@RequestParam(name = "userType") Integer userType, @RequestParam(value = "ucUserId") Long ucUserId);

    @PostMapping("/projectList")
    Result<List<ActivityManageInfoResponse>> getProjectList(@RequestParam(name = "projectIds") List<Long> projectIds);

    @PostMapping("/getActivityInfos")
    @ApiOperation(value = "获取活动项目信息", notes = "获取活动项目信息", httpMethod = "POST")
    Result<List<ActivityInfoVO>> getActivityInfos(@RequestBody ActivityFindRequest activityFindRequest);

    @PostMapping("/delete")
    @ApiOperation(value = "删除活动项目信息", notes = "删除活动项目信息", httpMethod = "POST")
    Result<Void> delete(@RequestBody ActivityManageUpdateRequest activityManageUpdateRequest);

    @PostMapping("/joinProjectDoctorAndPatient")
    @ApiOperation(value = "查询医生和患者是否在项目中", notes = "查询医生和患者是否在项目中", httpMethod = "POST")
    Result<Integer> joinProjectDoctorAndPatient(@RequestBody @Validated ActivityJoinRequest activityJoinRequest);

    @GetMapping("/observation/doctorJoin")
    Result<ObservationDoctorJoinResponse> getObservationDoctorJoin(@RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/getScaleRecordInfoList")
    @ApiOperation(value = "获取活动量表List", httpMethod = "POST")
    Result<List<ActivityRecordResponse>> getScaleRecordInfoList(@RequestBody ActivityRecordListRequest request);

    @GetMapping("/checkPatientHealthByScale")
    @ApiOperation(value = "根据量表校验患者是否健康", httpMethod = "GET")
    Result<Boolean> checkPatientHealthByScale(@RequestParam("scaleResultId") Long scaleResultId);

    @GetMapping("/sendScaleResultMsgToGroup")
    @ApiOperation(value = "发送量表结果卡片", httpMethod = "POST")
    Result<Void> sendScaleResultMsgToGroup(@RequestBody SendScaleResultMsgRequest request);

    @PostMapping("/handleBindUser")
    @ApiOperation(value = "绑定用户到项目", notes = "绑定用户到项目", httpMethod = "POST")
    Result<Void> handleBindUser(@RequestBody BindUserSourceInfo bindUserSourceInfo);

    @PostMapping("/getProjectDoctorDetail")
    @ApiOperation(value = "获取项目医生详情", notes = "获取项目医生详情", httpMethod = "POST")
    PageResult<ActivityProjectDoctorDetailResponse> getProjectDoctorDetail(@RequestBody ActivityProjectDoctorDetailRequest activityProjectDoctorDetailRequest);

    @PostMapping("/updateBacklog")
    @ApiOperation(value = "更新项目医生单个开关", notes = "更新项目医生单个开关", httpMethod = "POST")
    Result<Void> updateBacklog(@RequestBody BacklogUpdateRequest backlogUpdateRequest);

    @PostMapping("/manuallyRegister")
    @ApiOperation(value = "手动注册", notes = "手动注册", httpMethod = "POST")
    Result<Void> manuallyRegister(@RequestBody ManuallyRegisterRequest manuallyRegisterRequest);

    @PostMapping("/updateAllBacklog")
    @ApiOperation(value = "更新项目医生总开关", notes = "更新项目医生总开关", httpMethod = "POST")
    Result<Void> updateAllBacklog(@RequestBody BacklogUpdateRequest backlogUpdateRequest);

    @GetMapping("/getActivityProjectDetailForDigital")
    @ApiOperation(value = "数字营销项目详情", httpMethod = "GET")
    Result<DigitalMarketingProjectDetailVO> getActivityProjectDetailForDigital(@RequestParam("projectId") Long projectId);

    @PostMapping("/getWillRegisterDigitalDoctor")
    @ApiOperation(value = "获取待注册的数字营销医生", httpMethod = "POST")
    Result<List<ActivityProjectDoctorDetailResponse>> getWillRegisterDigitalDoctor();

    @PostMapping("/getQueryTaskScaleCount")
    @ApiOperation(value = "查询任务数合计", httpMethod = "POST")
    Result<Integer> getQueryTaskScaleCount(@RequestBody ActivityOrgQueryRequest request);

    @PostMapping("/pageQuerySurveyDetail")
    @ApiOperation(value = "分页查询问卷填写情况", httpMethod = "POST")
    Result<PageResult<SurveyDetailResponse>> pageQuerySurveyDetail(@RequestBody SurveyDetailRequest surveyDetailRequest);

    @PostMapping("/getActivityList")
    @ApiOperation(value = "查询活动项目信息列表", notes = "分页查询活动项目信息列表", httpMethod = "POST")
    Result<List<ActivityManageInfoResponse>> getActivityList(@RequestBody ActivityManageQueryListRequest request);

    /**
     * x
     * 24x小时未填写提醒
     */
    @PostMapping("/sendScaleNotFillReminderMq")
    Result<Void> sendScaleNotFillReminderMq(@RequestParam("scaleId") Long scaleId,@RequestParam("phase") Integer phase,@RequestParam("ucPatientId") Long ucPatientId);

    /**
     * 查询项目管理员
     *
     * @param request
     * @return
     */
    @PostMapping("/managerInfos")
    Result<ProjectManagerInfoVO> projectManagerInfos(@RequestBody ActivityProjectPatientDTO request);


    /**
     * 是否为项目管理员
     *
     * @param projectCode
     * @return
     */
    @GetMapping("/isDoctorManager")
    Result<Boolean> isDoctorManager(@RequestParam("projectCode") String projectCode);

    @PostMapping("/getPatientScaleEvaluationInfo")
    Result<List<ScaleEvaluationBacklogVO>> getPatientScaleEvaluationInfo(@RequestBody List<Long> scaleIdList);

    /**
     * 根据项目code获得项目来源
     *
     * @param projectCode
     * @return
     */
    @GetMapping(value = "/getSourceByCode")
    @ApiOperation(value = "根据项目code获得项目来源", notes = "根据项目code获得项目来源", httpMethod = "GET")
    Result<Integer> getSourceByCode(@RequestParam("projectCode") String projectCode);

    /**
     * 是否打开短信链接，是否查看科普埋点
     *
     * @return
     */
    @PostMapping(value = "/buildProjectEventTrace")
    @ApiOperation(value = "是否打开短信链接，是否查看科普埋点", notes = "是否打开短信链接，是否查看科普埋点", httpMethod = "POST")
    Result<Void> buildProjectEventTrace(@RequestBody ActivityEventTraceRequest request);

    @PostMapping("/queryProjectCodeMapByScaleIdList")
    @ApiOperation("通过量表ID查询关联项目编码")
    Result<Map<Long, String>> queryProjectCodeMapByScaleIdList(@RequestBody List<Long> scaleIdList);

}
