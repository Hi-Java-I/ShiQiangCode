package com.naiterui.ehp.bs.emr.service.offlinecase;

import com.naiterui.ehp.bs.emr.vo.offlinecase.PreOfflineMedicalRecordDetailVO;

/**
 * @author liping
 * @since 2023/7/23
 */
public interface IPatientDiseasePreService {

    String addPreOfflineCase(PreOfflineMedicalRecordDetailVO request);

    String updatePreOfflineCase(PreOfflineMedicalRecordDetailVO request);

    PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetail(String id);

    PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetailByIdOrUcId(String id, Long ucDoctorId, Long ucPatientId);

    PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetailByUcUserId(Long ucDoctorId, Long ucPatientId);

    PreOfflineMedicalRecordDetailVO getPreOfflineCaseDetailByParam(String id, Long ucDoctorId, Long ucPatientId);

    void historyPreDataDeal();

    void historyPreErrorDataDeal();

    String generatePreOfflineCaseId();

}
