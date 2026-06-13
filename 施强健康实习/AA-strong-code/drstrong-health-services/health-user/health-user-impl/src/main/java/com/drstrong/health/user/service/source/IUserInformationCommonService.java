package com.drstrong.health.user.service.source;

import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.source.ScanQrPayloadResponse;
import org.checkerframework.checker.units.qual.A;

import java.util.List;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
public interface IUserInformationCommonService {
    ScanQrPayloadResponse getDoctorInformationByDoctorId(Long doctorId, Long ucDoctorId);

    Long getDoctorInformationByPatientId(Long ucPatientId);

    ActivityInfoVO getActivityProjectInfo(SourceCommonRequest sourceCommonRequest);

    Object defaultInfo(SourceCommonRequest sourceCommonRequest);

    void saveLastDoctor(List<PatientVO> patientVOList, Long ucDoctorId);

}