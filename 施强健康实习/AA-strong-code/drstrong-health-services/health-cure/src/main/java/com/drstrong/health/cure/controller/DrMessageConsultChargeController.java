package com.drstrong.health.cure.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.DoctorChargeDTO;
import com.drstrong.health.cure.service.IDrMessageConsultChargeService;
import com.drstrong.health.cure.vo.consult.SimpleConsultChargeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * <p>
 * 医生图文咨询收费设置表 前端控制器
 * </p>
 *
 * @author lixing
 * @since 2021-09-08
 */
@Deprecated
@RestController
@RequestMapping("/cure/consult-charge")
@Api(tags = "医生诊费设置")
public class DrMessageConsultChargeController {

    @Autowired
    IDrMessageConsultChargeService service;

    /**
     * 设置医生全局诊费 （旧id）
     *
     * @param doctorId 医生id  旧id
     * @param price 价格，单位分
     * @return
     */
    @PostMapping("/set/global")
    @ApiOperation(value = "设置医生全局诊费", httpMethod = "POST")
    public CommonResponse setDoctorGlobalCharge(@RequestParam("doctorId") Long doctorId,@RequestParam("price") Integer price) {
        return service.setDoctorGlobalCharge(doctorId,price);
    }


    /**
     * 设置医生的患者的诊费 （旧id）
     *
     * @param doctorChargeDTO
     * @return
     */
    @PostMapping("/set/patient")
    @ApiOperation(value = "设置医生的患者的诊费", httpMethod = "POST")
    public CommonResponse setDoctorGlobalCharge(@RequestBody @Valid DoctorChargeDTO doctorChargeDTO) {
        return service.setDoctorPatientCharge(doctorChargeDTO);
    }


    /**
     * 获取医生的诊费 （旧id）
     * 如果patient为0，表示医生的全局诊费
     * 如果patient非0，表示这个患者在当前医生的诊费
     *
     * @param doctorId
     * @param patientId
     * @return
     */
    @GetMapping("/get")
    @ApiOperation(value = "获取医生的诊费", httpMethod = "GET")
    public CommonResponse<SimpleConsultChargeVO> getDoctorFee(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId) {
        return CommonResponse.success(service.getDoctorFee(doctorId, patientId));
    }
}
