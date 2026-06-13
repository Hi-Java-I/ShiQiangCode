package com.naiterui.ehp.bs.emr.service;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.PatientMedicalRecordVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.emr.vo.UnifiedMedicalRecordV2VO;
import com.naiterui.ehp.bs.emr.vo.UnifiedMedicalRecordVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.*;

import java.util.List;

/**
 * @Author zkp
 * @Date 2022/6/10 14:43
 **/
public interface IHealthArchivesService {


    /**
     * 关联生成线上处方
     * @param param
     */
    void saveRelationCase(OnlineCaseDetailVO param);


    /**
     * 分页查询线上病历列表
     * @param param
     * @return
     * @throws BusinessException
     */
    CommonResponse<PageResult<OnlineCaseVO>> getOnlineCaseList(HealthArchivesParam param) throws BusinessException;

    /**
     * 查询线上病历列表
     *
     * @param idList
     * @return
     * @throws BusinessException
     */
    List<OnlineCaseVO> getOnlineCaseList(List<String> idList);

    /**
     * 查询线上病历详情
     * @param id
     * @return
     * @throws BusinessException
     */
    CommonResponse<OnlineCaseDetailVO> getOnlineCaseDetail(String id) throws BusinessException;

    /**
     * 查询线上病历详情
     */
    OnlineCaseDetailVO getOnlineCaseDetailById(String id);

    /**
     * 分页查询线下病历列表
     * @param param
     * @return
     * @throws BusinessException
     */
    CommonResponse<PageResult<OfflineCaseVO>> getOfflineCaseList(HealthArchivesParam param) throws BusinessException;

    /**
     * 查询线下病历列表
     *
     * @param idList
     * @return
     * @throws BusinessException
     */
    List<OfflineCaseVO> getOfflineCaseListByIdList(List<String> idList);


    /**
     * 查询线下病历详情
     * @param id
     * @return
     * @throws BusinessException
     */
    CommonResponse<OfflineCaseDetailVO> getOfflineCaseDetail(String id) throws BusinessException;


    /**
     * 查询线下病历详情【无需权限】
     * @param id
     * @return
     * @throws BusinessException
     */
    CommonResponse<OfflineCaseDetailVO> getOfflineCaseDetailNoPermission(String id) throws BusinessException;

    /**
     * 获取线下病历初始化信息
     * @param param
     * @return
     * @throws BusinessException
     */
    CommonResponse<OfflineCaseVO> getOfflineCaseInitInfo(HealthArchivesParam param) throws BusinessException;

    /**
     * 保存线下病历
     * @param detailVO
     * @return
     * @throws BusinessException
     */
    CommonResponse<String> addOfflineCase(OfflineCaseDetailVO detailVO) throws BusinessException;

    /**
     * 更新线下病历
     * @param detailVO
     * @return
     * ros
     */
    CommonResponse<String> updateOfflineCase(OfflineCaseDetailVO detailVO) throws BusinessException;

    /**
     * 患者自己删除线上病例
     *
     * @param medicalRecordId 医疗记录id
     * @return {@link CommonResponse}<{@link Void}>
     */
    CommonResponse<Void> patientDeleteMedicalRecord(String medicalRecordId);

    /**
     * 检查是否有权更新线下病历
     * @param caseId
     * @return
     * ros
     */
    CommonResponse<Boolean> checkUpdateOfflineCase(String caseId);

    /**
     * 医助推送病历
     */
    Result<Void> pushOfflineCase(String patientDiseaseId, Long ucUserId, Integer uploadType);

    PageResult<UnifiedMedicalRecordVO> unifiedMedicalRecordList(HealthArchivesParam param) throws BusinessException;

    PageResult<UnifiedMedicalRecordV2VO> unifiedMedicalRecordListV2(HealthArchivesParam param);

    Result<Void> invalidByParentInstanceSn(String parentInstanceSn);

    CommonResponse<PageResult<PatientMedicalRecordVO>> getPatientMedicalRecordList(Long doctorUcId,Integer pageNo, Integer pageSize, String patientProfileSearchKey);
}
