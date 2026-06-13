package com.drstrong.health.assistant.controller.fullcourseservices;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.drstrong.health.assistant.facade.DiseaseCourseCycleFacade;
import com.drstrong.health.assistant.service.fullcourse.FullCourseServicesCacheManager;
import com.drstrong.health.assistant.service.fullcourse.IFullCourseServicesService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DiseaseCourseCycleQueryReq;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/4 16:58
 */
@RestController
@RequestMapping("/inner/fullCourseServices")
@Api(tags = "全病程服务")
public class FullCourseServicesController {
    @Resource
    private FullCourseServicesCacheManager fullCourseServicesCacheManager;

    @Resource
    private IFullCourseServicesService fullCourseServicesService;

    @Resource
    private DiseaseCourseCycleFacade diseaseCourseCycleFacade;


    @PostMapping("/pushFullCourseServicesFlag")
    @ApiOperation(value = "新增全病程服务标记")
    public Result<Void> pushFullCourseServicesFlag(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        fullCourseServicesCacheManager.pushFullCourseServicesFlag(ucDoctorId, ucPatientId);
        return Result.success();
    }

    @PostMapping("/removeFullCourseServicesFlag")
    @ApiOperation(value = "删除全病程服务标记")
    public Result<Void> removeFullCourseServicesFlag(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        fullCourseServicesCacheManager.removeFullCourseServicesFlag(ucDoctorId, ucPatientId);
        return Result.success();
    }

    @PostMapping("/wholePatientServiceCreateEvent")
    @ApiOperation(value = "创建全病程医助工单")
    public Result<Void> wholePatientServiceCreateEvent(@RequestParam(value = "isYesterday", required = false, defaultValue = "true") boolean isYesterday) {
        fullCourseServicesService.wholePatientServiceCreateEvent(isYesterday);
        return Result.success();
    }

    @PostMapping("/wholePatientServiceInvalidEvent")
    @ApiOperation(value = "失效全病程医助工单")
    public Result<Void> wholePatientServiceInvalidEvent(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        fullCourseServicesService.wholePatientServiceInvalidEvent(ucDoctorId, ucPatientId);
        return Result.success();
    }

    @GetMapping("/lastClosedLoopDiseaseCourseCycle")
    @ApiOperation(value = "医患最近一次已完成闭环的全病程记录")
    public Result<DiseaseCourseCycleResponse> lastClosedLoopDiseaseCourseCycle(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(diseaseCourseCycleFacade.lastClosedLoopDiseaseCourseCycle(ucDoctorId, ucPatientId));
    }

    @GetMapping("/query-effective-cycle")
    @ApiOperation(value = "查询医患有效的全病程周期")
    public Result<DiseaseCourseCycleResponse> queryEffectiveCycle(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(diseaseCourseCycleFacade.queryEffectiveCycle(ucDoctorId, ucPatientId));
    }

    @GetMapping("/query-cycle-by-specifyTime")
    @ApiOperation("查询指定时间的全病程周期")
    public Result<DiseaseCourseCycleResponse> querySpecifyTimeCycle(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                    @RequestParam("ucPatientId") Long ucPatientId,
                                                                    @RequestParam("specifyTime") String specifyTime) {
        return Result.success(diseaseCourseCycleFacade.querySpecifyTimeCycle(ucDoctorId, ucPatientId, LocalDateTimeUtil.parse(specifyTime, DateUtils.YY_MM_DD_HH_MM_SS)));
    }

    @GetMapping("/queryCycleByCycleStartTime")
    @ApiOperation("根据开始时间范围、结束时间范围查询全病程周期记录")
    public Result<List<DiseaseCourseCycleResponse>> queryCycleByCycleStartTime(@RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime) {
        return Result.success(diseaseCourseCycleFacade.queryCycleByCycleStartTime(LocalDateTimeUtil.parse(startTime, DateUtils.YY_MM_DD_HH_MM_SS), LocalDateTimeUtil.parse(endTime, DateUtils.YY_MM_DD_HH_MM_SS)));
    }

    @GetMapping("/queryDiseaseCourseCycleById")
    @ApiOperation("查询指定ID的全病程周期")
    public Result<DiseaseCourseCycleResponse> queryDiseaseCourseCycleById(@RequestParam("courseCycleId") Long courseCycleId) {
        return Result.success(diseaseCourseCycleFacade.queryDiseaseCourseCycleById(courseCycleId));
    }

    @PostMapping("/queryDiseaseCourseCycle/list")
    @ApiOperation("查询全病程周期列表")
    public Result<List<DiseaseCourseCycleResponse>> queryDiseaseCourseCycleList(@RequestBody DiseaseCourseCycleQueryReq req) {
        return Result.success(diseaseCourseCycleFacade.queryDiseaseCourseCycleList(req));
    }

    @ApiOperation("查询医患的全病程周期列表")
    @GetMapping("/queryDiseaseCourseCycle/listById")
    public Result<List<DiseaseCourseCycleResponse>> queryDiseaseCourseCycleListById(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        return Result.success(diseaseCourseCycleFacade.queryDiseaseCourseCycleListById(ucDoctorId, ucPatientId));
    }
}
