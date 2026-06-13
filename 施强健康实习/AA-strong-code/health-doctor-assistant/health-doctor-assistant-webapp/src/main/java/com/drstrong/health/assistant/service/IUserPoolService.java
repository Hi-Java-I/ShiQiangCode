package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.model.request.pool.DoctorPoolRequest;
import com.drstrong.health.assistant.model.request.pool.PatientPoolRequest;
import com.drstrong.health.assistant.model.response.pool.DoctorPoolResponse;
import com.drstrong.health.assistant.model.response.pool.PatientPoolResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorCityVO;
import com.drstrong.health.user.vo.doctor.DoctorDepartmentVO;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/15
 */
public interface IUserPoolService {

    PageResult<DoctorPoolResponse> getDoctorPoolList(DoctorPoolRequest doctorPoolRequest);

    PageResult<PatientPoolResponse> getPatientPoolList(PatientPoolRequest patientPoolRequest);

    PageResult<PatientPoolResponse> getPatientPoolInfoList(PatientPoolRequest patientPoolRequest);

    List<DoctorCityVO> getCityList();

    List<DoctorDepartmentVO> getDepartmentList();

    UserVO getUserByIdAndType(Long id, Integer accountType);
}
