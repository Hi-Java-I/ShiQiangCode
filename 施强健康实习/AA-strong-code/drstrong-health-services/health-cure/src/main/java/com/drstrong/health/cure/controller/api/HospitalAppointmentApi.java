package com.drstrong.health.cure.controller.api;

import cn.strong.common.base.Result;
import com.drstrong.health.common.request.cure.HospitalClinicScheduleRequest;
import com.drstrong.health.common.request.cure.HospitalMedicalRecordRequest;
import com.drstrong.health.common.request.cure.HospitalPatientInfoRequest;
import com.drstrong.health.common.request.cure.HospitalPatientMedicalRequest;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.response.cure.HospitalPatientInfoResult;
import com.drstrong.health.cure.service.HospitalAppointmentService;
import com.drstrong.health.cure.service.ICureReserveDetailOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 16:34
 */
@Slf4j
@RestController
@RequestMapping("/cure/inner/hospital/appointment")
public class HospitalAppointmentApi {
    @Resource
    private HospitalAppointmentService hospitalAppointmentService;

    @Resource
    private ICureReserveDetailOrderService cureReserveDetailOrderService;

    @PostMapping("/getClinicSchedule")
    public Result<List<HospitalClinicScheduleResponse>> getClinicSchedule(@RequestBody HospitalClinicScheduleRequest req) {
        return Result.ok(hospitalAppointmentService.getClinicSchedule(req));
    }

    @PostMapping("/getOfficeMedicalRecord")
    public Result<List<HospitalMedicalRecordResponse>> getOfficeMedicalRecord(@RequestBody HospitalMedicalRecordRequest req,@RequestParam Long hospitalId) {
        return Result.ok(hospitalAppointmentService.getOfficeMedicalRecord(req,hospitalId));
    }

    /**
     * 根据患者信息查病历
     * @param req 病历入参
     * @return  病历信息
     */
    @PostMapping("/officeMedicalRecord")
    public com.drstrong.health.common.model.Result<List<HospitalMedicalRecordResponse>> getHospitalOfficeMedicalRecord(@RequestBody HospitalPatientMedicalRequest req) {
        return com.drstrong.health.common.model.Result.success(cureReserveDetailOrderService.getHospitalOfficeMedicalRecord(req));
    }


}
