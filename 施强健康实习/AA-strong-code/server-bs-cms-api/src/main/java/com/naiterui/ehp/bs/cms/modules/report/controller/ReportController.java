package com.naiterui.ehp.bs.cms.modules.report.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.report.service.IReportService;

import lombok.extern.slf4j.Slf4j;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * <pre>
 * 报表相关接口
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午6:06
 * @since 1.0.0
 */
@Slf4j
@Validated
@Api(tags = "报表管理")
@RestController
@RequestMapping("report")
public class ReportController extends AbstractController {

    @Autowired
    private IReportService reportService;

    /**
     * 列表
     */
    @SysLog("日报表数据")
    @PostMapping("/dayData")
    @ApiOperation("日报表数据")
    public ResponseEntity<Void> dailyDayData() throws Exception {
        log.info("执行日报表数据统计开始！！");
        reportService.exportDailyDayData();
        return ResponseEntity.ok();
    }
}
