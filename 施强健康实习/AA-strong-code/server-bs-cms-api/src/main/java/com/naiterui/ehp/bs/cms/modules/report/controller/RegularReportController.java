package com.naiterui.ehp.bs.cms.modules.report.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.report.service.RegularReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description:医生日/月销售数据,医生日/月运营数据,药品日/月数据报表定时发送邮件
 */
@Slf4j
@Validated
@Api(tags = "医生日/月销售数据,医生日/月运营数据,药品日/月数据报表定时发送邮件")
@RestController
@RequestMapping("regular/report")
public class RegularReportController {
    @Autowired
    RegularReportService reportService;
    
    @SysLog("每日医生运营销售数据邮件")
    @PostMapping("/exportDoctorOperationSalesData")
    @ApiOperation("每日医生运营销售数据邮件")
    public ResponseEntity exportDoctorOperationSalesData(String desDate) throws Exception {
        log.info("执行每日医生运营销售数据邮件发送邮件开始！！");
        reportService.exportDoctorOperationSalesData(desDate);
        log.info("执行每日医生运营销售数据邮件发送邮件结束！！");
        return ResponseEntity.ok();
    }
    
    @SysLog("每日医生运营汇总数据邮件")
    @PostMapping("/exportDoctorCollectSalesData")
    @ApiOperation("每日医生运营汇总数据邮件")
    public ResponseEntity exportDoctorCollectSalesData(String desDate,Integer type) throws Exception {
        log.info("执行每日医生运营汇总数据邮件开始！！");
        reportService.exportDoctorCollectSalesData(desDate,type);
        log.info("执行每日医生运营汇总数据邮件结束！！");
        return ResponseEntity.ok();
    }

    @SysLog("每日医生备案数据邮件")
    @PostMapping("/exportDoctorInfoData")
    @ApiOperation("每日医生备案数据邮件")
    public ResponseEntity exportDoctorInfoData() throws Exception {
        log.info("每日医生备案数据邮件开始！！");
        reportService.exportDoctorInfoData();
        log.info("每日医生备案数据邮件结束！！");
        return ResponseEntity.ok();
    }


    @SysLog("每日处方和销售数据邮件")
    @PostMapping("/exportRecomAndOrderDayReport")
    @ApiOperation("每日处方和销售数据邮件")
    public ResponseEntity exportRecomAndOrderDayReport(String desDate,Integer type) throws Exception {
        log.info("每日处方和销售汇总数据邮件开始！！,");
        reportService.exportRecomAndOrderDayReport(desDate,type);
        log.info("每日处方和销售汇总数据邮件结束！！,");
        return ResponseEntity.ok();
    }

    @SysLog("每周宣广中心数据")
    @PostMapping("/exportPropagandaCenterData")
    @ApiOperation("每周宣广中心数据邮件")
    public ResponseEntity exportPropagandaCenterData(String desDate) throws Exception {
        log.info("每周宣广中心数据邮件开始！！");
        reportService.exportPropagandaCenterData(desDate);
        log.info("每周宣广中心数据邮件结束！！");
        return ResponseEntity.ok();
    }
}