package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.naiterui.ehp.bp.domain.activity.request.*;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.service.IPatientGroupV2Service;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.doctor.service.group.GroupFactory;
import com.naiterui.ehp.bs.doctor.utils.ResultHandleUtil;
import com.naiterui.ehp.bs.doctor.vo.activity.ActivityReleationVO;
import com.naiterui.ehp.bs.doctor.vo.activity.ActivityTemplateVO;
import com.naiterui.ehp.bs.doctor.vo.usercenter.PatientGroupUserDetailVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Autowired
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @Autowired
    private IPatientGroupV2Service patientGroupV2Service;

    @Autowired
    private GroupFactory groupFactory;

    @ApiOperation(value = "当前是否存在有效活动")
    @GetMapping("/ifExistValidActivity")
    public CommonResponse<Boolean> getCurrentIfExistValidActivity(Integer type){
        return CommonResponse.success(recomFeginClient.ifExistValidActivity(type));
    }

    @ApiOperation(value = "有效活动列表")
    @GetMapping("/validActivityList")
    public CommonResponse<List<ActivityTemplateVO>> validActivityList(Integer type){
        return CommonResponse.success(recomFeginClient.validActivityList(type));
    }

    @ApiOperation(value = "线下活动药品列表")
    @GetMapping("/medication/list")
    public CommonResponse<List<ActivityReleationVO>> activityMedicationList(Long activityTemplateId){
        return CommonResponse.success(recomFeginClient.activityMedicationList(activityTemplateId));
    }

    //todo 4.3 重构
    @ApiOperation(value = "批量退出临观组")
    @PostMapping(value = "/batchExitGroupByPatientIds")
    public CommonResponse<Void> batchExitGroupByPatientIds(@RequestBody BatchExitGroupRequest request) {
        ResponseVO<Void> responseVo = activityGroupPatientDetailService.batchExitGroupByPatientIds(request);
//        ResponseVO<Void> responseVo = groupFactory.getGroupServiceByAccountType(AccountTypeEnum.DOCTOR.getValue()).batchRemovePatientFromActivityGroup(request);
        return ResultHandleUtil.ResponseVoChangeToCommonResponse(responseVo);
    }

    //todo 4.3 重构
    @ApiOperation(value = "批量加入临观组")
    @PostMapping(value = "/batchJoinGroupByPatientIds")
    public CommonResponse<Void> batchJoinGroupByPatientIds(@RequestBody BatchJoinGroupRequest request) {
        ResponseVO<Void> responseVo = activityGroupPatientDetailService.batchJoinGroupByPatientIds(request);
//        ResponseVO<Void> responseVo = groupFactory.getGroupServiceByAccountType(AccountTypeEnum.DOCTOR.getValue()).batchAddPatientToActivityGroup(request);
        return ResultHandleUtil.ResponseVoChangeToCommonResponse(responseVo);
    }

    @ApiOperation(value = "查询是否有组解散")
    @GetMapping("/checkGroupIsDisband")
    public CommonResponse<Void> checkGroupIsDisband(Long doctorId){
        ResponseVO<Void> responseVo = activityGroupPatientDetailService.checkGroupIsDisband(doctorId);
        return ResultHandleUtil.ResponseVoChangeToCommonResponse(responseVo);
    }

    @ApiOperation(value = "查询是否有患者退组需要提示")
    @GetMapping("/checkPatientQuitGroupTip")
    public CommonResponse<Void> checkPatientQuitGroupTip(Long doctorId){
        ResponseVO<Void> responseVo = activityGroupPatientDetailService.checkPatientQuitGroupTip(doctorId);
        return ResultHandleUtil.ResponseVoChangeToCommonResponse(responseVo);
    }

    @ApiOperation(value = "单个患者临观换组确认")
    @PostMapping(value = "/operateSinglePatientChangeGroup")
    public CommonResponse<Void> operateSinglePatientChangeGroup(@RequestBody SinglePatientChangeGroupRequest request) {
        ResponseVO<Void> responseVo = activityGroupPatientDetailService.operateSinglePatientChangeGroup(request);
        return ResultHandleUtil.ResponseVoChangeToCommonResponse(responseVo);
    }

    @ApiOperation(value = "查询临观组详情")
    @GetMapping("/findActivityGroupDetailByDoctorIdAndActivityId")
    public ResponseVO<PatientGroupUserDetailVO> findActivityGroupDetailByDoctorIdAndActivityId(Long doctorId, Long activityId){
        PatientGroupUserDetailVO vo = patientGroupV2Service.findActivityGroupDetailByDoctorIdAndActivityId(doctorId, activityId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }

    @ApiOperation(value = "查询历史临观组详情")
    @GetMapping("/findActivityGroupHistoryDetailByDoctorIdAndActivityId")
    public ResponseVO<PatientGroupUserDetailVO> findActivityGroupHistoryDetailByDoctorIdAndActivityId(Long doctorId, Long activityId){
        PatientGroupUserDetailVO vo = patientGroupV2Service.findActivityGroupHistoryDetailByDoctorIdAndActivityId(doctorId, activityId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }

    @ApiOperation(value = "单个患者操作是否加入临观组")
    @PostMapping(value = "/singlePatientGroupDeal")
    public CommonResponse<Void> singlePatientJoinGroup(@RequestBody SinglePatientGroupDealRequest request) {
        ResponseVO<Void> responseVo = activityGroupPatientDetailService.singlePatientGroupDeal(request);
        return ResultHandleUtil.ResponseVoChangeToCommonResponse(responseVo);
    }

}
