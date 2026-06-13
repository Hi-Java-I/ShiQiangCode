package com.naiterui.ehp.bs.cms.modules.cdr.controller;


import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.model.response.StatusVO;
import com.drstrong.health.message.remote.api.tccc.TcccCdrApi;
import com.drstrong.health.message.tccc.request.CallRecordQueryRequest;
import com.drstrong.health.message.tccc.request.CdrDataExportRequest;
import com.drstrong.health.message.tccc.request.CdrQueryRequest;
import com.drstrong.health.message.tccc.response.CdrExportVO;
import com.drstrong.health.message.tccc.response.CdrQueryVO;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.user.api.ErpFacade;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.cdr.model.CdrExportExcel;
import com.naiterui.ehp.bs.cms.modules.cdr.model.CmsCdrInfoExcel;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("/cdr")
public class CallDetailRecordController {

    @Autowired
    private TcccCdrApi tccCdrApi;

    @Autowired
    private ErpFacade erpFacade;

    @PreAuthorize("hasPermission(authenticated,'cdr:page:search')")
    @PostMapping("/page")
    public Result<PageResult<CdrQueryVO>> pageCdr(@Valid @RequestBody CallRecordQueryRequest callRecordQueryRequest) {
        log.info("tccc cdr pageCdr, param:{}", callRecordQueryRequest);
        return tccCdrApi.pageQueryCdr(callRecordQueryRequest, null);
    }

    @PreAuthorize("hasPermission(authenticated,'cdr:list:export')")
    @PostMapping("/export")
    public void list(@Valid @RequestBody CdrQueryRequest cdrQueryRequest, HttpServletResponse response) {
        log.info("tccc cdr export, param:{}", cdrQueryRequest);
        Result<List<CdrVO>> listResult = tccCdrApi.list(cdrQueryRequest);

        if (Objects.isNull(listResult) || !listResult.isSuccess()) {
            throw new BusinessException("查询要导出的数据失败!!!");
        }
        List<CdrVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            throw new BusinessException("导出数据为空，暂无法导出!");
        }

        List<CmsCdrInfoExcel> excelList = Lists.newArrayListWithCapacity(data.size());
        data.forEach(baseInfoVO -> {
            CmsCdrInfoExcel excel = new CmsCdrInfoExcel();
            BeanUtils.copyProperties(baseInfoVO, excel);
            excelList.add(excel);
        });

        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("通话记录导出明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), CmsCdrInfoExcel.class).sheet("通话记录导出明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("通话记录导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }

    //    @PreAuthorize("hasPermission(authenticated,'cdr:list:export')")
    @PostMapping("/data/export")
    @PreAuthorize("hasPermission(authenticated,'cdr:data:export')")
    public void dataList(@Valid @RequestBody CdrDataExportRequest cdrDataExportRequest, HttpServletResponse response) {
        log.info("tccc cdr data export, param:{}", cdrDataExportRequest);
        Result<List<CdrExportVO>> listResult = tccCdrApi.dataList(cdrDataExportRequest);

        if (Objects.isNull(listResult) || !listResult.isSuccess()) {
            throw new BusinessException("查询要导出的数据失败!!!");
        }
        List<CdrExportVO> data = listResult.getData();
        if (CollectionUtils.isEmpty(data)) {
            throw new BusinessException("导出数据为空，暂无法导出!");
        }

        List<CdrExportExcel> excelList = Lists.newArrayListWithCapacity(data.size());
        data.forEach(baseInfoVO -> {
            CdrExportExcel excel = new CdrExportExcel();
            BeanUtils.copyProperties(baseInfoVO, excel);
            excelList.add(excel);
        });

        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("通话记录数据导出明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), CdrExportExcel.class).sheet("通话记录数据导出明细").doWrite(excelList);
        } catch (Exception e) {
            log.error("通话记录数据导出失败!!!错误信息为:", e);
            throw new BusinessException("导出数据失败!!!");
        }
    }

    @GetMapping("/data/export/getWholeDepartmentTree")
    public Result<List<ErpDepartmentVO>> getWholeDepartmentTree() {
        return erpFacade.getWholeDepartmentTree();
    }

    @GetMapping("/data/query-user")
    public Result<List<String>> queryUser(@RequestParam("accountType") Integer accountType) {
        return tccCdrApi.queryUser(accountType);
    }

    @GetMapping("/tccc-end-status/all")
    @ApiOperation("获取会话结束状态枚举")
    public Result<List<StatusVO>> getTaxStatusEnum() {
        return tccCdrApi.getTaxStatusEnum();
    }
}
