/**
 *
 */
package com.naiterui.ehp.bs.emr.service;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.emr.ScreenPatientBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.dto.request.SimpleIdRequest;
import com.naiterui.ehp.bs.emr.vo.DiseaseVO;
import com.naiterui.ehp.bs.emr.vo.MedicalRecordVO;
import com.naiterui.ehp.bs.emr.vo.OfflineRecomMaxEndTimeVO;
import com.naiterui.ehp.bs.emr.vo.PatientDiseaseParamVO;
import com.naiterui.ehp.bs.emr.vo.patient.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 患者病例业务逻辑接口
 *
 * @since 2.16
 */
public interface IPatientCaseService {
    /**
     * 初始化基本病情
     * IPatientCaseService.initDocument()
     *
     * @param patientId
     * @param familyId
     *
     * @return
     *
     * @throws BusinessException

     * @Date 2018年5月30日
     * @since 2.16
     */
    DocumentInitVO initDocument(Long patientId, Long familyId) throws BusinessException;

    /**
     * 保存基本病情
     * IPatientCaseService.saveDocument()
     *
     * @param patientId
     * @param familyId
     * @param paramVO
     *
     * @return
     *
     * @throws BusinessException

     * @Date 2018年5月30日
     * @since 2.18
     */
    DocumentResultVO saveDocument(Long patientId, Long familyId, DocumentVO paramVO) throws BusinessException;

    /**
     * 保存病例信息
     * IPatientCaseService.saveCaseFile()
     *
     * @param patientId
     * @param familyId
     * @param paramVO
     *
     * @return
     *
     * @throws BusinessException

     * @Date 2018年5月31日
     * @since 2.18
     */
    CaseFileResultVO saveCaseFile(Long patientId, Long familyId, CaseFileVO paramVO) throws BusinessException;

    /**
     * 发送病例信息
     * IPatientCaseService.sendCase()
     *
     * @param patientId
     * @param doctorId
     * @param caseId
     *
     * @throws BusinessException

     * @Date 2018年5月31日
     * @since 2.18
     */
    Integer sendCase(Long patientId, Long doctorId, String caseId) throws BusinessException;

    /**
     * 同步病例信息给医生
     * IPatientCaseService.syncCaseToDoctor()
     *
     * @param patientId
     * @param caseId
     *

     * @Date 2018年6月1日
     * @since 2.18
     */
    String syncCaseToDoctor(Long patientId, String caseId);

    /**
     * 获取病例详情
     * IPatientCaseService.getCaseDetail()
     *
     * @param patientId
     *
     * @return
     *
     * @Date 2018年6月1日
     * @since 2.18
     */
    PatientCaseDetailVO getCaseDetail(Long patientId, String caseId);

    /**
     * 分页获取病例
     *
     * @param patientId
     * @param pageVO
     *
     * @return
     */
    PageVO<PatientCaseDetailVO> getCasePageList(Long patientId, PageParamVO pageVO) throws BusinessException;

    /**
     * 分页获取指定医生病例
     *
     * @param patientId
     * @param pageVO
     *
     * @return
     */
    PageVO<PatientCaseDetailVO> getCasePageListByDoctor(Long patientId, Long doctorId, PageParamVO pageVO) throws BusinessException;


    /**
     * 分页获取指定医生病例
     *
     * @param patientId
     * @param pageVO
     *
     * @return
     */
    PageVO<PatientCaseDetailVO> getPatientCasePageListByDoctor(Long patientId, Long doctorId, PageParamVO pageVO);

    PageVO<MedicalRecordVO> getPatientCasePageList(Long ucPatientId, PageParamVO pageVO);


    PatientCaseDetailVO getPatientCaseDetail(String id);

    /**
     * 患者添加病情描述
     *
     * @param patientDisease
     */
    String addPatientDisease(PatientDiseaseParamVO patientDisease);


    /**
     * 2.1.9 上传线下病历
     * @param patientDiseaseParamVO
     * @return
     */
    String addDisease(DiseaseVO patientDiseaseParamVO) throws BusinessException;



    /**
     * 2.2.0 上传就医记录
     * @param patientDiseaseParamVO
     * @return
     */
    String addRecord(DiseaseVO patientDiseaseParamVO) throws BusinessException;



    List<DiseaseVO> getDisease(Long patientId, Long doctorId) throws BusinessException;


    PageVO<List<DiseaseVO>> getRecord(Long patientId, PageParamVO pageParamVO);
    DiseaseVO getDiseaseDetail(String id) throws BusinessException;


    void removePatientMedicalRecord(String id);

    void removeMedicalRecord(String id);

    /**
     * 发送处方，初始化患者信息
     *
     * @param caseType
     * @param patientId
     * @param doctorId
     * @param instanceSnDoctor
     */
    InitPatientCaseInfoVO getPatientCaseInfo(Long patientId, Long doctorId, Integer ifChinese, Integer businessType, String originInstanceSn, String instanceSnDoctor) throws BusinessException;

    List<Long> screenPatientIdList(ScreenPatientBO bo);

    String getAllDiagnosisByPatientIdAndDoctorId(Long patientId, Long doctorId, Long patientProfileId);

    /**
     * 获取患者是否建档
     * @param doctorId
     * @param patientId
     * @return
     */
    Integer getIsPatientDiseaseArchiveByDoctorIdAndPatientId(Long doctorId, Long patientId);

    /**
     * 销售端，获取患者线下病历是否建档
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     * @return {@link Integer}
     */
    Integer getIsPatientDiseaseArchiveByDoctorPatientId(Long doctorId, Long patientId);

    Map<String, Long> batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds(Long doctorId, Set<Long> patientIds);

    /**
     * 批量获取医患线下处方的最大用药结束时间
     *
     * @param simpleIdRequestList
     * @return {@link List}<{@link OfflineRecomMaxEndTimeVO}>
     */
    List<OfflineRecomMaxEndTimeVO> batchGetOfflineRecomMaxEndTimeByUcDoctorPatientIds(List<SimpleIdRequest> simpleIdRequestList);

    /**
     * 获取医生的线下病历是否建档的患者
     */
    List<Long> getPatientIdArchiveByDoctorId(Long doctorId);

    Integer getIsPatientDiseaseArchiveMapByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId);

    List<String> getPatientDiagnosis(Long patientId, Long doctorId);

    List<String> getPatientDiagnosis(Long patientId, Long doctorId, Long patientProfileId);

    Integer checkPatientIsArchive(Long ucDoctorId, Long ucPatientId);

    Integer checkPatientIsArchiveByBusinessTime(Long ucDoctorId, Long ucPatientId, Long businessTimeTimeStamp);

    DiseaseVO getRecentOfflineCase(Long ucDoctorId, Long ucPatientId);

    Set<Long> getUseRequireFeeConfigDoctorIds();

}
