package com.naiterui.ehp.bs.cms.modules.survey.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;

import com.naiterui.ehp.bs.cms.modules.survey.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.survey.ExportUtils;
import com.naiterui.ehp.bs.cms.modules.survey.fegin.DoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.survey.service.ISurveyService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * <pre>
 * cms问卷相关接口
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午2:04
 * @since 1.0.0
 */
@Slf4j
@Api(tags = "V2.1.3 诊后随访相关")
@RestController
@RequestMapping("/survey")
public class SurveyController {

    @Autowired
    private ISurveyService surveyService;
    @Autowired
    private DoctorFeignClient doctorFeignClient;

    /**
     * 问卷调查列表
     */
    @GetMapping("/list")
    @ApiOperation("问卷调查列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "name", value = "问卷搜索名称关键字", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "id", value = "问卷搜索ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页记录数", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageNo", value = "第几页", required = false, dataType = "int", paramType = "query") })
    @PreAuthorize("hasPermission(authenticated,'survey:list')")
    public ResponseEntity<PageVO<SurveyVO>> list(PageParamsVO pageParamsVO, String name, Long id) throws BusinessException {
        log.info("获取问卷调查列表， 参数 name {}, id {}", name, id);
        return ResponseEntity.ok(this.surveyService.pageList(pageParamsVO, name, id));
    }

    /**
     * 随访量表详情
     */
    @ApiOperation("随访量表详情")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveyId", value = "随访量表ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'survey:detail')")
    public ResponseEntity<SurveyDetailVO> detail(@NotNull(message = "随访量表ID不能为空") @RequestParam Long surveyId) throws BusinessException {
        return ResponseEntity.ok(surveyService.getDetail(surveyId));
    }
    
    /**
     * 编辑/新增问卷
     */
    @PostMapping("/saveOrUpdate")
    @ApiOperation("编辑/新增问卷")
    @PreAuthorize("hasPermission(authenticated,'survey:update')")
    public ResponseEntity<Void> saveOrUpdate(@RequestBody SurveyParamVO paramVO) throws BusinessException {
        log.info("新增/编辑问卷，参数信息 {}", paramVO.toString());
        surveyService.saveOrUpdate(paramVO);
        return ResponseEntity.ok();
    }

    /**
     * 删除问卷
     */
    @PostMapping("/del")
    @ApiOperation("删除问卷")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "问卷ID", required = true, dataType = "long", paramType = "query") })
    @PreAuthorize("hasPermission(authenticated,'survey:update')")
    public ResponseEntity<Void> del(Long id) throws BusinessException {
        log.info("删除问卷， id {}", id);
        surveyService.removeSurvey(id);
        return ResponseEntity.ok();
    }

    /**
     * 获取顶级科室列表信息
     */
    @GetMapping("/department/list")
    @ApiOperation("顶级科室列表")
    public ResponseEntity<List<DepartmentVO>> departmentList() throws BusinessException {
        log.info("获取顶级科室列表信息");
        return ResponseEntity.ok(this.surveyService.getTopDepartmentList());
    }

    /**
     * 随访量表关联科室设置
     */
    @ApiOperation("随访量表关联科室设置")
    @PostMapping("/department/update")
    @PreAuthorize("hasPermission(authenticated,'survey:update')")
    public ResponseEntity<Void> departmentUpdate(@RequestBody SurveyParamVO paramVO) throws BusinessException {
    	surveyService.updateDepartments(paramVO.getId(), paramVO.getDepartmentIds());
        return ResponseEntity.ok();
    }
    
    /**
     * 随访量表实际推送分页数据
     */
    @ApiOperation("随访量表实际推送列表")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "pageSize", value = "每页记录数", required = false, dataType = "int", paramType = "query"),
        @ApiImplicitParam(name = "pageNo", value = "第几页", required = false, dataType = "int", paramType = "query") 
    })
    @GetMapping("/send/list")
    @PreAuthorize("hasPermission(authenticated,'survey:list')")
    public ResponseEntity<SurveySendPageVO> sendList(PageParamsVO pageParamsVO, GaugaParamVO gaugaParamVO){
        return ResponseEntity.ok(surveyService.getSendPage(pageParamsVO,gaugaParamVO));
    }
    
    @ApiOperation("随访量表推送详情")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveySendId", value = "推送记录ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/send/detail")
    public ResponseEntity<SurveySendDetailVO> sendDetail(@NotNull(message = "推送记录ID不能为空") @RequestParam Long surveySendId) throws BusinessException {
        return ResponseEntity.ok(doctorFeignClient.surveySendDetail(surveySendId));
    }
    
    @ApiOperation("随访量表推送记录导出")
    @ApiImplicitParams({ 
        @ApiImplicitParam(name = "surveyId", value = "随访量表ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "doctorName", value = "医生姓名关键字", required = false, dataType = "string", paramType = "query"),
        @ApiImplicitParam(name = "patientName", value = "患者姓名关键字", required = false, dataType = "string", paramType = "query"),
        @ApiImplicitParam(name = "status", value = "推送状态", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("/send/export")
    @PreAuthorize("hasPermission(authenticated,'survey:list')")
    public void sendExport(GaugaParamVO gaugaParamVO,
    		HttpServletResponse response) throws BusinessException, IOException {
    	PageParamsVO pageParamsVO = new PageParamsVO();
    	//不分页
    	pageParamsVO.setPageSize(-1);
    	SurveySendPageVO pageVo = surveyService.getSendPage(pageParamsVO,gaugaParamVO);
    	
    	response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("随访量表统计数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        ExportUtils.exportSurveySendExcel(response.getOutputStream(), pageVo);
    }
    
    @GetMapping("/sendInfo")
    @ApiOperation("患者随访量表发送记录")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页记录数", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "pageNo", value = "第几页", required = false, dataType = "int", paramType = "query") })
    //@PreAuthorize("hasPermission(authenticated,'survey:list')")
    public ResponseEntity<PageVO<SendSurveyInfoVO>> sendSurveyInfo(PageParamsVO pageParamsVO, @NotNull(message = "患者ID不能为空") Long patientId) throws BusinessException {
        log.info("获取患者随访量表发送记录，patientId {}", patientId);
        return ResponseEntity.ok(this.surveyService.sendSurveyInfo(pageParamsVO, patientId));
    }

    @PostMapping("result")
    @ApiOperation(value = "问卷结果详情", notes = "问卷结果详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recordId", value = "问卷发送记录ID", required = true, dataType = "long", paramType = "query") })
    public ResponseEntity<SurveyResultVO> resultQaDetails(@NotNull(message = "问卷ID不能为null") @RequestParam(name = "recordId") Long recordId) {
        log.info("CMS端获取量表填写问卷 请求参数：recordId = {}", recordId);
        SurveyResultVO surveyResultVO = doctorFeignClient.surveyResult(recordId);
        return ResponseEntity.ok(surveyResultVO);
    }

    @PostMapping("/gaugeList")
    @ApiOperation(value = "量表列表")
    public ResponseEntity<List<SurveySendVO>> gaugeList(@RequestBody GaugaParamVO paramVO) {
        log.info("处方量表列表 请求参数：GaugaParamVO = {}", paramVO);
        List<SurveySendVO> surveyList = this.surveyService.getGaugeList(paramVO);
        return ResponseEntity.ok(surveyList);
    }

    /**
     * 修改临观量表
     */
    @PostMapping("/updateClincal")
    @ApiOperation("修改临观量表")
    @PreAuthorize("hasPermission(authenticated,'survey:update')")
    public ResponseEntity<Void> updateClincal(@RequestBody SurveyParamVO paramVO) throws BusinessException {
        surveyService.updateClincal(paramVO);
        return ResponseEntity.ok();
    }
}
