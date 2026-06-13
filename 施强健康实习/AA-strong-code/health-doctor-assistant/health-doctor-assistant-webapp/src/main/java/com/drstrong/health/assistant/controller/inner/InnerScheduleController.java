package com.drstrong.health.assistant.controller.inner;


import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.model.dto.ScheduleDelDTO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeDetailVO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeVO;
import com.drstrong.health.assistant.service.IAdScheduleThemeService;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 内部接口
 * </p>
 *
 * @author zzw
 * @since 2022-10-14
 */
@RestController
@RequestMapping("/inner/doctor-assistant/schedule")
@Slf4j
public class InnerScheduleController {

    @Autowired
    private IAdScheduleThemeService scheduleThemeService;

    @PostMapping("bd/addSchedule")
    public Result<Boolean> addScheduleTheme(@RequestBody ScheduleAddDTO dto) {
        return Result.success(scheduleThemeService.addSchedultTheme(dto));
    }

    @PostMapping("bd/delSchedule")
    public Result<Boolean> delScheduleById(@RequestBody ScheduleDelDTO dto) {
        return Result.success(scheduleThemeService.delScheduleThemeById(dto));
    }

    @GetMapping("bd/queryByBdUcId")
    public Result<List<ScheduleThemeVO>> queryScheduleByBdId(@RequestParam("bdUcId") Long bdUcId, @RequestParam(value = "scheduleDate", required = false) LocalDate scheduleDate) {
        return Result.success(scheduleThemeService.querySchedultByBdId(bdUcId, scheduleDate));
    }

    @GetMapping("bd/queryById")
    public Result<ScheduleThemeVO> queryScheduleById(@RequestParam("id") Long id) {
        return Result.success(scheduleThemeService.querySchedultById(id));
    }

    @GetMapping("bd/queryDetailScheduleById")
    public Result<ScheduleThemeDetailVO> queryDetailScheduleById(@RequestParam("id") Long id) {
        return Result.success(scheduleThemeService.queryDetailScheduleById(id));
    }

    @GetMapping("bd/queryScheduleUnReadCount")
    public Result<Map<Object, Object>> queryScheduleUnReadCount(@RequestParam("bdUcId") Long bdUcId, @RequestParam(value = "scheduleDate", required = false) LocalDate scheduleDate) {
        return Result.success(scheduleThemeService.queryScheduleUnReadCount(bdUcId, scheduleDate));
    }

    @GetMapping("/loseEfficacyByPresId")
    public Result<Boolean> loseEfficacySchedule(@RequestParam("presType") Integer presType, @RequestParam("presId") Long presId) {
        return Result.success(scheduleThemeService.loseEfficacySchedule(presType, presId));
    }

}
