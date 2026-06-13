package com.drstrong.health.cure.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.cure.ReserveStatisticsResponse;
import com.drstrong.health.cure.dto.DrReserveStatisticsDTO;
import com.drstrong.health.cure.service.reserve.IDrReserveStatisticsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Api(tags = "医生复诊预约统计")
@RequestMapping("/cure/drReserve")
public class DrReserveStatisticsController {

    @Autowired
    IDrReserveStatisticsService drReserveStatisticsService;


    @ApiOperation("明日预约复诊列表")
    @PostMapping("/statistics/list")
    public CommonResponse<PageResult<ReserveStatisticsResponse>> getReserveStatistics(@RequestBody DrReserveStatisticsDTO drReserveStatisticsDTO) {

        return CommonResponse.success(drReserveStatisticsService.getReserveStatisticsList(drReserveStatisticsDTO));
    }

    @ApiOperation("已读明日预约复诊")
    @PostMapping("/statistics/read")
    public CommonResponse<Boolean> readReserveStatistics(@RequestBody DrReserveStatisticsDTO drReserveStatisticsDTO) {

        return CommonResponse.success(drReserveStatisticsService.readReserveStatistics(drReserveStatisticsDTO));
    }

    @ApiOperation("清除明日预约复诊所有未读")
    @PostMapping("/statistics/readAll")
    public CommonResponse<Boolean> readAllReserveStatistics(@RequestBody DrReserveStatisticsDTO drReserveStatisticsDTO) {

        return CommonResponse.success(drReserveStatisticsService.readAllReserveStatistics(drReserveStatisticsDTO));
    }

}
