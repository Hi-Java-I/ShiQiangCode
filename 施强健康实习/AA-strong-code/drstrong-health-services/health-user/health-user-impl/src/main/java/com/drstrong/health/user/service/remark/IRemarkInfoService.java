package com.drstrong.health.user.service.remark;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.request.RemarkRemoteRequest;
import com.drstrong.health.user.dto.request.remarkInfo.QueryRemarkRequest;
import com.drstrong.health.user.dto.request.remarkInfo.SetRemarkRequest;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.drstrong.health.user.vo.remark.PatientRemarkVO;

import java.util.List;
import java.util.Map;

/**
 * @author liping
 * @since 2022/8/8
 */
public interface IRemarkInfoService {

    Result<Void> bdRemarkPatient(SetRemarkRequest request);

    Result<List<PatientRemarkVO>> listRemarks(QueryRemarkRequest request);

    Result<List<PatientRemarkVO>> getRemarklistByUcUserId(QueryRemarkRequest request);

    PatientRemarkVO getPatientTogetherRemark(Long ucDoctorId, Long ucPatientId);

    PatientRemarkVO getPatientTogetherRemark(Long ucDoctorId, Long ucPatientId, Long patientProfileId);

    Result<Void> assRemarkDoctor(SetRemarkRequest request);

    DoctorRemarkVO getDoctorTogetherRemark(Long ucDoctorId);

    List<Long> getDoctorRemarkList(List<Long> ucDoctorIds);

    List<DoctorRemarkVO> getDoctorRemarkInfoList(List<Long> ucDoctorIds);

    List<PatientRemarkVO> getRemarkListByUcUserIds(RemarkRemoteRequest remarkRemoteRequest);

    Result<Void> bdRemarkPatientNotAuth(SetRemarkRequest request);
}
