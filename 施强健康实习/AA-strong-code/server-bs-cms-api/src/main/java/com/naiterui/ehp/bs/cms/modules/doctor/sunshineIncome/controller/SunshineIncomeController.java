package com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpUtil;
import cn.strong.common.base.Page;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.DoctorIncomeSearchRequest;
import com.drstrong.health.finance.model.response.DoctorSunshineIncomeResponse;
import com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.model.SunshineIncomeDetailExcel;
import com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.remote.FinanceRemoteApiPlus;
import com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.service.ISunshineIncomeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.drstrong.health.common.constant.SwaggerTag.FEAT_RECOMMEND_OF_DATA_ANALYSE;

@Slf4j
@RestController
@RequestMapping("/user/doctor/sunshine/income")
@Api(tags = "【CMS端】医生收入-模式二")
public class SunshineIncomeController {

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    @Resource
    private ISunshineIncomeService sunshineIncomeService;

    private static final Integer UPLOAD_MAX_ROW = 100000;

    @Value("${doctor.sunshine.income.template.url}")
    private String templateUrl;

    @ApiOperation(value = "医生收入明细查询",tags = FEAT_RECOMMEND_OF_DATA_ANALYSE)
    @PostMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'doctor:sunshine:income:list')")
    public Result<Page<DoctorSunshineIncomeResponse>> searchIncomeDetail(@RequestBody DoctorIncomeSearchRequest doctorIncomeSearchRequest) throws Exception {
        return Result.success(financeRemoteApiPlus.searchIncomeDetail(doctorIncomeSearchRequest));
    }

    @GetMapping("/template/download")
    @ApiOperation("导入模板下载")
    @PreAuthorize("hasPermission(authenticated,'doctor:sunshine:income:template')")
    public void downLoadDoctorIncomeTemplate(HttpServletResponse response, HttpServletRequest request) {
        try {
            byte[] s = HttpUtil.downloadBytes(templateUrl);
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("医生收入明细导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), Object.class).withTemplate(new ByteArrayInputStream(s)).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            log.error(e.getMessage());
        }
    }

    @ApiOperation(value = "收入明细导出",tags = FEAT_RECOMMEND_OF_DATA_ANALYSE)
    @PostMapping("/detail/export")
    @PreAuthorize("hasPermission(authenticated,'doctor:sunshine:income:export')")
    public void westernMedicineInfoExport(@RequestBody DoctorIncomeSearchRequest request, HttpServletResponse response) throws IOException {
        List<SunshineIncomeDetailExcel> incomeDetailExcels = sunshineIncomeService.searchIncomeDetail(request);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("模式二收入导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SunshineIncomeDetailExcel.class).sheet("模式二收入导出明细").doWrite(incomeDetailExcels);
    }
}
