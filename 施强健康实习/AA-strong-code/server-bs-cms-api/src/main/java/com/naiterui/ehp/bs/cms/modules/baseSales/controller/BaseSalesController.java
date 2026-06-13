package com.naiterui.ehp.bs.cms.modules.baseSales.controller;

import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.baseSales.constants.BaseSalesConstant;
import com.naiterui.ehp.bs.cms.modules.baseSales.request.*;
import com.naiterui.ehp.bs.cms.modules.baseSales.service.BaseSalesService;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * @author liping
 * @since 2023/2/6
 */
@Slf4j
@Api(tags = "基础销售额")
@Validated
@RestController
@RequestMapping("/baseSales")
public class BaseSalesController {

    @Autowired
    private BaseSalesService baseSalesService;

    @SysLog("个人基础销售额-导入模板下载")
    @GetMapping("/getPersonalBaseSalesExcelTemplate")
    @ApiOperation("个人基础销售额-导入模板下载")
    @PreAuthorize("hasPermission(authenticated,'baseSales:downLoad:personalBaseSalesExcelTemplate')")
    public void getPersonalBaseSalesExcelTemplate(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            ClassPathResource cpr = new ClassPathResource("excel/personal-base-sales.xlsx");
            EasyExcel.write(response.getOutputStream(), PersonalBaseSalesExcelVO.class).withTemplate(cpr.getInputStream()).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SysLog("个人基础销售额-校验导入文件")
    @PostMapping("/checkPersonalBaseSalesExcel")
    @ApiOperation("个人基础销售额-校验导入文件")
    @PreAuthorize("hasPermission(authenticated,'baseSales:check:personalBaseSalesExcel')")
    public ResponseEntity<List<CheckBaseSalesVO>> checkPersonalBaseSalesExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        return ResponseEntity.ok(baseSalesService.checkPersonalBaseSalesExcel(file));
    }

    @SysLog("个人基础销售额-导入")
    @PostMapping("/importPersonalBaseSalesExcel")
    @ApiOperation("个人基础销售额-导入")
    @PreAuthorize("hasPermission(authenticated,'baseSales:import:personalBaseSalesExcel')")
    public ResponseEntity<Void> importPersonalBaseSalesExcel(@RequestBody @Validated ImportBaseSalesExcelRequest request) throws BusinessException {
        baseSalesService.importPersonalBaseSalesExcel(request);
        return ResponseEntity.ok();
    }

    @SysLog("个人基础销售额-查询月份锁定状态")
    @GetMapping("/queryPersonalBaseSalesLockStatus")
    @ApiOperation("个人基础销售额-查询月份锁定状态")
    public ResponseEntity<String> queryPersonalBaseSalesLockStatus(@RequestParam("dateStr") String dateStr) {
        return ResponseEntity.ok(baseSalesService.queryDateLockStatus(dateStr, BaseSalesConstant.BASE_SALES_TYPE_PERSONAL));
    }

    @SysLog("个人基础销售额-查询")
    @PostMapping("/queryPersonalBaseSales")
    @ApiOperation("个人基础销售额-查询")
    @PreAuthorize("hasPermission(authenticated,'baseSales:query:personalBaseSales')")
    public ResponseEntity<PageResult<BaseSalesVO>> queryPersonalBaseSales(@RequestBody @Validated QueryPersonalBaseSalesRequest request) {
        return ResponseEntity.ok(baseSalesService.queryPersonalBaseSales(request));
    }

    @SysLog("个人基础销售额-查询变更记录")
    @PostMapping("/queryPersonalBaseSalesChangeRecord")
    @ApiOperation("个人基础销售额-查询变更记录")
    @PreAuthorize("hasPermission(authenticated,'baseSales:query:personalBaseSalesChangeRecord')")
    public ResponseEntity<PageResult<ChangeRecordVO>> queryPersonalBaseSalesChangeRecord(@RequestBody @Validated QueryPersonalBaseSalesChangeRecordRequest request) {
        return ResponseEntity.ok(baseSalesService.queryPersonalBaseSalesChangeRecord(request));
    }

    @SysLog("个人基础销售额-导出")
    @PostMapping("/exportPersonalBaseSales")
    @ApiOperation("个人基础销售额-导出")
    @PreAuthorize("hasPermission(authenticated,'baseSales:export:personalBaseSales')")
    public ResponseEntity<Void> exportPersonalBaseSales(@RequestBody @Validated ExportPersonalBaseSalesRequest exportRequest,
                                                        HttpServletRequest request,
                                                        HttpServletResponse response) throws Exception {
        baseSalesService.exportPersonalBaseSales(exportRequest, request, response);
        return ResponseEntity.ok();
    }

    @SysLog("个人基础销售额-变更记录导出")
    @PostMapping("/exportPersonalBaseSalesChangeRecord")
    @ApiOperation("个人基础销售额-变更记录导出")
    @PreAuthorize("hasPermission(authenticated,'baseSales:export:personalBaseSalesChangeRecord')")
    public ResponseEntity<Void> exportPersonalBaseSalesChangeRecord(@RequestBody @Validated ExportPersonalBaseSalesChangeRecordRequest queryRequest,
                                                                    HttpServletRequest request,
                                                                    HttpServletResponse response) throws Exception {
        baseSalesService.exportPersonalBaseSalesChangeRecord(queryRequest, request, response);
        return ResponseEntity.ok();
    }

    @SysLog("部门负责人基础销售额-导入模板下载")
    @GetMapping("/getLeaderBaseSalesExcelTemplate")
    @ApiOperation("部门负责人基础销售额-导入模板下载")
    @PreAuthorize("hasPermission(authenticated,'baseSales:downLoad:leaderBaseSalesExcelTemplate')")
    public void getLeaderBaseSalesExcelTemplate(HttpServletResponse response) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            ClassPathResource cpr = new ClassPathResource("excel/leader-base-sales.xlsx");
            EasyExcel.write(response.getOutputStream(), LeaderBaseSalesExcelVO.class).withTemplate(cpr.getInputStream()).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SysLog("部门负责人基础销售额-校验导入文件")
    @PostMapping("/checkLeaderBaseSalesExcel")
    @ApiOperation("部门负责人基础销售额-校验导入文件")
    @PreAuthorize("hasPermission(authenticated,'baseSales:check:leaderBaseSalesExcel')")
    public ResponseEntity<List<CheckBaseSalesVO>> checkLeaderBaseSalesExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        return ResponseEntity.ok(baseSalesService.checkLeaderBaseSalesExcel(file));
    }

    @SysLog("部门负责人基础销售额-导入")
    @PostMapping("/importLeaderBaseSalesExcel")
    @ApiOperation("部门负责人基础销售额-导入")
    @PreAuthorize("hasPermission(authenticated,'baseSales:import:leaderBaseSalesExcel')")
    public ResponseEntity<Void> importLeaderBaseSalesExcel(@RequestBody @Validated ImportBaseSalesExcelRequest request) throws BusinessException {
        baseSalesService.importLeaderBaseSalesExcel(request);
        return ResponseEntity.ok();
    }

    @SysLog("部门负责人基础销售额-查询月份锁定状态")
    @GetMapping("/queryLeaderBaseSalesLockStatus")
    @ApiOperation("部门负责人基础销售额-查询月份锁定状态")
    public ResponseEntity<String> queryLeaderBaseSalesLockStatus(@RequestParam("dateStr") String dateStr) {
        return ResponseEntity.ok(baseSalesService.queryDateLockStatus(dateStr, BaseSalesConstant.BASE_SALES_TYPE_DEPT));
    }

    @SysLog("部门负责人基础销售额-查询")
    @PostMapping("/queryLeaderBaseSales")
    @ApiOperation("部门负责人基础销售额-查询")
    @PreAuthorize("hasPermission(authenticated,'baseSales:query:leaderBaseSales')")
    public ResponseEntity<PageResult<BaseSalesVO>> queryLeaderBaseSales(@RequestBody @Validated QueryLeaderBaseSalesRequest request) {
        return ResponseEntity.ok(baseSalesService.queryLeaderBaseSales(request));
    }

    @SysLog("部门负责人基础销售额-查询变更记录")
    @PostMapping("/queryLeaderBaseSalesChangeRecord")
    @ApiOperation("部门负责人基础销售额-查询变更记录")
    @PreAuthorize("hasPermission(authenticated,'baseSales:query:leaderBaseSalesChangeRecord')")
    public ResponseEntity<PageResult<ChangeRecordVO>> queryLeaderBaseSalesChangeRecord(@RequestBody @Validated QueryLeaderBaseSalesChangeRecordRequest request) {
        return ResponseEntity.ok(baseSalesService.queryLeaderBaseSalesChangeRecord(request));
    }

    @SysLog("部门负责人基础销售额-导出")
    @PostMapping("/exportLeaderBaseSales")
    @ApiOperation("部门负责人基础销售额-导出")
    @PreAuthorize("hasPermission(authenticated,'baseSales:export:leaderBaseSales')")
    public ResponseEntity<Void> exportLeaderBaseSales(@RequestBody @Validated ExportLeaderBaseSalesRequest exportRequest,
                                                      HttpServletRequest request,
                                                      HttpServletResponse response) throws Exception {
        baseSalesService.exportLeaderBaseSales(exportRequest, request, response);
        return ResponseEntity.ok();
    }

    @SysLog("部门负责人基础销售额-变更记录导出")
    @PostMapping("/exportLeaderBaseSalesChangeRecord")
    @ApiOperation("部门负责人基础销售额-变更记录导出")
    @PreAuthorize("hasPermission(authenticated,'baseSales:export:leaderBaseSalesChangeRecord')")
    public ResponseEntity<Void> exportLeaderBaseSalesChangeRecord(@RequestBody @Validated ExportLeaderBaseSalesChangeRecordRequest queryRequest,
                                                                  HttpServletRequest request,
                                                                  HttpServletResponse response) throws Exception {
        baseSalesService.exportLeaderBaseSalesChangeRecord(queryRequest, request, response);
        return ResponseEntity.ok();
    }

}
