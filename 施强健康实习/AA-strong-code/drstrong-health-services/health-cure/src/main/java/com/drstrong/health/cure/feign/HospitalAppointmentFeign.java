package com.drstrong.health.cure.feign;

import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Author: zsy
 * @Date: 2024/12/5 16:33
 */
public interface HospitalAppointmentFeign {

    /**
     * 获取排班信息
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/getClinicSchedule", consumes = "application/json")
    HospitalClinicScheduleResult getClinicSchedule(@RequestBody HospitalClinicScheduleRequest req);

    /**
     * 获取号源
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/getNumberSource", consumes = "application/json")
    HospitalNumberSourceResult getNumberSource(@RequestBody HospitalNumberSourceRequest req);

    /**
     * 预约挂号
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/scheduleAppointment", consumes = "application/json")
    HospitalAppointmentBookingResult scheduleAppointment(@RequestBody HospitalAppointmentRequest req);

    /**
     * 查询预约状态
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/getAppointmentState", consumes = "application/json")
    HospitalAppointmentInfoResult getAppointmentState(@RequestBody HospitalAppointmentInfoRequest req);

    /**
     * 取消预约
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/cancelAppointment", consumes = "application/json")
    HospitalCancelAppointmentResult cancelAppointment(@RequestBody HospitalCancelAppointmentRequest req);

    /**
     * 获取所有预约记录
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/getAppointmentRecords", consumes = "application/json")
    HospitalAppointmentRecordsResult getAppointmentRecords(@RequestBody HospitalAppointmentRecordsRequest req);

    /**
     * 查询医院患者信息
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/getPatientInfo", consumes = "application/json")
    HospitalPatientInfoResult getPatientInfo(@RequestBody HospitalPatientInfoRequest req);

    /**
     * 获取患者门诊病历
     * @param req
     * @return
     */
    @PostMapping(value = "/jinHua/hospital/getOfficeMedicalRecord", consumes = "application/json")
    HospitalMedicalRecordResult getOfficeMedicalRecord(@RequestBody HospitalMedicalRecordRequest req);

}
