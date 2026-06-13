package com.naiterui.ehp.bs.cms.modules.dataCenter.controller;

import com.alibaba.fastjson.JSON;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployeeSalesExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.SalesHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.EmployeeSalesService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmploySalesHomeVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployeeSalesQueryVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.RegionAccountLinkVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import com.naiterui.ehp.bs.cms.modules.mall.feign.IPostSaleOrderFeignClient;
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
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description:
 */
@Slf4j
@Validated
@Api(tags = "员工销售数据")
@RestController
@RequestMapping("employ/sales")
public class EmployeeSalesController {

    @Autowired
    private EmployeeSalesService employeeSalesService;
    @Autowired
    private IPostSaleOrderFeignClient postSaleOrderFeignClient;

    @SysLog("获取员工销售数据")
    @PostMapping("/list")
    @ApiOperation("分页获取销售数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales')")
    public ResponseEntity<PageVO<EmployeeSalesExcelDTO>> list(@RequestBody EmployeeSalesQueryVO employeeSalesQueryVO) throws BusinessException {
        log.info("分页获取销售数据 body:{}",employeeSalesQueryVO);
        return ResponseEntity.ok(employeeSalesService.queryPage(employeeSalesQueryVO));
    }

    @SysLog("导出员工销售数据")
    @GetMapping("/export")
    @ApiOperation("导出员工销售数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales')")
    public void export(EmployeeSalesQueryVO employeeSalesQueryVO, HttpServletRequest request, HttpServletResponse response) throws Exception {
        log.info("导出员工销售数据 body:{}", employeeSalesQueryVO);
        employeeSalesService.export(employeeSalesQueryVO, request, response);
    }

    @SysLog("获取所有省市区")
    @GetMapping("/getCity")
    @ApiOperation("获取所有省市区")
    public ResponseEntity<List<CmsCityVO>> getCity() {
        return ResponseEntity.ok(employeeSalesService.getCity());
    }
    
    @SysLog("大区和账号关联")
    @PostMapping("/regionAccountLink")
    @ApiOperation("大区和账号关联")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales')")
    public ResponseEntity<Void> regionAccountLink(@RequestBody List<RegionAccountLinkVO> list) throws BusinessException {
        log.info("大区和账号关联 body:{}", JSON.toJSONString(list));
        employeeSalesService.regionAccountLink(list);
        return ResponseEntity.ok();
    }

    @SysLog("清除缓存")
    @PostMapping("/clearCache")
    @ApiOperation("清除缓存")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales')")
        public ResponseEntity<Void> regionAccountLink(String key){
        log.info("清除缓存 body:{}", key);
        RedisUtil.keyOps().delete(key);
        return ResponseEntity.ok();
    }

    @SysLog("员工销售数据首页")
    @GetMapping("home")
    @ApiOperation("员工销售数据首页")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales')")
    public ResponseEntity<List<SalesHomeDTO>> home(PageParamsVO pageParamsVO, EmploySalesHomeVO employSalesHomeVO) throws BusinessException {
        log.info("员工销售数据首页 pageParamsVO:{},employSalesHomeVO:{}", JSON.toJSONString(pageParamsVO),JSON.toJSONString(employSalesHomeVO));
        return ResponseEntity.ok(employeeSalesService.home(pageParamsVO,employSalesHomeVO));
    }

    @SysLog("员工销售数据导出")
    @GetMapping("homeExport")
    @ApiOperation("员工销售数据导出")
    @PreAuthorize("hasPermission(authenticated,'data:center:sales')")
    public void homeExport(PageParamsVO pageParamsVO, EmploySalesHomeVO employSalesHomeVO,HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        log.info("员工销售数据导出 pageParamsVO:{},employSalesHomeVO:{}", JSON.toJSONString(pageParamsVO),JSON.toJSONString(employSalesHomeVO));
        employeeSalesService.homeExport(pageParamsVO,employSalesHomeVO,request,response);
    }

    @SysLog("每月1号所需医生销售数据统计Excel")
    @RequestMapping("numberOneSalesEmail")
    @ApiOperation("每月1号财务所需医生销售数据统计Excel")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "thisMonthFirstDay", value = "需要导出的月份第一天", dataType = "String", paramType = "form"),
    })
    public void numberOneSalesEmail(String thisMonthFirstDay, Integer product) throws Exception {
        log.info("每月1号所需医生销售数据统计Excel thisMonthFirstDay:{}",thisMonthFirstDay);
        employeeSalesService.numberOneSalesEmail(thisMonthFirstDay, product);
        log.info("每月1号所需医生销售数据统计Excel end");
    }

    @ApiOperation("定时任务更新员工部门信息")
    @PostMapping("updateInfo")
    public ResponseEntity<Void> updateInfo() {
        log.info("定时任务更新员工部门信息 updateInfo:{}");
        employeeSalesService.updateInfo();
        postSaleOrderFeignClient.deptTiming();
        log.info("定时任务更新员工部门信息 end");
        return ResponseEntity.ok();
    }

    /**
     *
     * @param updateFlag  0-不更新 1-更新
     * @param erpIds
     * @return
     */
    @ApiOperation("定时任务更新健管部门信息")
    @PostMapping("updateDoctorAssistantInfo")
    public ResponseEntity<Void> updateDoctorAssistantInfo(@RequestParam("updateFlag") Integer updateFlag, @RequestParam("erpIds") String erpIds) {
        log.info("定时任务更新健管员工部门信息开始 updateDoctorAssistantInfo, updateFlag={}, erpIds={}", updateFlag, erpIds);
        employeeSalesService.updateDoctorAssistantInfo(updateFlag, erpIds);
        log.info("定时任务更新健管员工部门信息结束 end, updateFlag={}, erpIds={}", updateFlag, erpIds);
        return ResponseEntity.ok();
    }

    @ApiOperation("批量处理处方历史数据")
    @PostMapping("batchDeptRecom")
    public ResponseEntity<Void>  batchDeptRecom(@RequestParam("startDate") String startDate, @RequestParam("endDate")String endDate) {
        log.info("批量处理处方订单历史数据 batchDept:{}");
        postSaleOrderFeignClient.deptInitRecom(startDate,endDate );
        log.info("批量处理处方订单历史数据 end");
        return ResponseEntity.ok();
    }
    @ApiOperation("批量处理订单历史数据")
    @PostMapping("batchDeptOrder")
    public ResponseEntity<Void>  batchDeptOrder(@RequestParam("startDate") String startDate, @RequestParam("endDate")String endDate) {
        log.info("批量处理处方订单历史数据 batchDept:{}");
        postSaleOrderFeignClient.deptInitOrder(startDate,endDate );
        log.info("批量处理处方订单历史数据 end");
        return ResponseEntity.ok();
    }
    @ApiOperation("定时任务同步CRM离职员工状态")
    @PostMapping("updateUserInfo")
    public ResponseEntity<Void>  updateUserInfo() {
        log.info("定时任务同步CRM离职员工状态 updateUserInfo:{}");
        employeeSalesService.updateUserInfo();
        log.info("定时任务同步CRM离职员工状态 end");
        return ResponseEntity.ok();
    }


    @GetMapping("bankCard")
    public ResponseEntity<Void>  doctorBankCard(HttpServletResponse response) throws IOException, BusinessException {
        log.info("导出医生银行卡 start");
        employeeSalesService.exportDoctorBankCard(response);
        log.info("导出医生银行卡 end");
        return ResponseEntity.ok();
    }

}
