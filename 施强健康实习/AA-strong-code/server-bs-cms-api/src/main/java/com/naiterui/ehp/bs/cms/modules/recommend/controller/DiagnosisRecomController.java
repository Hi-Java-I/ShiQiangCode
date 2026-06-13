package com.naiterui.ehp.bs.cms.modules.recommend.controller;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.recommend.request.DiagnosisRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.IntelligenceRecomRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IDiagnosisService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.IntelligenceRecomVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@Api(tags = "智能处方分析")
@Validated
@RestController
@RequestMapping("diagnosis/recom")
public class DiagnosisRecomController {

    @Autowired
    private IDiagnosisService diagnosisService;

    @ApiOperation("根据处方类型获取诊断")
    @PostMapping("getDiagnosisListByRecomType")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recomType", value = "处方类型：1-西医处方，2-中医处方", dataType = "int", paramType = "query", required = true),
            @ApiImplicitParam(name = "searchKey", value = "搜索值", dataType = "string", paramType = "query")
    })
    public ResponseEntity<List<DiagnosisRecomVO>> getDiagnosisListByRecomType(@Valid @RequestBody DiagnosisRequest request) {
        List<DiagnosisRecomVO> reList = diagnosisService.getDiagnosisListByRecomType(request);
        return ResponseEntity.ok(reList);
    }

    @ApiOperation("智能处方分析查询")
    @PostMapping("queryIntelligenceRecomList")
    public ResponseEntity<List<IntelligenceRecomVO>> queryIntelligenceRecomList(@Valid @RequestBody IntelligenceRecomRequest request) {
        List<IntelligenceRecomVO> reList = diagnosisService.queryIntelligenceRecomList(request);
        return ResponseEntity.ok(reList);
    }

    @ApiOperation("智能处方分析导出")
    @PostMapping("exportntelligenceRecomList")
    public void exportntelligenceRecomList(@Valid @RequestBody IntelligenceRecomRequest request,
                                           HttpServletRequest httpRequest,
                                           HttpServletResponse httpResponse) throws IOException, BusinessException {
        diagnosisService.exportntelligenceRecomList(request, httpRequest, httpResponse);
    }

}
