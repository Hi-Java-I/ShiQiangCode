package com.naiterui.ehp.bs.patient.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.patient.*;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.patient.PatientProfileInfoVO;
import com.naiterui.ehp.bs.patient.domain.PatientProfile;

import java.util.List;

public interface IPatientProfileService extends IService<PatientProfile> {

    List<PatientProfileCommonVO> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto);

    void patientProfileAdd(PatientProfileCommonDTO dto);

    void patientProfileUpdate(PatientProfileCommonDTO dto);

    void patientProfileDel(PatientProfileDelDTO dto);

    List<PatientProfile> listEffectPatientProfileByUcPatientId(Long ucPatientId, Boolean profileStatusNormal);

    PatientProfileCommonVO patientProfileDetail(Long patientProfileId);

    List<PatientProfileCommonVO> patientProfileList(PatientProfileListDTO dto);

    List<PatientProfileInfoVO> patientProfileListDa(PatientProfileListDaDTO dto);

    PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto);

    List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds);

    List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIds(List<Long> ucPatientIds);

    List<Long> searchPatientProfileIds(PatientProfileSearchDTO dto);

    PatientProfile getSelfProfile(Long ucPatientId);

    List<PatientProfile> getSelfProfiles(List<Long> ucPatientIds);

    void initPatientProfile(PatientProfileSaveOrUpdateMqMsg msg);

    List<PatientProfileCommonVO> listBusinessPatientProfile(PatientProfileBusinessListDTO dto);

    void synPatientToProfileSelf(PatientProfileCommonDTO dto);

}