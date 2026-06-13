package com.naiterui.ehp.bs.cms.modules.dataCenter.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.app.service.BannerService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.TimingCollectService;
import com.xxl.job.core.biz.model.ReturnT;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/11/11
 * @Description:
 */
@Slf4j
@Validated
@Api(tags = "定时汇总数据接口")
@RestController
@RequestMapping("timing/collect")
public class TimingCollectController {
    @Autowired
    private TimingCollectService timingCollectService;
    @Autowired
    private BannerService bannerService;
    @ApiOperation("定时汇总运营数据接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startDate", value = "开始时间", dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "endDate", value = "结束时间", dataType = "String", paramType = "form")
    })
    @SysLog("定时汇总运营数据接口")
    @PostMapping("operationSummary")
    public ResponseEntity<Void> operationSummary(@DateTimeFormat(pattern="yyyy-MM-dd") Date startDate, @DateTimeFormat(pattern="yyyy-MM-dd") Date endDate){
        log.info("定时汇总运营数据接口operationSummary,startDate:{},endDate:{}",startDate,endDate);
        long startTime = System.currentTimeMillis();
        try {
            timingCollectService.operationSummary(startDate, endDate);
        }catch (Exception e){
            log.error("定时汇总运营数据接口operationSummaryERROR e:{}",e);
        }
        log.info("定时汇总运营数据接口operationSummary,接口耗时，cost:{}",System.currentTimeMillis()-startTime);
        return ResponseEntity.ok();
    }
    
    @ApiOperation("定时汇总员工销售数据接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startDate", value = "开始时间", dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "endDate", value = "结束时间", dataType = "String", paramType = "form")
    })
    @SysLog("定时汇总员工销售数据接口")
    @PostMapping("salesSummary")
    public ResponseEntity<Void> salesSummary(@DateTimeFormat(pattern="yyyy-MM-dd") Date startDate, @DateTimeFormat(pattern="yyyy-MM-dd") Date endDate){
        log.info("定时汇总员工销售数据接口salesSummary,startDate:{},endDate:{}",startDate,endDate);
        long startTime = System.currentTimeMillis();
        try {
            timingCollectService.salesSummary(startDate, endDate);
        }catch (Exception e){
            log.error("定时汇总员工销售数据接口salesSummaryERROR e:{}",e);
        }
        log.info("定时汇总员工销售数据接口salesSummary,接口耗时，cost:{}",System.currentTimeMillis()-startTime);
        return ResponseEntity.ok();
    }

    @ApiOperation("定时汇总员工运营分析数据接口")
    @SysLog("定时汇总员工运营分析数据接口")
    @PostMapping("operatAnalysis")
    public ResponseEntity<Void> operatAnalysis(){
        log.info("定时汇总员工运营分析数据接口operatAnalysis :{}" );
        long startTime = System.currentTimeMillis();
        try {
            timingCollectService.operatAnalysis();
            log.info("定期轮询资源位有效期 body:{}");
        }catch (Exception e){
            log.error("定时汇总员工运营分析数据接口operatAnalysisERROR e:{}",e);
        }
        log.info("定时汇总员工运营分析数据接口operatAnalysis,接口耗时，cost:{}",System.currentTimeMillis()-startTime);
        return ResponseEntity.ok();
    }

    @ApiOperation("轮播图上下架")
    @PostMapping("bannerPollingStatus")
    public ReturnT<String> bannerPollingStatus(){
        log.info("task running pollingBannerStatus");
        try {
            bannerService.pollingStatus();
        } catch (Exception e) {
            log.info("changeAllActivityTimeStatus fail", e);
            return ReturnT.FAIL;
        }
        log.info("定时任务，更新轮播图/弹窗上下架状态----------");
        return ReturnT.SUCCESS;
    }
}