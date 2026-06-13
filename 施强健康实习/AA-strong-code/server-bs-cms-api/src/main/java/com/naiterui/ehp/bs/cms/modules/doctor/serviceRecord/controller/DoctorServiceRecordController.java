package com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.controller;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.DoctorServiceRecordRequest;
import com.drstrong.health.common.vo.evaluation.DoctorServiceRecordVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.model.DoctorServiceRecordExcel;
import com.naiterui.ehp.bs.cms.modules.evaluation.feign.IDoctorFeignClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@Validated
@Api(tags = "医生服务记录相关")
@RestController
@RequestMapping(value = "/doctor/service/record")
public class DoctorServiceRecordController {

    @Autowired
    private IDoctorFeignClient iDoctorFeignClient;

    @SysLog("服务记录分页类表")
    @PostMapping(value = "/getServiceRecordList")
    @ApiOperation("服务记录分页类表")
    public CommonResponse<PageResult<DoctorServiceRecordVO>> getServiceRecordList(@RequestBody DoctorServiceRecordRequest request) {
        PageResult<DoctorServiceRecordVO> recordList = iDoctorFeignClient.getRecordList(request);
        return CommonResponse.success(recordList);
    }

    @SysLog("服务记录详情")
    @GetMapping(value = "/getDetailById")
    @ApiOperation("服务记录详情")
    public CommonResponse<DoctorServiceRecordVO> getDetailById(@RequestParam("id") Long id) {
        DoctorServiceRecordVO vo = iDoctorFeignClient.getDetailById(id);
        return CommonResponse.success(vo);
    }

    @ApiOperation("服务记录查询并导出")
    @PostMapping("/info/export")
//    @PreAuthorize("hasPermission(authenticated,'doctor:service:record:export')")
    public void serviceRecordInfoExport(@RequestBody DoctorServiceRecordRequest request, HttpServletResponse response) throws IOException {
        request.setPageNo(-1);
        PageResult<DoctorServiceRecordVO> pageResult = iDoctorFeignClient.getRecordList(request);
        List<DoctorServiceRecordExcel> serviceRecordExcels = new ArrayList<>();
        List<DoctorServiceRecordVO> recordVOList = pageResult.getList();
        if (ArrayUtil.isNotEmpty(recordVOList)) {
            serviceRecordExcels = BeanUtil.copyToList(recordVOList, DoctorServiceRecordExcel.class);
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("服务记录导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), DoctorServiceRecordExcel.class).sheet("服务记录导出明细").doWrite(serviceRecordExcels);
    }
}
