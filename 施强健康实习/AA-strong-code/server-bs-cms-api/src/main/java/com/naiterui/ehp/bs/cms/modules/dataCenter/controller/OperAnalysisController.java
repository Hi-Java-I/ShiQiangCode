package com.naiterui.ehp.bs.cms.modules.dataCenter.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisSumPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.OperAnalysisService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description:
 */
@Slf4j
@Validated
@Api(tags = "员工运营分析数据")
@RestController
@RequestMapping("oper/analysis")
public class OperAnalysisController {
    @Autowired
    private OperAnalysisService operAnalysisService;

    @SysLog("日常数据")
    @PostMapping("/daily/list")
    @ApiOperation("日常数据")
    public ResponseEntity<List<OperationAnalysisPO>> dailyList(String query) {
        log.info("日常数据 body:{}",query);
        return ResponseEntity.ok(operAnalysisService.queryDailyPage(query));
    }
    @SysLog("汇总数据")
    @GetMapping("/daily/sumoper")
    @ApiOperation("汇总数据")
    public ResponseEntity<OperationAnalysisSumPO> dailyList() {
        log.info("汇总数据 body:{}");
        return ResponseEntity.ok(operAnalysisService.querySumPage());
    }
    @SysLog("日均数据")
    @GetMapping("/daily/avglist")
    @ApiOperation("日均数据")
    public ResponseEntity<List<OperationAnalysisPO>> dailyAvgList() {
        log.info("日均数据 body:{}");
        return ResponseEntity.ok(operAnalysisService.queryAvgDailyPage());
    }
    @SysLog("客单价统计数据")
    @GetMapping("/daily/medicalist")
    @ApiOperation("客单价统计数据")
    public ResponseEntity< Map<String, Map<String, Integer>>> dailyMedicaList() {
        log.info("客单价统计数据 body:{}");
        return ResponseEntity.ok(operAnalysisService.queryMedicaPage());
    }
}
