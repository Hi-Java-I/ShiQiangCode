package com.drstrong.health.assistant.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.bo.DoctorPageBO;
import com.drstrong.health.assistant.model.dto.DoctorListDTO;
import com.drstrong.health.assistant.model.response.DoctorListCountVO;
import com.drstrong.health.assistant.model.response.DoctorListLogVO;
import com.drstrong.health.assistant.service.IDoctorListService;
import com.drstrong.health.common.model.CommonResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/doctorList")
@Api(tags = "医生黑白名单列表")
public class DoctorListController {

    @Autowired
    private IDoctorListService doctorListService;

    @PostMapping("/add")
    @ApiOperation(value = "新增名单")
    public CommonResponse<Void> addList(@RequestBody @Valid DoctorListDTO request) {
       return doctorListService.addList(request);
    }

    @PostMapping("/addwhiteList")
    @ApiOperation(value = "新增医生白名单")
    public CommonResponse<Void> addwhiteList(@RequestParam("doctorId") Long doctorId, @RequestParam("doctorName") String doctorName, @RequestParam("type") Integer type) {
        return doctorListService.addwhiteList(doctorId, doctorName, type);
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除名单")
    public CommonResponse<Void> delete(@RequestBody @Valid DoctorListDTO request) {
        return doctorListService.delete(request);
    }


    @PostMapping("/doctorPageList")
    @ApiOperation(value = "医生信息列表")
    public CommonResponse<Page<DoctorPageBO>> doctorPageList(@RequestBody DoctorListDTO request) {
        return CommonResponse.success(doctorListService.doctorPageList(request));
    }

    @PostMapping("/logPageList")
    @ApiOperation(value = "日志信息列表")
    public CommonResponse<Page<DoctorListLogVO>> logPageList(@RequestBody DoctorListDTO request) {
        return doctorListService.logPageList(request);
    }

    @GetMapping("/doctorCountList")
    @ApiOperation(value = "获取医生黑白名单统计")
    public CommonResponse<List<DoctorListCountVO>> doctorCountList() {
        return CommonResponse.success(doctorListService.doctorCountList());
    }

    @PostMapping("/checkDoctorWhiteList")
    @ApiOperation(value = "判断医生是否在白名单内")
    public CommonResponse<Boolean> checkDoctorWhiteList(@RequestParam("ucDoctorId") Long ucDoctorId) {
        return CommonResponse.success(true);
        //return doctorListService.checkDoctorWhiteList(ucDoctorId);
    }

    @PostMapping("/checkDoctorBlackList")
    @ApiOperation(value = "判断医生是否在黑名单内")
    public CommonResponse<Boolean> checkDoctorBlackList(@RequestParam("ucDoctorId") Long ucDoctorId,@RequestParam("type") Integer type) {
        return doctorListService.checkDoctorBlackList(ucDoctorId, type);
    }

}
