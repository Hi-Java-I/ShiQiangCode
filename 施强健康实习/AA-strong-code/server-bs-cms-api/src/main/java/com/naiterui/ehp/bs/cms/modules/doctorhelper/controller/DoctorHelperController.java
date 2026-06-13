package com.naiterui.ehp.bs.cms.modules.doctorhelper.controller;

import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.dto.DoctorHelperAccountDTO;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.dto.DoctorHelperDTO;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.request.DoctorHelperRequest;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.service.IDoctorHelperService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DoctorHelperBindExcelVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DoctorHelperBindVO;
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
import java.io.*;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;


/**
 * <p>
 * 辅助账号Controller
 * </p>
 *
 * @author zzw
 * @since 2023-07-26
 */
@Api(tags = "辅助账号相关接口")
@RestController
@RequestMapping("/doctor/helper")
@Slf4j
public class DoctorHelperController {

    @Autowired
    private IDoctorHelperService doctorHelperService;


    @ApiOperation("添加/编辑账号")
    @PostMapping("/saveOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'doctor:helper:update')")
    public CommonResponse<Void> saveOrUpdateDoctorHelper(@RequestBody @Validated DoctorHelperDTO dto) throws BusinessException {
        return doctorHelperService.saveOrUpdateDoctorHelper(dto);
    }

    @ApiOperation("医生辅助账号分页")
    @PostMapping("/page/list")
    public CommonResponse<PageResult<DoctorHelperInfoVO>> page(@RequestBody DoctorHelperRequest request) {
        return doctorHelperService.getDoctorHelperPageList(request);
    }

    @ApiOperation("绑定模板下载")
    @GetMapping("/bind/template")
    public void getDoctorHelperBindRelationExcelTemplate(HttpServletResponse response, HttpServletRequest req) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode("导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            ClassPathResource cpr = new ClassPathResource("excel/doctor_helper-template.xlsx");
            EasyExcel.write(response.getOutputStream(), DoctorHelperBindExcelVO.class).withTemplate(cpr.getInputStream()).sheet().doFill(new ArrayList<>());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @ApiOperation("校验导入文件")
    @PostMapping("/checkBindDoctorExcel")
    @PreAuthorize("hasPermission(authenticated,'doctor:helper:bind:check')")
    public ResponseEntity<List<DoctorHelperBindVO>> checkBindDoctorExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws IOException, BusinessException {
        return ResponseEntity.ok(doctorHelperService.checkBindDoctorExcel(file));
    }


    @ApiOperation("导入绑定关系")
    @PostMapping("/helperBindDoctor")
    @PreAuthorize("hasPermission(authenticated,'doctor:helper:bind:doctor')")
    public ResponseEntity<Void> helperBindDoctor(@RequestBody List<HelperBindDoctorDTO> bindDoctorList) throws BusinessException {
        doctorHelperService.helperBindDoctor(bindDoctorList);
        return ResponseEntity.ok();
    }

    @ApiOperation("辅助账号启用禁用")
    @PostMapping("/disableEnableAccount")
    @PreAuthorize("hasPermission(authenticated,'doctor:helper:account:operation')")
    public CommonResponse<Boolean> disableEnableAccount(@RequestBody @Validated DoctorHelperAccountDTO dto) {
        return doctorHelperService.disableEnableAccount(dto.getPhone(), dto.getAccountStatus());
    }
}
