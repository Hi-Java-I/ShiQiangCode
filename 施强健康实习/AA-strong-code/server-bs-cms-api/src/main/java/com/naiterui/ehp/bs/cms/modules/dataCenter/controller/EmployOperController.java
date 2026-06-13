package com.naiterui.ehp.bs.cms.modules.dataCenter.controller;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployConverExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployDailyExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployOperExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.OperHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.EmployOperService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployCoverVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperDailyVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperHomeVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
@Api(tags = "员工运营数据")
@RestController
@RequestMapping("employ/oper")
public class EmployOperController {
    @Autowired
    private EmployOperService employOperService;

    @SysLog("日常数据")
    @PostMapping("/daily/list")
    @ApiOperation("日常数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public ResponseEntity<PageVO<EmployDailyExcelDTO>> dailyList(@RequestBody EmployOperDailyVO query) throws BusinessException {
        log.info("日常数据 body:{}",query);
        return ResponseEntity.ok(employOperService.queryDailyPage(query));
    }

    @SysLog("导出日常数据")
    @GetMapping("/daily/export")
    @ApiOperation("导出日常数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public void exportDailyList(EmployOperDailyVO query, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        log.info("导出日常数据 body:{}",query);
        employOperService.exportDailyData(query, request, response);
    }

    @SysLog("运营数据")
    @PostMapping("/list")
    @ApiOperation("运营数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public ResponseEntity<PageVO<EmployOperExcelDTO>> operList(@RequestBody EmployOperVO query) throws BusinessException {
        log.info("运营数据 body:{}",query);
        return ResponseEntity.ok(employOperService.queryOperPage(query));
    }

    @SysLog("导出运营数据")
    @GetMapping("/list/export")
    @ApiOperation("导出运营数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public void exportOperList(EmployOperVO query,HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        log.info("导出运营数据 body:{}",query);
        employOperService.exportOperList(query, request, response);
    }

    @SysLog("转化率数据")
    @PostMapping("conver/list")
    @ApiOperation("转化率数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public ResponseEntity<PageVO<EmployConverExcelDTO>> converList(@RequestBody EmployCoverVO query) {
        log.info("转化率数据 body:{}",query);
        return ResponseEntity.ok(employOperService.queryConverPage(query));
    }

    @SysLog("导出转化率数据")
    @GetMapping("conver/export")
    @ApiOperation("转化率数据")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public void exportConverList(EmployCoverVO query,HttpServletRequest request, HttpServletResponse response) throws IOException {
        log.info("转化率数据 body:{}",query);
        employOperService.exportConverList(query,request,response);
    }

    @SysLog("运营数据首页")
    @GetMapping("home")
    @ApiOperation("运营数据首页")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public ResponseEntity<List<OperHomeDTO>> home(PageParamsVO pageParamsVO, EmployOperHomeVO employHomeOperVO) throws BusinessException {
        log.info("运营数据首页 pageParamsVO:{},employHomeOperVO:{}", JSON.toJSONString(pageParamsVO),JSON.toJSONString(employHomeOperVO));
        return ResponseEntity.ok(employOperService.home(pageParamsVO, employHomeOperVO));
    }
    
    @SysLog("运营数据首页数据导出")
    @GetMapping("homeExport")
    @ApiOperation("运营数据首页数据导出")
    @PreAuthorize("hasPermission(authenticated,'data:center:oper')")
    public void homeExport(PageParamsVO pageParamsVO, EmployOperHomeVO employHomeOperVO,HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        log.info("运营数据首页数据导出 pageParamsVO:{},employHomeOperVO:{}", JSON.toJSONString(pageParamsVO),JSON.toJSONString(employHomeOperVO));
        employOperService.homeExport(pageParamsVO, employHomeOperVO,request,response);
    }
}
