package com.drstrong.health.assistant.controller;


import com.drstrong.health.assistant.model.request.pool.DoctorPoolRequest;
import com.drstrong.health.assistant.model.request.pool.PatientPoolRequest;
import com.drstrong.health.assistant.model.response.pool.DoctorPoolResponse;
import com.drstrong.health.assistant.model.response.pool.PatientPoolResponse;
import com.drstrong.health.assistant.service.IUserPoolService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.BdDataRequest;
import com.drstrong.health.common.vo.SalesDataVO;
import com.drstrong.health.common.vo.ServiceDataVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorCityVO;
import com.drstrong.health.user.vo.doctor.DoctorDepartmentVO;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/8/10
 */
@RestController
@RequestMapping("/pool")
@Api(tags = "用户池")
public class UserPoolController {

    @Resource
    private IUserPoolService userPoolService;

    @PostMapping("/doctor/list")
    @ApiOperation(value = "医生池列表")
    public Result<PageResult<DoctorPoolResponse>> getDoctorPoolList(@RequestBody @Valid DoctorPoolRequest doctorPoolRequest) {
       return Result.success(userPoolService.getDoctorPoolList(doctorPoolRequest));
    }

    @PostMapping("/patient/list")
    @ApiOperation(value = "患者池列表")
    public Result<PageResult<PatientPoolResponse>> getPatientPoolList(@RequestBody @Valid PatientPoolRequest patientPoolRequest) {
       return Result.success(userPoolService.getPatientPoolList(patientPoolRequest));
    }

    @PostMapping("/patient/info/list")
    @ApiOperation(value = "患者池详情列表")
    public Result<PageResult<PatientPoolResponse>> getPatientPoolInfoList(@RequestBody @Valid PatientPoolRequest patientPoolRequest) {
       return Result.success(userPoolService.getPatientPoolInfoList(patientPoolRequest));
    }

    @GetMapping("/cityList")
    @ApiOperation(value = "获取城市列表")
    public Result<List<DoctorCityVO>> getCityList() {
       return Result.success(userPoolService.getCityList());
    }

    @GetMapping("/departmentList")
    @ApiOperation(value = "获取部门列表")
    public Result<List<DoctorDepartmentVO>> getDepartmentList() {
       return Result.success(userPoolService.getDepartmentList());
    }

    @ApiOperation("通过ID和类型获取用户信息")
    @GetMapping("/user/getUserByIdAndType")
    public Result<UserVO> getUserByIdAndType(@RequestParam("id") Long id, @RequestParam("accountType") Integer accountType) {
        return Result.success(userPoolService.getUserByIdAndType(id,accountType));
    }

}
