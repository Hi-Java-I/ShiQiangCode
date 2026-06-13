package com.drstrong.health.assistant.controller;

import cn.hutool.core.lang.Assert;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.request.dataStatistics.PerformanceStatisticsReq;
import com.drstrong.health.assistant.model.response.*;
import com.drstrong.health.assistant.model.response.DataAnalyseWorkOrderPointsResp;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceStatisticsResp;
import com.drstrong.health.assistant.model.response.excel.WorkOrderPointExcel;
import com.drstrong.health.assistant.service.IDataAnalyseService;
import com.drstrong.health.assistant.service.IDataCompleteService;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/doctor-assistant/data-analyse")
@Api(tags = "医生助手-绩效统计")
@Slf4j
public class DataAnalyseController {

    @Resource
    private IDataAnalyseService dataAnalyseService;

    @Resource
    private IDataCompleteService dataCompleteService;

    /**
     * 定时任务执行入口
     *
     * @param isFirst 是否上线初始化数据？
     */
    @PostMapping("init")
    public Result<Void> initDoctorAssistantDataAnalyse(@RequestParam(value = "isFirst", defaultValue = "false") Boolean isFirst) {
        log.info("数据中心月统计 isFirst：{}", isFirst);
        dataAnalyseService.initDoctorAssistantDataAnalyse(isFirst);
        return Result.success();
    }

    @PostMapping("/syncWorkTime")
    public Result<Void> syncWorkTime(@RequestBody(required = false) Long time) {
        log.info("开始更新医生助手坐班时长 time:{}", time);
        dataAnalyseService.syncWorkTime(time);
        return Result.success();
    }

    @PostMapping("/initEffectiveBusinessType")
    public Result<Void> initEffectiveBusinessType() {
        log.info("同步工单类型接口");
        dataAnalyseService.initEffectiveBusinessType();
        return Result.success();
    }

    @PostMapping("/initWorkPointBusinessType")
    public Result<Void> initWorkPointBusinessType() {
        log.info("同步工单类型接口");
        dataAnalyseService.initWorkPointBusinessType();
        return Result.success();
    }


    @PostMapping("/syncEffectiveWork")
    public Result<Void> syncEffectiveWork(@RequestBody(required = false) Long time) {
        log.info("开始更新有效工单 time:{}", time);
        dataAnalyseService.syncEffectiveWork(time);
        return Result.success();
    }

    @PostMapping("/syncWorkPoints")
    public Result<Void> syncWorkPoints(@RequestBody(required = false) Long time) {
        log.info("开始更新工单积分 time:{}", time);
        dataAnalyseService.syncWorkPoints(time);
        return Result.success();
    }

    @PostMapping("/syncSatisfactionEvaluation")
    public Result<Void> syncSatisfactionEvaluation(@RequestParam(value = "time",required = false) Long time) {
        log.info("开始更新满意的评价 time:{}", time);
        dataAnalyseService.syncSatisfactionEvaluation(time);
        return Result.success();
    }


    @PostMapping("/syncFinishWork")
    public Result<Void> syncFinishWork(@RequestBody(required = false) Long time) {
        log.info("开始更新完成工单数量 time:{}", time);
        dataAnalyseService.syncFinishWork(time);
        return Result.success();
    }

    @PostMapping("/page")
    @ApiOperation(value = "数据中列表分页查询")
    public Result<PageResult<DataAnalyseResponse>> page(@RequestBody DataAnalyseRequest request) {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new BusinessException("筛选时间不得为空");
        return Result.success(dataAnalyseService.page(request));
    }

    @PostMapping("/dataAnalyse/page")
    @ApiOperation(value = "健管绩效数据统计")
    public Result<PageResult<PerformanceStatisticsResp>> listPerformanceStatistics(@RequestBody PerformanceStatisticsReq request) {
        return Result.success(dataAnalyseService.listPerformanceStatistics(request));
    }


    @PostMapping("/listDataComplete")
    @ApiOperation(value = "数据中列表-数据完善度")
    @Deprecated
    public Result<DataAnalyseDataCompeteResp> listDataComplete(@RequestBody DataAnalyseRequest request) {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new BusinessException("筛选时间不得为空");
        Assert.isTrue(request.getUcUserId() != null, () -> new BusinessException("用户ID不得为空"));
        return Result.success(dataCompleteService.listDataComplete(request));
    }


    @PostMapping("/pageEffectiveWork")
    @ApiOperation(value = "数据中列表-有效工单")
    public Result<PageResult<DataAnalyseWorkOrderPointsResp>> pageEffectiveWork(@RequestBody DataAnalyseRequest request) {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new BusinessException("筛选时间不得为空");
        Assert.isTrue(request.getUcUserId() != null, () -> new BusinessException("用户ID不得为空"));
        return Result.success(dataAnalyseService.pageEffectiveWork(request));
    }


    @PostMapping("/pageWorkPoints")
    @ApiOperation(value = "数据中列表-工单积分")
    public Result<PageResult<DataAnalyseWorkOrderPointsResp>> pageWorkPoints(@RequestBody DataAnalyseRequest request) {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new BusinessException("筛选时间不得为空");
        Assert.isTrue(request.getUcUserId() != null, () -> new BusinessException("用户ID不得为空"));
        return Result.success(dataAnalyseService.pageWorkPoints(request));
    }

    @PostMapping("/excelEffectiveWork")
    @ApiOperation(value = "数据中列表-有效工单-导出")
    public void excelEffectiveWork(@RequestBody DataAnalyseRequest request, HttpServletResponse response)throws IOException {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new BusinessException("筛选时间不得为空");
        Assert.isTrue(request.getUcUserId() != null, () -> new BusinessException("用户ID不得为空"));
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("有效工单", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<WorkOrderPointExcel> list = dataAnalyseService.excelEffectiveWork(request);
        Assert.isFalse(CollectionUtils.isEmpty(list), () -> new BusinessException("数据为空"));
        EasyExcel.write(response.getOutputStream(), WorkOrderPointExcel.class).sheet("有效工单").excludeColumnFiledNames(Collections.singleton("pointsNum")).doWrite(list);
    }


    @PostMapping("/excelWorkPoints")
    @ApiOperation(value = "数据中列表-工单积分-导出")
    public void excelWorkPoints(@RequestBody DataAnalyseRequest request, HttpServletResponse response)throws IOException {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new BusinessException("筛选时间不得为空");
        Assert.isTrue(request.getUcUserId() != null, () -> new BusinessException("用户ID不得为空"));
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("工单积分", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<WorkOrderPointExcel> list = dataAnalyseService.excelWorkPoints(request);
        Assert.isFalse(CollectionUtils.isEmpty(list), () -> new BusinessException("数据为空"));
        EasyExcel.write(response.getOutputStream(), WorkOrderPointExcel.class).sheet("工单积分").doWrite(list);
    }


    @PostMapping("/excel")
    @ApiOperation(value = "数据中心数据导出")
    public void excel(@RequestBody DataAnalyseRequest request, HttpServletResponse response) throws IOException {
        if (request.getStatDateBegin() == null || request.getStatDateEnd() == null)
            throw new BusinessException("筛选时间不得为空");
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("医生助手数据统计表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<DataAnalyseResponse> list = dataAnalyseService.list(request);
        Assert.isFalse(CollectionUtils.isEmpty(list), () -> new BusinessException("数据为空"));
        EasyExcel.write(response.getOutputStream(), DataAnalyseResponse.class).sheet("医生助手数据统计表").doWrite(list);

    }

}
