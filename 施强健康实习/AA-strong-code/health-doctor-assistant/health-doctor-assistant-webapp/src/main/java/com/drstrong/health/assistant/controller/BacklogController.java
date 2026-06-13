package com.drstrong.health.assistant.controller;


import com.drstrong.health.assistant.model.request.BacklogDoctorTeamConsultRequest;
import com.drstrong.health.assistant.model.request.BacklogRequest;
import com.drstrong.health.assistant.model.request.InvalidHealthTaskBacklogRequest;
import com.drstrong.health.assistant.model.response.BacklogExtVO;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogCountStatisticsVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogDoctorConsultVO;
import com.drstrong.health.assistant.model.response.backlog.BacklogDoctorTeamConsultVO;
import com.drstrong.health.assistant.service.IBacklogService;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.OtherBacklogReq;
import com.drstrong.health.common.response.doctorassistant.BacklogCategoryTypeVO;
import com.drstrong.health.common.response.doctorassistant.DoctorWorkbenchBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.OtherBacklogInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 待办日程表 前端控制器
 * </p>
 *
 * @author xushaohua
 * @since 2022-06-30
 */
@RestController
@RequestMapping("/backlog")
@Api(tags = "待办表")
public class BacklogController {

    @Autowired
    private IBacklogService backlogService;

    @Autowired
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    /**
     * 医生工作台首页【重要】待办信息
     *
     * @return
     */
    @GetMapping("/workbench/homepage/important")
    @ApiOperation("医生工作台首页待办")
    public Result<DoctorWorkbenchBacklogInfoVO> workbenchHomepage() {
        return Result.success(backlogService.workbenchHomepage(UserUtil.getUserId()));
    }

    /**
     * 医生工作台【其他】待办信息
     *
     * @return
     */
    @PostMapping("/workbench/homepage/other")
    @ApiOperation("医生工作台首页待办")
    public Result<PageResult<OtherBacklogInfoVO>> workbenchOther(@RequestBody OtherBacklogReq otherBacklogReq) {
        otherBacklogReq.setDoctorUcId(UserUtil.getUserId());
        return Result.success(backlogService.workbenchOtherBacklogInfo(otherBacklogReq));
    }

    /**
     * 获取其他待办分类类型列表
     *
     * @return
     */
    @GetMapping("/workbench/other/getBacklogCategoryTypeEnumList")
    @ApiOperation("获取其他待办分类类型列表")
    public Result<List<BacklogCategoryTypeVO>> getBacklogCategoryTypeEnumList() {
        return Result.success(backlogService.getBacklogCategoryTypeEnumList());
    }

    @GetMapping("/workbench/getBackLogByDate")
    @ApiOperation("根据日期获取待办日期列表")
    public Result<List<String>> getBackLogByDate(@RequestParam(value = "businessType", required = false) Integer businessType,
                                                 @RequestParam(value = "backlogStatus", required = false) Integer backlogStatus,
                                                 @RequestParam("startDateStr") String startDateStr,
                                                 @RequestParam("endDateStr") String endDateStr) throws Exception {
        return Result.success(backlogService.getBackLogByDate(businessType, backlogStatus, startDateStr, endDateStr));
    }

    @GetMapping("/getNextBackLogId")
    @ApiOperation(value = "获取下一个待办ID")
    public Result<Long> getNextBackLogBussinessId(@RequestParam("bussinessType") Integer bussinessType, @RequestParam("previousBussinessId") Long previousBussinessId) {
        return Result.success(backlogService.getNextBackLogBussinessId(bussinessType, previousBussinessId));
    }

    @GetMapping("/getNextBackLogInfo")
    @ApiOperation(value = "获取下一个待办ID")
    public Result<BacklogExtVO> getNextBackLogInfo(@RequestParam("bussinessType") Integer bussinessType, @RequestParam("previousBussinessId") Long previousBussinessId) {
        return Result.success(backlogService.getNextBackLogInfoExt(bussinessType, previousBussinessId));
    }

    /**
     * 医生待办列表
     *
     * @param backlogRequest
     * @return
     */
    @PostMapping("/doctor/list")
    @ApiOperation(value = "医生待办列表")
    public Result<PageResult<BacklogVO>> doctorBacklogList(@RequestBody @Valid BacklogRequest backlogRequest) {
        // 为了兼容旧版本医生客户端，此接口只查询医生预约挂号待办
        backlogRequest.setBusinessType(BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue());
        return backlogService.doctorBacklogList(backlogRequest);
    }

    /**
     * 医生待办列表V2
     * 为了兼容旧版本客户端，添加此新接口，新版本客户端使用新接口v2，旧版本客户端只查询医生预约挂号待办
     *
     * @param backlogRequest
     * @return
     */
    @PostMapping("/doctor/list/v2")
    @ApiOperation(value = "医生待办列表V2")
    public Result<PageResult<BacklogVO>> doctorBacklogListV2(@RequestBody @Valid BacklogRequest backlogRequest) {
        return backlogService.doctorBacklogList(backlogRequest);
    }

    @GetMapping("/doctor/close")
    @ApiOperation(value = "完成医生待办")
    public Result<Void> closeBacklog(@RequestParam("backlogId") Long backlogId) {
         backlogService.closeBacklog(backlogId);
         return Result.success();
    }

    /**
     * 医生数统计
     *
     * @param ucDoctorId
     * @return
     */
    @PostMapping("/doctor/count")
    @ApiOperation(value = "医生待办数统计")
    public Result<Integer> doctorBacklogCount(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return backlogService.doctorBacklogCount(ucDoctorId);
    }

    /**
     * 医生待办数统计,包括超时和未超时
     *
     * @param ucDoctorId
     * @return
     */
    @PostMapping("/doctor/statistics")
    @ApiOperation(value = "医生待办数统计")
    public Result<BacklogCountStatisticsVO> doctorBacklogCountStatistics(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return backlogService.doctorBacklogCountStatistics(ucDoctorId);
    }

    /**
     * 修复数据
     *
     * @return
     */
    @PostMapping("/doctor/repair")
    @ApiOperation(value = "修复数据")
    public Result<Void> doctorBacklogRepair() {
        return backlogService.doctorBacklogRepair();
    }

    /**
     * 修复数据，businessType=0时，remark字段存储groupId
     *
     * @return
     */
    @PostMapping("/doctor/repairBusinessTypeRemark")
    @ApiOperation(value = "修复数据，businessType=0时，remark字段存储groupId")
    public Result<Void> repairBusinessTypeRemark() {
        return backlogService.repairBusinessTypeRemark();
    }

    @PostMapping("/doctor/invalidThirdPartyHealthTaskBacklogForCMS")
    @ApiOperation(value = "失效三方调用健康接口生成的医生待办（CMS端待办开关）")
    public Result<Void> invalidThirdPartyHealthTaskBacklogForCms(@RequestBody InvalidHealthTaskBacklogRequest request) {
        backlogService.invalidThirdPartyHealthTaskBacklogForCms(request);
        return Result.success();
    }

    @GetMapping("/getBacklogDoctorTeamConsultById")
    @ApiOperation(value = "获取医生团队待接诊代办详情")
    public Result<BacklogDoctorTeamConsultVO> getBacklogDoctorTeamConsultById(@RequestParam("backlogId") Long backlogId) {
        return Result.success(backlogService.getBacklogDoctorTeamConsultById(backlogId));
    }

    @PostMapping("/processPendingConsult")
    @ApiOperation(value = "医生团队医生处理待接诊代办")
    public Result<BacklogDoctorConsultVO> processPendingConsult(@RequestBody BacklogDoctorTeamConsultRequest request) {
        return Result.success(backlogService.processPendingConsult(request));
    }

    @GetMapping("/singlePushBacklogNotice/test")
    @ApiOperation(value = "推送个推待办通知(测试)")
    public Result<BacklogDoctorConsultVO> processPendingConsult(@RequestParam("backlogId") Long backlogId) {
        backlogGetuiPushHandler.singlePushBacklogNotice(backlogId, UserUtil.getUserId());
        return Result.success();
    }

}
