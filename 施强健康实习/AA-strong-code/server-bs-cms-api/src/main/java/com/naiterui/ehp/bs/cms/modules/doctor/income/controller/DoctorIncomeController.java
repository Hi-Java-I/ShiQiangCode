package com.naiterui.ehp.bs.cms.modules.doctor.income.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.strong.common.base.Page;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.DoctorIncomeImportRequest;
import com.drstrong.health.finance.model.request.DoctorIncomeSearchRequest;
import com.drstrong.health.finance.model.response.DoctorIncomeListResponse;
import com.drstrong.health.finance.model.response.DoctorIncomeRecordReponse;
import com.drstrong.health.finance.remote.api.DoctorIncomeRemoteApi;
import com.drstrong.health.third.party.remote.api.qniu.storage.QniuStorageRemoteApi;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("/user/doctor/income")
@Api(tags = "【CMS端】医生收入")
public class DoctorIncomeController {


    @Resource
    private QniuStorageRemoteApi qniuStorageRemoteApi;

    @Resource
    private DoctorIncomeRemoteApi doctorIncomeRemoteApi;

    private static final Integer UPLOAD_MAX_ROW = 50000;

    private static final Integer SUNSHINE_INCOME_TYPE = 2;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Value("${doctor.income.template.url}")
    private String templateUrl;

    @ApiOperation("医生收入明细上传")
    @PostMapping("/upload")
    public Result<String> uploadIncome(@NotNull(message = "上传文件不能为null") MultipartFile file,
                                       @RequestParam("year") Integer year,
                                       @RequestParam("month") Integer month,
                                       @RequestParam(value = "modelType", required = false) Integer modelType) throws Exception {
        checkUploadFile(file, modelType);
        return qniuStorageRemoteApi.uploadDoctorIncome(file, year, month, modelType);
    }

    @ApiOperation("医生收入明细导入")
    @PostMapping("/import")
    @PreAuthorize("hasPermission(authenticated,'doctor:income:import')")
    public Result<Void> importIncome(@RequestBody DoctorIncomeImportRequest doctorIncomeImportRequest) throws Exception {
        String userName = UserUtils.getUserName();
        doctorIncomeImportRequest.setUserName(userName);
        return doctorIncomeRemoteApi.importIncome(doctorIncomeImportRequest);
    }

    @ApiOperation("医生收入明细导入记录查询")
    @GetMapping("/import/record/search")
    @PreAuthorize("hasPermission(authenticated,'doctor:income:import:record:search')")
    public Result<List<DoctorIncomeRecordReponse>> importIncomeRecordSearch(@RequestParam(value = "importType", required = false) Integer importType) throws Exception {
        return doctorIncomeRemoteApi.searchImportRecord(importType);
    }

    @ApiOperation("医生收入明细查询")
    @PostMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'doctor:income:list')")
    public Result<Page<DoctorIncomeListResponse>> searchIncomeDetail(@RequestBody DoctorIncomeSearchRequest doctorIncomeSearchRequest) throws Exception {
        return doctorIncomeRemoteApi.searchIncomeDetail(doctorIncomeSearchRequest);
    }

    @GetMapping("/template/download")
    @ApiOperation("导入模板下载")
    @PreAuthorize("hasPermission(authenticated,'doctor:income:template')")
    public void downLoadDoctorIncomeTemplate(HttpServletResponse response, HttpServletRequest request) {
        try {
            byte[] s = HttpUtil.downloadBytes(templateUrl);
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("医生收入明细导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
//            ClassPathResource cpr = new ClassPathResource("excel/doctor-income-template.xlsx");
            EasyExcel.write(response.getOutputStream(), Object.class).withTemplate(new ByteArrayInputStream(s)).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            log.error(e.getMessage());
        }
    }

    private void checkUploadFile(MultipartFile file, Integer type) throws Exception {
        String filename = file.getOriginalFilename();
        if (Objects.nonNull(filename) && !filename.endsWith("xls") && !filename.endsWith("xlsx")) {
            throw new BusinessException("您选择的文件格式错误，请上传xlsx格式文件");
        }
        long fileSize = file.getSize();
        if (fileSize > MAX_FILE_SIZE) {
            throw new BusinessException("您选择的文件大于10M或数据大于5万条无法导入，请重新选择!");
        }
        if (ObjectUtil.isNull(type) || ObjectUtil.notEqual(type, SUNSHINE_INCOME_TYPE)) {
            return;
        }
        int rowCount = 0;
        try {
            XSSFWorkbook wb = new XSSFWorkbook(file.getInputStream());
            XSSFSheet sheet = wb.getSheetAt(0);
            if (null != sheet) {
                rowCount = sheet.getLastRowNum();
                log.info("收入明细文件上传总行数为：{}", rowCount);
            }
        } catch (Exception e) {
            log.error("读取excel错误，fileName:{}", file.getOriginalFilename(), e);
        }
        if (rowCount > UPLOAD_MAX_ROW) {
            throw new BusinessException("数据不能大于5万条");
        }
    }

}
