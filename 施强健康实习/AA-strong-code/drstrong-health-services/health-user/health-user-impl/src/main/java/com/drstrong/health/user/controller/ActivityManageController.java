package com.drstrong.health.user.controller;

import com.drstrong.health.common.dto.activity.ActivityProjectPatientDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.ScaleWhitelistResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.ScaleEvaluationBacklogVO;
import com.drstrong.health.common.vo.activityGroup.ProjectManagerInfoVO;
import com.drstrong.health.common.vo.scale.ScaleResultVO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.api.ActivityProjectManageFacade;
import com.drstrong.health.user.dto.BindUserSourceInfo;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.ObservationDoctorJoinResponse;
import com.drstrong.health.user.dto.response.activity.*;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.activity.IActivityProjectOrgService;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.activity.IActivityProjectRecordService;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.activity.DigitalMarketingProjectDetailVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/activity/manage")
public class ActivityManageController implements ActivityProjectManageFacade{

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Resource
    private IActivityProjectOrgService activityProjectOrgService;

    /**
     * 获取医生团队加入的项目列表
     *
     * @param
     * @return
     */
    @GetMapping("/joinedActivityProjects")
    public Result<List<ActivityJoinResponse>> joinedActivityProjects(@RequestParam("doctorTeamId") Long doctorTeamId) {
        return Result.success(activityProjectPatientService.joinedActivityProjects(doctorTeamId));
    }

    /**x
     * 初始化量表记录
     */
    @PostMapping("/initScaleRecord")
    public Result<ActivityRecordResponse> initScaleRecord(@RequestBody @Validated ActivityRecordInfoRequest activityRecordInfoRequest) {
        Long ucUserId = UserUtil.getUserId();
        ActivityRecordResponse activityRecordResponse = activityProjectRecordService.initScaleRecord(activityRecordInfoRequest, ucUserId);
        return Result.success(activityRecordResponse);
    }

    /**x
     * 24x小时未填写提醒
     */
    @PostMapping("/sendScaleNotFillReminderMq")
    public Result<Void> sendScaleNotFillReminderMq(@RequestParam Long scaleId,@RequestParam Integer phase,@RequestParam Long ucPatientId) {
        activityProjectRecordService.sendScaleNotFillReminderMqMsgForClimacteric(ucPatientId,scaleId,phase);
        return Result.success();
    }

    @Override
    @PostMapping("/managerInfos")
    public Result<ProjectManagerInfoVO> projectManagerInfos(ActivityProjectPatientDTO request) {
        return Result.success(activityProjectManageService.projectManagerInfos(request));
    }

    @Override
    @PostMapping("/getPatientScaleEvaluationInfo")
    public Result<List<ScaleEvaluationBacklogVO>> getPatientScaleEvaluationInfo(@RequestBody List<Long> scaleIdList) {
        return Result.success(activityProjectRecordService.getPatientScaleEvaluationInfo(scaleIdList));
    }

    @Override
    public Result<Boolean> isDoctorManager(String projectCode) {
        return Result.success(activityProjectManageService.isDoctorManager(projectCode, UserUtil.getUserId()));
    }

    /**
     * 获取用户量表记录信息
     *
     * @param activityRecordInfoRequest
     * @return
     */
    @PostMapping("/getUserScaleRecordInfo")
    public Result<ActivityRecordResponse> getUserScaleRecordInfo(@RequestBody @Validated ActivityRecordInfoRequest activityRecordInfoRequest) {
        Long ucUserId = UserUtil.getUserId();
        activityRecordInfoRequest.setUcUserId(ucUserId);
        ActivityRecordResponse activityRecordResponse = activityProjectRecordService.getUserScaleRecordInfoForPatient(activityRecordInfoRequest);
        return Result.success(activityRecordResponse);
    }

    /**
     * 保存量表填写记录
     *
     * @param activityRecordSaveOrUpdateRequest
     * @return
     */
    @PostMapping("/saveScaleRecord")
    public Result<ActivityRecordResponse> saveScaleRecord(@RequestBody @Validated ActivityRecordSaveOrUpdateRequest activityRecordSaveOrUpdateRequest) {
        ActivityRecordResponse activityRecordResponse = activityProjectRecordService.saveScaleResult(activityRecordSaveOrUpdateRequest);
        return Result.success(activityRecordResponse);
    }


    /**
     * 添加白名单，获取项目图片
     *
     * @param activityManageInfoRequest
     * @return
     */
    @PostMapping("/getActivityProjectLoginPage")
    public Result<ActivityManageInfoResponse> getActivityProjectLoginPage(@RequestBody @Validated ActivityManageInfoRequest activityManageInfoRequest) {
        return Result.success(activityProjectManageService.getImg(activityManageInfoRequest));
    }

    /**
     * 获取项目状态（是否进行中）
     *
     * @param activityManageInfoRequest
     * @return
     */
    @PostMapping("/getProjectStatus")
    public Result<ActivityManageInfoResponse> getProjectStatus(@RequestBody @Validated ActivityManageInfoRequest activityManageInfoRequest) {
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService. getProjectStatus(activityManageInfoRequest);
        return Result.success(activityManageInfoResponse);
    }

    /**
     * 绑定活动用户
     *
     * @param activityManageInfoRequest
     * @return
     */
    @PostMapping("/bindActivityUser")
    public Result<Void> bindActivityUser(@RequestBody @Validated ActivityManageInfoRequest activityManageInfoRequest) {
        return activityProjectPatientService.bindActivityUser(activityManageInfoRequest);
    }

    /**
     * 查询活动列表
     *
     * @param activityManageQueryRequest
     * @return
     */
    @Override
    public Result<PageResult<ActivityManageInfoResponse>> page(@RequestBody ActivityManageQueryRequest activityManageQueryRequest) {
        PageResult<ActivityManageInfoResponse> pageList = activityProjectManageService.findPageList(activityManageQueryRequest);
        return Result.success(pageList);
    }


    /**
     * 保存
     *
     * @param activityManageSaveRequest
     * @return
     */
    @Override
    public Result<Void> save(@RequestBody @Validated ActivityManageSaveRequest activityManageSaveRequest) {
        return activityProjectManageService.saveProject(activityManageSaveRequest);
    }

    /**
     * 更新
     *
     * @param activityManageUpdateRequest
     * @return
     */
    @Override
    public Result<Void> update(@RequestBody @Validated ActivityManageUpdateRequest activityManageUpdateRequest) {
        return activityProjectManageService.updateProject(activityManageUpdateRequest);
    }


    /**
     * cms更新项目配置
     *
     * @param activityManageUpdateRequest
     * @return
     */
    @Override
    public Result<Void> updateContent(@RequestBody ActivityManageUpdateRequest activityManageUpdateRequest) {
        return activityProjectManageService.updateProjectContent(activityManageUpdateRequest);
    }

    /**
     * 查询机构列表
     *
     * @param activityOrgQueryRequest
     * @return
     */
    @Override
    public Result<PageResult<ActivityOrgInfoResponse>> orgPage(ActivityOrgQueryRequest activityOrgQueryRequest) {
        PageResult<ActivityOrgInfoResponse> pageResult = activityProjectOrgService.orgPage(activityOrgQueryRequest);
        return Result.success(pageResult);
    }

    /**
     * 更新机构信息
     *
     * @param activityOrgUpdateRequest
     * @return
     */
    @Override
    public Result<Void> orgUpdate(@RequestBody @Validated ActivityOrgUpdateRequest activityOrgUpdateRequest) {
        return activityProjectOrgService.orgUpdate(activityOrgUpdateRequest);
    }

    /**
     * 根据项目编码获取项目信息
     * @param projectCode
     * @return
     */
    @Override
    public Result<ActivityManageInfoResponse> getByCode(@RequestParam("projectCode") String projectCode) {
        ActivityManageInfoResponse response = activityProjectManageService.getByCode(projectCode);
        return Result.success(response);
    }

    @Override
    public Result<List<ActivityRecordDetailResponse>> queryPatientWriteScaleByScaleId(ActivityRecordQueryRequest activityRecordQueryRequest) {
        return Result.success(activityProjectRecordService.queryPatientWriteScaleByScaleId(activityRecordQueryRequest));
    }

    @Override
    public Result<ActivityManageInfoResponse> queryActivityManageInfoByProjectId(Long projectId) {
        return Result.success(activityProjectManageService.queryActivityManageInfoByProjectId(projectId));
    }

    /**
     * 咨询推荐医生
     *
     * @param request
     * @return
     */
    @PostMapping("/consult/recommendDoctor")
    public Result<GroupBaseInfoVO> consultRecommendDoctor(@RequestBody ConsultRecommendDoctorRequest request) {
        return Result.success(activityProjectRecordService.consultRecommendDoctor(request));
    }

    /**
     * 获取医生/患者加入的项目列表
     *
     * @return
     */
    @Override
    @PostMapping("/getJoinProjectList")
    public Result<List<ActivityManageInfoResponse>> getJoinProjectList(@RequestParam(name = "userType") Integer userType, @RequestParam(value = "ucUserId") Long ucUserId) {
        return Result.success(activityProjectManageService.getJoinProjectList(userType, ucUserId));
    }

    /**
     * 根据项目ID集合查询项目详情
     *
     * @param projectIds
     * @return
     */
    @Override
    @PostMapping("/projectList")
    public Result<List<ActivityManageInfoResponse>> getProjectList(@RequestParam(name = "projectIds") List<Long> projectIds) {
        return Result.success(activityProjectManageService.getProjectList(projectIds));
    }

    /**
     * 查询量表结果
     *
     * @param request
     * @return
     */
    @PostMapping("/getScaleResult")
    public Result<ScaleResultVO> getScaleResult(@RequestBody ActivityRecordInfoRequest request) {
        return activityProjectRecordService.getScaleResult(request);
    }

    /**
     * 介绍页
     *
     * @param
     * @return
     */
    @GetMapping("/is-whitelisted")
    public Result<ScaleWhitelistResponse> isWhitelisted(@RequestParam("scaleId") Long scaleId, @RequestParam(value = "phase", required = false, defaultValue = "0") Long phase) {
        ScaleWhitelistResponse response = activityProjectRecordService.getScaleInfo(scaleId,phase);
        return Result.success(response);
    }

    /**
     * 咨询推荐医生
     *
     * @param request
     * @return
     */
    @PostMapping("/consult/menopause/recommendDoctor")
    public Result<GroupBaseInfoVO> menopauseConsultDoctor(@RequestBody BindDoctorRequest request) {
        request.setUcPatientId(UserUtil.getUserId());
        return Result.success(activityProjectRecordService.menopauseConsultDoctor(request));
    }

    /**
     * 根据项目id或者项目编码查询项目详情
     *
     * @param activityFindRequest
     * @return
     */
    @Override
    public Result<List<ActivityInfoVO>> getActivityInfos(@RequestBody ActivityFindRequest activityFindRequest) {
        return Result.success(activityProjectManageService.getActivityInfos(activityFindRequest));
    }

    /**
     * cms删除项目
     *
     * @param activityManageUpdateRequest
     * @return
     */
    @Override
    public Result<Void> delete(ActivityManageUpdateRequest activityManageUpdateRequest) {
        return activityProjectManageService.delete(activityManageUpdateRequest);
    }


    /**
     * 医生或者患者是否加入项目
     *
     * @param activityJoinRequest
     * @return
     */
    @Override
    public Result<Integer> joinProjectDoctorAndPatient(ActivityJoinRequest activityJoinRequest) {
        return activityProjectPatientService.joinProjectDoctorAndPatient(activityJoinRequest);
    }

    @Override
    public Result<ObservationDoctorJoinResponse> getObservationDoctorJoin(Long ucDoctorId) {
        return Result.success(activityProjectPatientService.getObservationDoctorJoin(ucDoctorId));
    }

    @Override
    public Result<List<ActivityRecordResponse>> getScaleRecordInfoList(ActivityRecordListRequest request) {
        return Result.success(activityProjectRecordService.getScaleRecordInfoList(request));
    }

    @Override
    public Result<Boolean> checkPatientHealthByScale(Long scaleResultId) {
        return Result.success(activityProjectRecordService.checkPatientHealthByScale(scaleResultId));
    }

    @Override
    public Result<Void> sendScaleResultMsgToGroup(SendScaleResultMsgRequest request) {
        activityProjectRecordService.sendScaleResultMsgToGroup(request);
        return Result.success();
    }

    @Override
    public Result<Void> handleBindUser(BindUserSourceInfo bindUserSourceInfo) {
        activityProjectPatientService.handleBindUser(bindUserSourceInfo);
        return Result.success();
    }

    @Override
    public PageResult<ActivityProjectDoctorDetailResponse> getProjectDoctorDetail(ActivityProjectDoctorDetailRequest activityProjectDoctorDetailRequest) {
        return activityProjectPatientService.getProjectDoctorDetail(activityProjectDoctorDetailRequest);
    }

    @Override
    public Result<Void> updateBacklog(BacklogUpdateRequest backlogUpdateRequest) {
        activityProjectPatientService.updateBacklog(backlogUpdateRequest);
        return Result.success();
    }

    @Override
    public Result<Void> manuallyRegister(ManuallyRegisterRequest manuallyRegisterRequest) {
        activityProjectPatientService.manuallyRegister(manuallyRegisterRequest);
        return Result.success();
    }

    @Override
    public Result<Void> updateAllBacklog(BacklogUpdateRequest backlogUpdateRequest) {
        activityProjectPatientService.updateAllBacklog(backlogUpdateRequest);
        return Result.success();
    }

    @Override
    public Result<DigitalMarketingProjectDetailVO> getActivityProjectDetailForDigital(Long projectId) {
        return Result.success(activityProjectManageService.getActivityProjectDetailForDigital(projectId));
    }

    @Override
    public Result<List<ActivityProjectDoctorDetailResponse>> getWillRegisterDigitalDoctor() {
        return Result.success(activityProjectPatientService.getWillRegisterDigitalDoctor());
    }

    @Override
    public Result<Integer> getQueryTaskScaleCount(ActivityOrgQueryRequest request) {
        return Result.success(activityProjectRecordService.getQueryTaskScaleCount(request));
    }

    @Override
    public Result<PageResult<SurveyDetailResponse>> pageQuerySurveyDetail(SurveyDetailRequest surveyDetailRequest) {
        return Result.success(activityProjectRecordService.pageQuerySurveyDetail(surveyDetailRequest));
    }

    @Override
    public Result<List<ActivityManageInfoResponse>> getActivityList(ActivityManageQueryListRequest request) {
        return Result.success(activityProjectManageService.getActivityList(request));
    }

    @Override
    public Result<Integer> getSourceByCode(String projectCode){
        return Result.success(activityProjectManageService.getSourceByCode(projectCode));
    }

    @Override
    public Result<Void> buildProjectEventTrace(ActivityEventTraceRequest request) {
        activityProjectManageService.buildProjectEventTrace(request);
        return Result.success();
    }

    @Override
    public Result<Map<Long, String>> queryProjectCodeMapByScaleIdList(List<Long> scaleIdList) {
        return Result.success(activityProjectManageService.queryProjectCodeMapByScaleIdList(scaleIdList));
    }

}
