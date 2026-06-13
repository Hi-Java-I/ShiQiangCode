package com.naiterui.ehp.bs.cms.modules.oms.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.ConsultQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.EvaluationUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.ConsultOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.*;
import com.naiterui.ehp.bs.cms.modules.oms.service.ICureConsultService;
import com.naiterui.ehp.bs.cms.modules.oms.service.IEvaluationService;
import com.naiterui.ehp.bs.cms.modules.oms.service.OrderConsultService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ConsultListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 问诊订单
 */
@Slf4j
@Validated
@Api(tags = "问诊订单")
@RestController
@RequestMapping("oms/consult")
public class OrderConsultController {

    @Autowired
    private OrderConsultService orderConsultService;

    @Autowired
    ConsultOrderFeignClient consultOrderFeignClient;

    @Autowired
    ICureConsultService iCureConsultService;

    @Autowired
    IEvaluationService iEvaluationService;

    @SysLog("问诊订单列表")
    @PostMapping("/list")
    @ApiOperation("问诊订单列表")
    //@PreAuthorize("hasPermission(authenticated,'oms:consult:list')")
    public ResponseEntity<com.drstrong.health.common.model.PageResult<ConsultListVO>> listMyConsults(@RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                                                     @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                                                                                     @RequestBody ConsultQueryDTO queryDTO) {
        return ResponseEntity.ok(iCureConsultService.pageConsult(current, size, queryDTO));
    }

    @SysLog("问诊详情")
    @GetMapping("/detail")
    @ApiOperation("问诊详情")
    //@PreAuthorize("hasPermission(authenticated,'oms:consult:detail')")
    public ResponseEntity<ConsultListVO> detailMyConsults(@RequestParam(value = "id", defaultValue = "1") Long id) {
        return ResponseEntity.ok(iCureConsultService.detailMyConsults(id));
    }

    @GetMapping("ef-evaluation/detail-with-consult")
    @ApiOperation(value = "【cms】评价详情", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "evaluationId", value = "评价id", required = true, paramType = "query", dataType = "Long")
    })
    @PreAuthorize("hasPermission(authenticated,'oms:consult:eval:detail')")
    public CommonResponse<EvaluationConsultDetailVO> consultEvaluateDetail(@RequestParam("evaluationId") Long evaluationId) {
        return iEvaluationService.consultEvaluateDetail(evaluationId);
    }

    @PostMapping("ef-evaluation/page")
    @ApiOperation(value = "【cms】评价记录", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "current", value = "第几页", required = true, paramType = "query", dataType = "Integer"),
            @ApiImplicitParam(name = "size", value = "每页多少条", required = true, paramType = "query", dataType = "Integer")
    })
    @PreAuthorize("hasPermission(authenticated,'oms:consult:eval:page')")
    public CommonResponse<PageResult<EvaluationConsultVO>> pageEvaluation(@RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                          @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                                                          @RequestBody @Validated ConsultEvaluationQueryDTO queryDTO) {
        return iEvaluationService.pageEvaluation(current,size,queryDTO);
    }


    @SysLog("问诊订单导出")
    @GetMapping("/export")
    @ApiOperation("问诊订单导出")
    @PreAuthorize("hasPermission(authenticated,'oms:consult:list')")
    public void export(NewPageParamsVO pageParamsVO, ConsultQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        iCureConsultService.exportExcelConsult(pageParamsVO, queryDTO, request, response);
    }

    @SysLog("问诊评价导出")
    @PostMapping("/export-evaluate")
    @ApiOperation("问诊评价导出")
    @PreAuthorize("hasPermission(authenticated,'oms:consult:eval:export')")
    public void exportConsultEvaluate(@RequestBody ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        this.orderConsultService.exportConsultEvaluate(queryDTO, request, response);
    }

    @SysLog("问诊审核评价导出")
    @PostMapping("/export/audit")
    @ApiOperation("问诊审核评价导出")
    @PreAuthorize("hasPermission(authenticated,'oms:consult:eval:export')")
    public void exportAuditEvaluate(@RequestBody @Validated ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException {
        this.orderConsultService.exportAuditEvaluate(queryDTO, request, response);
    }
    @SysLog("问诊精选/发布评价导出")
    @PostMapping("/export/chosen")
    @ApiOperation("问诊精选/发布评价导出")
    @PreAuthorize("hasPermission(authenticated,'oms:consult:eval:export')")
    public void exportChosenEvaluate(@RequestBody @Validated ConsultEvaluationQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException {
        this.orderConsultService.exportChosenEvaluate(queryDTO, request, response);
    }

    @PostMapping("/evaluation/audit")
    @ApiOperation("cms 审核评价")
    @PreAuthorize("hasPermission(authenticated,'oms:consult:eval:audit')")
    public CommonResponse<Boolean> auditEvaluation(@RequestBody @Validated EvaluationUpdateDTO evaluationUpdateDTO){
        return orderConsultService.auditEvaluation(evaluationUpdateDTO);
    }

    @PostMapping("/evaluation/chosen")
    @ApiOperation("cms 发布评价")
    @PreAuthorize("hasPermission(authenticated,'oms:consult:eval:chosen')")
    public ResponseEntity<Void> chosenEvaluation(@RequestBody @Validated EvaluationUpdateDTO evaluationUpdateDTO){
        orderConsultService.chosenEvaluation(evaluationUpdateDTO);
        return ResponseEntity.ok();
    }

    /**
     * 66二期评价数据处理化
     * @return
     */
    /*@PostMapping("/evaluation/init")
    public CommonResponse<Object> initEvaluation(@RequestParam("param") String param){
        CommonResponse<Object> init = this.iEvaluationService.initEvaluation(param);
        return init;
    }*/
}
