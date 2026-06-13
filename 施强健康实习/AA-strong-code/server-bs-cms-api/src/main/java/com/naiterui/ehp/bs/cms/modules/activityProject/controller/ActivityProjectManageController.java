package com.naiterui.ehp.bs.cms.modules.activityProject.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.enums.ThirdPartyRegisterExamineEnum;
import com.drstrong.health.user.api.ActivityProjectManageFacade;
import com.drstrong.health.user.dto.request.activity.*;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityOrgInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorDetailResponse;
import com.drstrong.health.user.dto.response.activity.SurveyDetailResponse;
import com.drstrong.health.user.enums.ActivityProjectStatusEnum;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.file.enums.FileUploadEnum;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cms/activityProject/")
public class ActivityProjectManageController {


    @Resource
    private ActivityProjectManageFacade activityProjectManageFacade;

    @Resource
    private FileService fileService;

    @PostMapping("/pageQuerySurveyDetail")
    Result<PageResult<SurveyDetailResponse>> pageQuerySurveyDetail(@RequestBody SurveyDetailRequest surveyDetailRequest) {
        Long userId = UserUtils.getUser().getId();
        surveyDetailRequest.setOperateId(userId);
        return activityProjectManageFacade.pageQuerySurveyDetail(surveyDetailRequest);
    }

    @PostMapping("/page")
    @PreAuthorize("hasPermission(authenticated,'act:manage:page')")
    public Result<PageResult<ActivityManageInfoResponse>> page(@RequestBody ActivityManageQueryRequest activityManageQueryRequest) {
        return activityProjectManageFacade.page(activityManageQueryRequest);
    }

    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'act:manage:save')")
    public Result<Void> save(@RequestBody @Validated ActivityManageSaveRequest activityManageSaveRequest) {
        return activityProjectManageFacade.save(activityManageSaveRequest);
    }


    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'act:manage:update')")
    public Result<Void> update(@RequestBody @Validated ActivityManageUpdateRequest activityManageUpdateRequest) {
        return activityProjectManageFacade.update(activityManageUpdateRequest);
    }

    @PostMapping("/updateContent")
    @PreAuthorize("hasPermission(authenticated,'act:manage:updateContent')")
    Result<Void> updateContent(@RequestBody ActivityManageUpdateRequest activityManageUpdateRequest) {
        return activityProjectManageFacade.updateContent(activityManageUpdateRequest);
    }

    @PostMapping("/orgInfoPage")
    @PreAuthorize("hasPermission(authenticated,'act:manage:orgInfoPage')")
    Result<PageResult<ActivityOrgInfoResponse>> orgPage(@RequestBody ActivityOrgQueryRequest activityOrgQueryRequest) {
        Long userId = UserUtils.getUser().getId();
        activityOrgQueryRequest.setOperatorId(userId);
        return activityProjectManageFacade.orgPage(activityOrgQueryRequest);
    }

    @PostMapping("/orgInfoUpdate")
    @PreAuthorize("hasPermission(authenticated,'act:manage:orgInfoUpdate')")
    Result<Void> orgUpdate(@RequestBody ActivityOrgUpdateRequest activityOrgUpdateRequest) {
        return activityProjectManageFacade.orgUpdate(activityOrgUpdateRequest);
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@NotNull(message = "上传文件不能为null") MultipartFile file) throws IOException, BusinessException {
        List<String> urls = fileService.uploadWithFiles(FileUploadEnum.ACTIVITY_IMG.getCode(), new MultipartFile[]{file});
        return ResponseEntity.ok(Optional.ofNullable(urls).map(list -> list.get(0)).orElse(""));
    }

    @PostMapping("/delete")
    @PreAuthorize("hasPermission(authenticated,'act:manage:delete')")
    public Result<Void> delete(@RequestBody ActivityManageUpdateRequest activityManageUpdateRequest) {
        return activityProjectManageFacade.delete(activityManageUpdateRequest);
    }

    @PostMapping("/getActivityInfos")
    @PreAuthorize("hasPermission(authenticated,'act:manage:getActivityInfos')")
    public Result<List<ActivityInfoVO>> getActivityInfos(@RequestBody ActivityFindRequest activityFindRequest) {
        return activityProjectManageFacade.getActivityInfos(activityFindRequest);
    }

    @GetMapping("/status")
    public Result<List<DictVO>> activityStatus() {
        ActivityProjectStatusEnum[] values = ActivityProjectStatusEnum.values();
        List<DictVO> dictVOS = new ArrayList<>();
        for (ActivityProjectStatusEnum value : values) {
            DictVO dictVO = new DictVO();
            dictVO.setCode(String.valueOf(value.getValue()));
            dictVO.setValue(value.getDescription());
            dictVOS.add(dictVO);
        }
        return Result.success(dictVOS);

    }

    /**
     * 获取项目详情
     *
     * @param activityProjectDoctorDetailRequest
     * @return
     */
    @PostMapping("/getProjectDoctorDetail")
    @PreAuthorize("hasPermission(authenticated,'act:manage:getProjectDoctorDetail')")
    public Result<PageResult<ActivityProjectDoctorDetailResponse>> getProjectDoctorDetail(@RequestBody ActivityProjectDoctorDetailRequest activityProjectDoctorDetailRequest) {
        PageResult<ActivityProjectDoctorDetailResponse> pageResult = activityProjectManageFacade.getProjectDoctorDetail(activityProjectDoctorDetailRequest);
        return Result.success(pageResult);
    }

    /**
     * 获取第三方注册状态
     *
     * @return
     */
    @GetMapping("/thirdRegisterStatus")
    public Result<List<DictVO>> getThirdRegisterStatus() {
        ThirdPartyRegisterExamineEnum[] values = ThirdPartyRegisterExamineEnum.values();
        List<DictVO> dictVOS = new ArrayList<>();
        for (ThirdPartyRegisterExamineEnum value : values) {
            DictVO dictVO = new DictVO();
            dictVO.setCode(String.valueOf(value.getValue()));
            dictVO.setValue(value.getDescription());
            dictVOS.add(dictVO);
        }
        return Result.success(dictVOS);
    }

    /**
     * cms参与项目医生打开/关闭待办
     *
     * @param backlogUpdateRequest
     * @return
     */
    @PostMapping("/updateBacklog")
    @PreAuthorize("hasPermission(authenticated,'act:manage:updateBacklog')")
    public Result<Void> updateBacklog(@RequestBody BacklogUpdateRequest backlogUpdateRequest) {
        return activityProjectManageFacade.updateBacklog(backlogUpdateRequest);
    }

    /**
     * 手动注册
     *
     * @param manuallyRegisterRequest
     * @return
     */
    @PostMapping("/manuallyRegister")
    @PreAuthorize("hasPermission(authenticated,'act:manage:manuallyRegister')")
    public Result<Void> manuallyRegister(@RequestBody ManuallyRegisterRequest manuallyRegisterRequest) {
        return activityProjectManageFacade.manuallyRegister(manuallyRegisterRequest);
    }

    /**
     * cms参与项目医生打开/关闭待办
     *
     * @param backlogUpdateRequest
     * @return
     */
    @PostMapping("/updateAllBacklog")
    @PreAuthorize("hasPermission(authenticated,'act:manage:updateAllBacklog')")
    public Result<Void> updateAllBacklog(@RequestBody BacklogUpdateRequest backlogUpdateRequest) {
        return activityProjectManageFacade.updateAllBacklog(backlogUpdateRequest);
    }

    /**
     * 查询任务数合计
     *
     * @param request
     * @return
     */
    @PostMapping("/getQueryTaskScaleCount")
    @PreAuthorize("hasPermission(authenticated,'act:manage:getQueryTaskScaleCount')")
    public Result<Integer> getQueryTaskScaleCount(@RequestBody ActivityOrgQueryRequest request) {
        Long userId = UserUtils.getUser().getId();
        request.setOperatorId(userId);
        return activityProjectManageFacade.getQueryTaskScaleCount(request);
    }

}
