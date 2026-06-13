package com.naiterui.ehp.bs.doctor.controller.openapi;

import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@Validated
@RequestMapping("unauth/doctor")
@RestController
public class DoctorAdAssistantRemoteController {
    @Resource
    IDoctorService doctorService;

    @ApiOperation(value = "获取医生信息")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/get-doctor")
    public Doctor getDoctor(@RequestParam("doctorId") Long doctorId) throws BusinessException {
        return doctorService.get(doctorId);
    }

    @ApiOperation(value = "用户中心id获取医生信息")
    @ApiImplicitParams({@ApiImplicitParam(name = "ucDoctorId", value = "医生用户中心ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/get-doctor/byUcId")
    public Doctor getDoctorByUcId(@RequestParam("ucDoctorId") Long ucDoctorId) throws BusinessException {
        return doctorService.getDoctorByUcId(ucDoctorId);
    }

    @ApiOperation(value = "用户中心id获取医生信息")
    @ApiImplicitParams({@ApiImplicitParam(name = "ucDoctorId", value = "医生用户中心ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/get-doctor-bind-bd")
    public BsUserInfo getDoctorBindBd(@RequestParam("ucDoctorId") Long ucDoctorId) throws BusinessException {
        return doctorService.getDoctorBindBd(ucDoctorId);
    }
}
