package com.drstrong.health.assistant.controller;


import com.drstrong.health.assistant.model.request.schedule.SchedulePageRequest;
import com.drstrong.health.assistant.model.response.schedule.WorkScheduleVO;
import com.drstrong.health.assistant.service.IWorkScheduleService;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 工作日程 前端控制器
 * </p>
 *
 * @author lx
 * @since 2022-08-13
 */
@RestController
@RequestMapping("/work-schedule")
@Api(tags = "日程")
public class WorkScheduleController {

    @Autowired
    IWorkScheduleService workScheduleService;

    /**
     * 获取医生日程绿点统计
     *
     * @param ucDoctorId 医生用户中心id
     * @param startTime  开始时间，格式yyyy-MM-dd
     * @param endTime    结束时间，格式yyyy-MM-dd
     * @return {@link Result}<{@link List}<{@link String}>>
     */
    @GetMapping("/doctor/day/statistics")
    @ApiOperation(value = "获取医生日程绿点统计")
    public Result<List<String>> getDoctorDayStatistics(@RequestParam Long ucDoctorId, @RequestParam String startTime, @RequestParam String endTime){
        return workScheduleService.getDayStatistics(ucDoctorId, UserTypeEnum.DOCTOR.getValue(), startTime, endTime);
    }

    /**
     * 获取医生某一天的日程列表
     *
     * @param schedulePageRequest
     * @return {@link Result}<{@link PageResult}<{@link WorkScheduleVO}>>
     */
    @PostMapping("/doctor/one-day/list")
    @ApiOperation(value = "获取医生某一天的日程列表")
    public Result<PageResult<WorkScheduleVO>> listDoctorOneDayWorkSchedule(@RequestBody @Valid SchedulePageRequest schedulePageRequest){
        schedulePageRequest.setOwnerType(UserTypeEnum.DOCTOR.getValue());
        return workScheduleService.listOneDayWorkSchedule(schedulePageRequest);
    }

    /**
     * 根据唯一码查询日程
     *
     * @return {@link Result}<{@link PageResult}<{@link WorkScheduleVO}>>
     */
    @GetMapping("/doctor/selectByBusinessTypeAndId")
    @ApiOperation(value = "根据唯一码查询日程")
    public Result<WorkScheduleVO> selectByBusinessTypeAndId(@RequestParam("businessType") Integer businessType,@RequestParam("businessId") String businessId){
        return workScheduleService.selectByBusinessTypeAndId(businessType,businessId);
    }
}
