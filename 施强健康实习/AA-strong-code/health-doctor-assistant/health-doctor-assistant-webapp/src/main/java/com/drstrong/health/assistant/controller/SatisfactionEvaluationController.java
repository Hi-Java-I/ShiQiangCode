package com.drstrong.health.assistant.controller;


import com.alibaba.excel.EasyExcel;
import com.drstrong.health.assistant.model.request.SatisfactionEvaluationRequest;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationVO;
import com.drstrong.health.assistant.model.response.excel.SatisfactionEvaluationExcel;
import com.drstrong.health.assistant.service.IDaSatisfactionEvaluationService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 满意度评价 前端控制器
 * </p>
 *
 * @author zzw
 * @since 2023-02-12
 */
@RestController
@RequestMapping("/satisfactionEvaluation")
@Api(tags = "满意度评价")
public class SatisfactionEvaluationController {

    @Autowired
    private IDaSatisfactionEvaluationService evaluationService;

    @PostMapping("/page-list")
    @ApiOperation(value = "满意度分页列表")
    public Result<PageResult<SatisfactionEvaluationVO>> evaluationPageList(@RequestBody SatisfactionEvaluationRequest request) {
        return Result.success(evaluationService.evaluationPageList(request));
    }


    @PostMapping("/list/export")
    @ApiOperation("满意度评价列表查询并导出")
    public void workOrderExport(@RequestBody SatisfactionEvaluationRequest request, HttpServletResponse response) throws IOException {
        List<SatisfactionEvaluationExcel> satisfactionEvaluationExcels = evaluationService.exportSatisfactionEvaluation(request);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //防止中文乱码
        String fileName = URLEncoder.encode("满意度评价导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SatisfactionEvaluationExcel.class).sheet("满意度评价导出明细").doWrite(satisfactionEvaluationExcels);
    }

    @PostMapping("/getEvaluationStatus")
    @ApiOperation(value = "根据满意度评价id获取状态")
    public Result<Integer> getEvaluationStatus(@RequestBody SatisfactionEvaluationRequest request) {
        return Result.success(evaluationService.getEvaluationStatus(request));
    }

    // 补偿结束可以删除 2024-11-1
    @GetMapping("/evaluationCompensate")
    @ApiOperation(value = "满意度结算补偿")
    public Result<Void> evaluationCompensate(@RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
                                             @RequestParam("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        evaluationService.evaluationCompensate(startDate, endDate);
        return Result.success();
    }

}
