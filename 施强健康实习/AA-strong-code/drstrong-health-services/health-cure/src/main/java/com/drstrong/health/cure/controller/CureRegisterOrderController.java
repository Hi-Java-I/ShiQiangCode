package com.drstrong.health.cure.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.ApointRegisterReqDTO;
import com.drstrong.health.cure.dto.CancelApointRegisterReqDTO;
import com.drstrong.health.cure.request.HospitalAppointmentStatisticsRequest;
import com.drstrong.health.cure.service.ICureReserveDetailOrderService;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.cure.vo.HospitalBrachVO;
import com.drstrong.health.cure.vo.doctor.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


@RestController
@RequestMapping("/cure/doctor")
@Api(tags = "预约挂号")
public class CureRegisterOrderController {

    @Resource
    private ICureReserveDetailOrderService iCureReserveDetailOrderService;

    @Resource
    private ICureReserveOrderService iCureReserveOrderService;

    @GetMapping("/scheduling")
    @ApiOperation(value = "根据医生id获取排班信息", httpMethod = "GET")
    public CommonResponse<List<DoctorScheduleVO>> queryDoctorScheduling(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                                        @RequestParam(value = "doctorId", required = false) Long doctorId,
                                                                        @RequestParam(value = "hospitalId", required = false, defaultValue = "0") Long hospitalId) {
        return CommonResponse.success(iCureReserveDetailOrderService.queryDoctorScheduling(ucDoctorId, doctorId, hospitalId));
    }

    @GetMapping("/apm/scheduling")
    @ApiOperation(value = "根据医生id日期上下午获取排班信息", httpMethod = "GET")
    public CommonResponse<List<DoctorScheduleDetailVO>> queryDoctorAmScheduling(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId
            , @RequestParam(value = "type") String type , @RequestParam(value = "date") String date, @RequestParam(value = "hospitalId", required = false) Long hospitalId){
        return CommonResponse.success(iCureReserveDetailOrderService.queryDoctorAmScheduling(ucDoctorId, doctorId, type, date, hospitalId));
    }

    @GetMapping("/department/scheduling")
    @ApiOperation(value = "根据医生id获取医生科室排班信息", httpMethod = "GET")
    public CommonResponse<List<DoctorDepartmentScheduleVO>> queryDoctorDepartmentScheduling(@RequestParam(value = "branchHospitalId") Long branchHospitalId, @RequestParam(value = "departmentId") Integer departmentId,
                                                                                             @RequestParam(value = "doctorId") Long doctorId, @RequestParam(value = "hospitalId") Long hospitalId){
        return CommonResponse.success(iCureReserveDetailOrderService.queryDoctorDepartmentScheduling(branchHospitalId, departmentId, doctorId, hospitalId));
    }

    @GetMapping("/number/source")
    @ApiOperation(value = "根据医生id和排班获取号源", httpMethod = "GET")
    public CommonResponse<List<DoctorNumberSourceVO>> queryDoctorNumberSource(@RequestParam(value = "ucDoctorId",required = false) Long ucDoctorId, @RequestParam(value = "doctorId",required = false) Long doctorId,
                                                                              @RequestParam(value = "schedulId") String schedulId, @RequestParam(value = "hospitalId", required = false) Long hospitalId) {
        return CommonResponse.success(iCureReserveDetailOrderService.queryDoctorNumberSource(ucDoctorId, doctorId, schedulId, hospitalId));
    }

    @PostMapping("/appoint/register")
    @ApiOperation(value = "预约挂号", httpMethod = "POST")
    public CommonResponse<AppointRegisterResultVO> appointRegister(@RequestBody @Valid ApointRegisterReqDTO apointRegisterReqDTO){
        return CommonResponse.success(iCureReserveDetailOrderService.appointRegister(apointRegisterReqDTO));
    }

    @PostMapping("/cancel/appoint")
    @ApiOperation(value = "取消预约挂号", httpMethod = "POST")
    public CommonResponse<AppointRegisterResultVO> cancelAppointRegister(@RequestBody @Valid CancelApointRegisterReqDTO cancelApointRegisterReqDTO){
        return CommonResponse.success(iCureReserveDetailOrderService.cancelAppointRegister(cancelApointRegisterReqDTO));
    }

    @GetMapping("/hospital")
    @ApiOperation(value = "查询医院信息", httpMethod = "GET")
    public CommonResponse<List<HospitalDetailVO>> queryHospitalInfo(@RequestParam(value = "id",required = false) Long id,@RequestParam(value = "sourceType",required = false) Integer sourceType) {
        return CommonResponse.success(iCureReserveDetailOrderService.queryHospitalInfo(id,sourceType));
    }


    @PostMapping("/statistics")
    @ApiOperation(value = "预约挂号统计", httpMethod = "GET")
    public CommonResponse<List<CureReserveOrderStatisticsVO>> queryAppointRegisterstatistics(@RequestBody HospitalAppointmentStatisticsRequest request) {
        return CommonResponse.success(iCureReserveOrderService.queryAppointRegisterstatistics(request));
    }

    @GetMapping("/branch/hospital")
    @ApiOperation(value = "查询分院信息", httpMethod = "GET")
    public CommonResponse<List<HospitalBrachVO>> queryBranchHospital(@RequestParam(value = "hospitalId", required = false) Integer hospitalId) {
        return CommonResponse.success(iCureReserveDetailOrderService.queryBranchHospital(hospitalId));
    }

}
