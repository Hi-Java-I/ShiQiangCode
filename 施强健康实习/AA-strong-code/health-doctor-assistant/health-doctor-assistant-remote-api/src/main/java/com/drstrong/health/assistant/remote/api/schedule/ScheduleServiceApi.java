package com.drstrong.health.assistant.remote.api.schedule;


import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.model.dto.ScheduleDelDTO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeDetailVO;
import com.drstrong.health.assistant.model.response.schedule.ScheduleThemeVO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/schedule")
public interface ScheduleServiceApi {

    /**
     * bd添加日程
     *
     * @return
     */
    @ApiOperation("bd添加日程")
    @PostMapping("/bd/addSchedule")
    Result<Boolean> addScheduleTheme(@RequestBody ScheduleAddDTO dto);

    /**
     * bd删除日程
     *
     * @param dto
     * @return
     */
    @ApiOperation("bd删除日程")
    @PostMapping("/bd/delSchedule")
    Result<Boolean> delScheduleById(@RequestBody ScheduleDelDTO dto);


    /**
     * bd日程查询
     *
     * @param bdUcId
     * @param scheduleDate
     * @return
     */
    @ApiOperation("bd日程查询")
    @GetMapping("/bd/queryByBdUcId")
    Result<List<ScheduleThemeVO>> queryScheduleByBdId(@RequestParam("bdUcId") Long bdUcId, @RequestParam(value = "scheduleDate", required = false) LocalDate scheduleDate);

    /**
     * 日程查询
     *
     * @param id
     * @return
     */
    @ApiOperation("bd日程查询")
    @GetMapping("/bd/queryById")
    Result<ScheduleThemeVO> queryScheduleById(@RequestParam("id") Long id);

    @ApiOperation("bd日程详情查询")
    @GetMapping("/bd/queryDetailScheduleById")
    Result<ScheduleThemeDetailVO> queryDetailScheduleById(@RequestParam("id") Long id);
    /**
     * 查询bd日程未读数
     *
     * @param bdUcId
     * @return
     */
    @ApiOperation("查询bd日程未读数")
    @GetMapping("/bd/queryScheduleUnReadCount")
    Result<Map<Object, Object>> queryScheduleUnReadCount(@RequestParam("bdUcId") Long bdUcId, @RequestParam(value = "scheduleDate", required = false) LocalDate scheduleDate);

    /**
     * 通过处方id、类型失效日程
     *
     * @param presType
     * @param presId
     * @return
     */
    @ApiOperation("失效日程")
    @GetMapping("/loseEfficacyByPresId")
    Result<Boolean> loseEfficacySchedule(@RequestParam("presType") Integer presType, @RequestParam("presId") Long presId);
}
