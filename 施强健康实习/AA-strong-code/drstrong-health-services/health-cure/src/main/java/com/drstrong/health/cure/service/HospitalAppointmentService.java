package com.drstrong.health.cure.service;

import com.drstrong.health.common.request.cure.HospitalClinicScheduleRequest;
import com.drstrong.health.common.request.cure.HospitalMedicalRecordRequest;
import com.drstrong.health.common.request.cure.HospitalPatientInfoRequest;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.response.cure.HospitalPatientInfoResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 16:51
 */
public interface HospitalAppointmentService {

    List<HospitalClinicScheduleResponse> getClinicSchedule(@RequestBody HospitalClinicScheduleRequest req);

    List<HospitalMedicalRecordResponse> getOfficeMedicalRecord(HospitalMedicalRecordRequest req, Long hospitalId);

}
