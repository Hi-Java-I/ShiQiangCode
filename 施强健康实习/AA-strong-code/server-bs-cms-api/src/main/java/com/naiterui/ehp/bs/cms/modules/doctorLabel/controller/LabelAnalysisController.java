package com.naiterui.ehp.bs.cms.modules.doctorLabel.controller;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.FieldInfoVO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelAnalysisVO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelInfoVO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.LabelQueryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Slf4j
@Validated
@RestController
@Api(tags = "标签分析")
@RequestMapping("label/analysis")
public class LabelAnalysisController {

    @Autowired
    private DoctorLabelService doctorLabelService;

    @PostMapping("/list")
    @ApiOperation("标签分析列表")
    @PreAuthorize("hasPermission(authenticated,'label:analysisList')")
    public ResponseEntity<PageVO<LabelAnalysisVO>> analysisList( @RequestBody LabelQueryVO labelQueryVO) throws BusinessException {
        PageVO<LabelAnalysisVO> analysisVOPage = doctorLabelService.getAnalysisVOPage(labelQueryVO);
        return ResponseEntity.ok(analysisVOPage);
    }

    @GetMapping("/labels")
    @ApiOperation("标签列表")
    @PreAuthorize("hasPermission(authenticated,'label:labelList')")
    public ResponseEntity<List<LabelInfoVO>> labelList(Integer systemType, String labelName) {
        List<LabelInfoVO> labelInfoVOS = doctorLabelService.getLabels(systemType,labelName);
        return ResponseEntity.ok(labelInfoVOS);
    }

    @GetMapping("/fields")
    @ApiOperation("字段列表")
    @PreAuthorize("hasPermission(authenticated,'label:labelList')")
    public ResponseEntity<List<FieldInfoVO>> fieldList(String fieldName) {
        List<FieldInfoVO> labelInfo = doctorLabelService.getFieldList(fieldName);
        return ResponseEntity.ok(labelInfo);
    }
    @PostMapping("/export")
    @ApiOperation("标签分析列表导出")
    @PreAuthorize("hasPermission(authenticated,'label:analysisList')")
    public ResponseEntity<PageVO<LabelAnalysisVO>> analysisExport( @RequestBody LabelQueryVO labelQueryVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        doctorLabelService.export(labelQueryVO,request,response);
        return ResponseEntity.ok();
    }
}
