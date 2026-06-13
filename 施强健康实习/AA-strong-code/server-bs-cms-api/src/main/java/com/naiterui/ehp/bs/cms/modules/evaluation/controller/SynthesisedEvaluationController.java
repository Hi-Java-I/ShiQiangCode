package com.naiterui.ehp.bs.cms.modules.evaluation.controller;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.evaluation.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.IEvaluationExportStrategy;
import com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.impl.BdEvaluationExportImpl;
import com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.impl.DaEvaluationExportImpl;
import com.naiterui.ehp.bs.cms.modules.evaluation.strategy.export.impl.SynthesisedEvaluationExportImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;


@Slf4j
@Validated
@Api(tags = "综合评价相关")
@RestController
@RequestMapping(value = "/synthesised/evaluation")
public class SynthesisedEvaluationController {

    @Autowired
    private IDoctorFeignClient iDoctorFeignClient;

    @SysLog("综合评价分页类表")
    @PostMapping(value = "/getEvaluationList")
    @ApiOperation("综合评价分页类表")
    public CommonResponse<PageResult<SynthesisedEvaluationVO>> getEvaluationList(@RequestBody SynthesisedEvaluationRequest request) {
        PageResult<SynthesisedEvaluationVO> evaluationList = iDoctorFeignClient.getEvaluationList(request);
        return CommonResponse.success(evaluationList);
    }

    @ApiOperation("综合评价查询并导出")
    @PostMapping("/export")
    public void synthesisedEvaluationExport(@RequestBody SynthesisedEvaluationRequest request, HttpServletResponse response) throws IOException, BusinessException {
        request.setPageNo(-1);
        PageResult<SynthesisedEvaluationVO> pageResult = iDoctorFeignClient.getEvaluationList(request);
        Integer exportType = request.getExportType();
        if (ObjectUtil.isNull(exportType) || exportType < 0 || exportType > 2) {
            throw new BusinessException("导出类型异常");
        }
        List<SynthesisedEvaluationVO> recordVOList = pageResult.getList();
        String fileName = URLEncoder.encode("评价记录导出明细", "UTF-8");
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        IEvaluationExportStrategy strategy;
        switch (exportType) {
            case 1:
                strategy = new BdEvaluationExportImpl();
                break;
            case 2:
                strategy = new DaEvaluationExportImpl();
                break;
            default:
                strategy = new SynthesisedEvaluationExportImpl();
                break;
        }
        strategy.exportEvaluationRecords(response, recordVOList);
    }
}
