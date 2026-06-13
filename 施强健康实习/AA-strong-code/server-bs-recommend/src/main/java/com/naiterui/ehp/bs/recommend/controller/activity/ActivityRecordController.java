package com.naiterui.ehp.bs.recommend.controller.activity;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.dto.ActivityDTO;
import com.naiterui.ehp.bs.recommend.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.recommend.service.IActivityRecordService;
import com.naiterui.ehp.bs.recommend.service.IActivityTemplateService;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityDetailVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityGroupDetailVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityRecordDetailInfoVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/prescription/activity")
public class ActivityRecordController {

    @Autowired
    private IActivityRecordService activityService;

    @Autowired
    private IActivityTemplateService activityTemplateService;

    @ApiOperation(value = "处方观察活动列表")
    @GetMapping("list")
    public CommonResponse<PageVO<ActivityVO>> getPrescriptionActivityList(ActivityDTO activityDTO) {
        return CommonResponse.success(activityService.getActivityListPage(activityDTO));
    }

    @ApiOperation(value = "处方观察活动详情")
    @GetMapping("detail")
    public CommonResponse<ActivityDetailVO> getActivityDetail(Long activityId) throws BusinessException {
        return CommonResponse.success(activityService.getActivityDetailById(activityId));
    }

    /**
     * 医助判定治疗状态
     *
     * @param activityId
     * @param cureStatus
     * @return
     */
    @PostMapping("/assertCure")
    @ApiOperation(value = "判定治疗状态", httpMethod = "POST")
    public CommonResponse<Boolean> updateCureStatus(@RequestParam(value = "activityId", required = false) Long activityId,
                                                    @RequestParam(value = "recommendId", required = false) Long recommendId,
                                                    @RequestParam(value = "prescriptionType", required = false) Integer prescriptionType,
                                                    @RequestParam("cureStatus") Integer cureStatus) throws BusinessException{
        return CommonResponse.success(activityService.updateCureStatus(activityId, recommendId, prescriptionType, cureStatus));
    }

    /**
     * 医助判定结算状态
     *
     * @param activityId
     * @param accountStatus
     * @return
     */
    @PostMapping("/assertAccount")
    @ApiOperation(value = "判定结算状态", httpMethod = "POST")
    public CommonResponse<Boolean> updateAccountStatus(@RequestParam("activityId") Long activityId,
                                                       @RequestParam("accountStatus") Integer accountStatus) throws BusinessException{
        return CommonResponse.success(activityService.updateAccountStatus(activityId, accountStatus));
    }

    /**
     * 活动分页列表
     *
     * @param activityInfoDTO
     * @return
     */
    @PostMapping("/getActivityInfoPage")
    @ApiOperation(value = "医助端-活动处方列表", httpMethod = "GET")
    public CommonResponse<PageResult<ActivityInfoBO>> getActivityInfoPage(@RequestBody @Valid ActivityInfoDTO activityInfoDTO) {
        return CommonResponse.success(activityService.getActivityPage(activityInfoDTO));
    }

    /**
     * 获取活动详情
     *
     * @param id
     * @return
     */
    @GetMapping("/getActivityById")
    @ApiOperation(value = "获取活动", httpMethod = "GET")
    public CommonResponse<ActivityVO> getActivityById(Long id) {
        return CommonResponse.success(activityService.getActivityById(id));
    }

    /**
     * 根据医生id，诊断id获取临观活动列表
     * @param doctorId
     * @param historyFlag（全病程4.3新增参数，标记是否为查询历史临观活动列表）
     * @param activityDiagnosisIds（全病程4.3新增参数，可根据诊断id查询活动）
     * @return
     */
    @GetMapping("/getActivityRecordListByDoctorId")
    @ApiOperation(value = "根据医生id获取临观活动列表", httpMethod = "GET")
    public CommonResponse<List<ActivityRecordBaseInfoVO>> getActivityRecordListByDoctorId(Long doctorId, Boolean historyFlag, String activityDiagnosisIds) {
        return CommonResponse.success(activityService.getActivityRecordListByDoctorId(doctorId, historyFlag, activityDiagnosisIds));
    }

    /**
     * 临观活动详情
     * @return
     */
    @GetMapping("/getActivityRecordDetail")
    @ApiOperation(value = "临观活动详情", httpMethod = "GET")
    public CommonResponse<ActivityGroupDetailVO> getActivityGroupDetail(Long activityId, Long doctorId) {
        return CommonResponse.success(activityService.getActivityGroupDetail(activityId, doctorId));
    }

    @GetMapping("/getActivityGroupDetailById")
    @ApiOperation(value = "临观活动详情（不包含患者列表）", httpMethod = "GET")
    public CommonResponse<ActivityRecordBaseInfoVO> getActivityGroupDetailById(Long activityId) {
        return CommonResponse.success(activityService.getActivityGroupDetailById(activityId));
    }

    @ApiOperation(value = "获取临观活动详情列表")
    @GetMapping("/getActivityTemplateDetail")
    public Result<List<ActivityRecordDetailInfoVO>> getActivityTemplateDetail(@RequestParam("doctorId") Long doctorId) {
        return Result.success(activityTemplateService.getActivityTemplateDetail(doctorId));
    }

    @ApiOperation(value = "判断当前是否存在活动中的临观活动")
    @GetMapping("/checkHasUnderwayActivity")
    public Result<Boolean> checkHasUnderwayActivity(@RequestParam(value = "doctorUcId",required = false) Long doctorUcId) {
        return Result.success(activityTemplateService.checkHasUnderwayActivity(doctorUcId));
    }

}
